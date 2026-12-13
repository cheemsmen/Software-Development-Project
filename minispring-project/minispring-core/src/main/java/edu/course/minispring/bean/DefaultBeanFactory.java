package edu.course.minispring.bean;

import edu.course.minispring.MiniSpringException;
import edu.course.minispring.ScopeType;
import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;
import edu.course.minispring.annotation.Qualifier;
import edu.course.minispring.aop.ProxyFactory;
import edu.course.minispring.definition.BeanDefinition;
import edu.course.minispring.definition.BeanDefinitionRegistry;
import edu.course.minispring.scope.PrototypeScope;
import edu.course.minispring.scope.Scope;
import edu.course.minispring.scope.SingletonScope;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public final class DefaultBeanFactory implements BeanFactory {
    private final BeanDefinitionRegistry registry;
    private final ProxyFactory proxyFactory;
    private final Object lifecycleLock = new Object();
    private final Scope singletonScope = new SingletonScope();
    private final Scope prototypeScope = new PrototypeScope();

    private final Map<String, Object> singletonTargets = new LinkedHashMap<>();
    private final Deque<String> destroyOrder = new ArrayDeque<>();
    private final Set<String> creating = new LinkedHashSet<>();
    private final Deque<String> creationPath = new ArrayDeque<>();

    private boolean closed;

    public DefaultBeanFactory(BeanDefinitionRegistry registry) {
        this(registry, new ProxyFactory());
    }

    public DefaultBeanFactory(BeanDefinitionRegistry registry, ProxyFactory proxyFactory) {
        if (registry == null) {
            throw new MiniSpringException("BeanDefinitionRegistry must not be null");
        }
        if (proxyFactory == null) {
            throw new MiniSpringException("ProxyFactory must not be null");
        }
        this.registry = registry;
        this.proxyFactory = proxyFactory;
    }

    public ProxyFactory getProxyFactory() {
        return proxyFactory;
    }

    @Override
    public Object getBean(String name) {
        return getOrCreate(registry.require(name));
    }

    @Override
    public <T> T getBean(Class<T> type) {
        if (type == null) {
            throw new MiniSpringException("Required bean type must not be null");
        }

        List<BeanDefinition> matches = registry.findByType(type);
        if (matches.isEmpty()) {
            throw new MiniSpringException("Bean not found for type: " + type.getName());
        }
        if (matches.size() > 1) {
            String names = matches.stream()
                    .map(BeanDefinition::name)
                    .reduce((left, right) -> left + ", " + right)
                    .orElse("");
            throw new MiniSpringException(
                    "Multiple beans found for type " + type.getName() + ": " + names);
        }

        Object bean = getOrCreate(matches.getFirst());
        if (!type.isInstance(bean)) {
            throw new MiniSpringException(
                    "Bean '" + matches.getFirst().name()
                            + "' is proxied and cannot be retrieved by concrete type "
                            + type.getName() + " (actual runtime type: "
                            + bean.getClass().getName() + "); request it by an implemented interface");
        }
        return type.cast(bean);
    }

    @Override
    public void close() {
        synchronized (lifecycleLock) {
            if (closed) {
                return;
            }
            closed = true;

            List<Throwable> failures = new ArrayList<>();
            while (!destroyOrder.isEmpty()) {
                String beanName = destroyOrder.removeLast();
                Object target = singletonTargets.get(beanName);
                if (target == null) {
                    continue;
                }
                try {
                    invokeLifecycleMethods(beanName, target, Destroy.class, "destroy");
                } catch (Throwable throwable) {
                    failures.add(throwable);
                }
            }

            singletonTargets.clear();
            singletonScope.clear();
            prototypeScope.clear();
            creating.clear();
            creationPath.clear();

            if (!failures.isEmpty()) {
                MiniSpringException exception =
                        new MiniSpringException("One or more bean destroy methods failed");
                failures.forEach(exception::addSuppressed);
                throw exception;
            }
        }
    }

    private Object getOrCreate(BeanDefinition definition) {
        synchronized (lifecycleLock) {
            Supplier<Object> objectFactory = () -> create(definition);
            if (definition.scope() == ScopeType.SINGLETON) {
                return singletonScope.get(definition.name(), objectFactory);
            }
            return prototypeScope.get(definition.name(), objectFactory);
        }
    }

    private Object create(BeanDefinition definition) {
        String beanName = definition.name();
        if (creating.contains(beanName)) {
            String path = String.join(" -> ", creationPath) + " -> " + beanName;
            throw new MiniSpringException("Circular constructor dependency: " + path);
        }

        creating.add(beanName);
        creationPath.addLast(beanName);
        try {
            Constructor<?> constructor = findSinglePublicConstructor(definition);
            Object[] arguments = resolveArguments(constructor);
            Object target = instantiate(definition, constructor, arguments);

            invokeLifecycleMethods(beanName, target, Init.class, "init");
            Object exposed = proxyFactory.wrapIfNeeded(target);

            if (definition.scope() == ScopeType.SINGLETON) {
                singletonTargets.put(beanName, target);
                destroyOrder.addLast(beanName);
            }
            return exposed;
        } finally {
            creationPath.removeLast();
            creating.remove(beanName);
        }
    }

    private Constructor<?> findSinglePublicConstructor(BeanDefinition definition) {
        Constructor<?>[] constructors = definition.beanClass().getConstructors();
        if (constructors.length != 1) {
            throw new MiniSpringException(
                    "Bean '" + definition.name() + "' must have exactly one public constructor, found "
                            + constructors.length);
        }
        return constructors[0];
    }

    private Object[] resolveArguments(Constructor<?> constructor) {
        Parameter[] parameters = constructor.getParameters();
        Object[] arguments = new Object[parameters.length];

        for (int index = 0; index < parameters.length; index++) {
            Parameter parameter = parameters[index];
            if (parameter.getType().isPrimitive()) {
                throw new MiniSpringException(
                        "Value-type constructor parameter is not supported for bean constructor "
                                + constructor.getDeclaringClass().getName());
            }

            Qualifier qualifier = parameter.getAnnotation(Qualifier.class);
            BeanDefinition dependency = qualifier == null
                    ? findUniqueDependency(parameter, constructor)
                    : findQualifiedDependency(parameter, qualifier, constructor);
            Object dependencyInstance = getOrCreate(dependency);
            if (!parameter.getType().isInstance(dependencyInstance)) {
                throw new MiniSpringException(
                        "Dependency '" + dependency.name() + "' for constructor "
                                + constructor.getDeclaringClass().getName()
                                + " is proxied and cannot be injected into concrete type "
                                + parameter.getType().getName()
                                + "; inject via an implemented interface");
            }
            arguments[index] = dependencyInstance;
        }
        return arguments;
    }

    private BeanDefinition findUniqueDependency(Parameter parameter, Constructor<?> constructor) {
        List<BeanDefinition> matches = registry.findByType(parameter.getType());
        if (matches.isEmpty()) {
            throw new MiniSpringException(
                    "Missing dependency " + parameter.getType().getName()
                            + " for constructor " + constructor.getDeclaringClass().getName());
        }
        if (matches.size() > 1) {
            String names = matches.stream()
                    .map(BeanDefinition::name)
                    .reduce((left, right) -> left + ", " + right)
                    .orElse("");
            throw new MiniSpringException(
                    "Multiple beans found for dependency type " + parameter.getType().getName()
                            + ": " + names + "; use @Qualifier");
        }
        return matches.getFirst();
    }

    private BeanDefinition findQualifiedDependency(
            Parameter parameter, Qualifier qualifier, Constructor<?> constructor) {
        String dependencyName = qualifier.value();
        if (dependencyName.isBlank()) {
            throw new MiniSpringException(
                    "@Qualifier name must not be blank on constructor "
                            + constructor.getDeclaringClass().getName());
        }

        BeanDefinition dependency = registry.get(dependencyName);
        if (dependency == null) {
            throw new MiniSpringException(
                    "@Qualifier references missing bean '" + dependencyName
                            + "' for constructor " + constructor.getDeclaringClass().getName());
        }
        if (!parameter.getType().isAssignableFrom(dependency.beanClass())) {
            throw new MiniSpringException(
                    "@Qualifier bean '" + dependencyName + "' has type "
                            + dependency.beanClass().getName()
                            + ", which is not assignable to " + parameter.getType().getName());
        }
        return dependency;
    }

    private Object instantiate(
            BeanDefinition definition, Constructor<?> constructor, Object[] arguments) {
        try {
            return constructor.newInstance(arguments);
        } catch (InstantiationException | IllegalAccessException exception) {
            throw new MiniSpringException(
                    "Could not instantiate bean '" + definition.name() + "': " + exception.getMessage(),
                    exception);
        } catch (InvocationTargetException exception) {
            throw new MiniSpringException(
                    "Constructor for bean '" + definition.name() + "' threw an exception",
                    exception.getCause());
        }
    }

    private void invokeLifecycleMethods(
            String beanName,
            Object target,
            Class<? extends java.lang.annotation.Annotation> annotationType,
            String lifecycleName) {
        validateLifecycleMethods(beanName, target.getClass(), annotationType, lifecycleName);
        Method[] methods = target.getClass().getMethods();
        for (Method method : methods) {
            if (!method.isAnnotationPresent(annotationType)) {
                continue;
            }
            if (method.getParameterCount() != 0 || method.getReturnType() != void.class) {
                throw new MiniSpringException(
                        "Bean '" + beanName + "' @" + lifecycleName
                                + " method must be public, no-argument and void: " + method.getName());
            }
            try {
                method.invoke(target);
            } catch (IllegalAccessException exception) {
                throw new MiniSpringException(
                        "Could not call @" + lifecycleName + " method on bean '" + beanName + "'",
                        exception);
            } catch (InvocationTargetException exception) {
                throw new MiniSpringException(
                        "@" + lifecycleName + " method on bean '" + beanName + "' threw an exception",
                        exception.getCause());
            }
        }
    }

    private void validateLifecycleMethods(
            String beanName,
            Class<?> targetClass,
            Class<? extends java.lang.annotation.Annotation> annotationType,
            String lifecycleName) {
        for (Class<?> current = targetClass;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Method declaredMethod : current.getDeclaredMethods()) {
                if (!declaredMethod.isAnnotationPresent(annotationType)) {
                    continue;
                }
                int modifiers = declaredMethod.getModifiers();
                if (!Modifier.isPublic(modifiers) || Modifier.isStatic(modifiers)) {
                    throw new MiniSpringException(
                            "Bean '" + beanName + "' @" + lifecycleName
                                    + " method must be public and non-static: "
                                    + current.getName() + "#" + declaredMethod.getName());
                }
            }
        }
    }
}
