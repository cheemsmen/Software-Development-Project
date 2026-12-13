package edu.course.minispring.aop;

import edu.course.minispring.MiniSpringException;
import edu.course.minispring.annotation.Monitored;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Creates JDK dynamic proxies for bean instances declaring {@link Monitored} methods.
 */
public final class ProxyFactory {
    private final List<MethodInterceptor> interceptors;
    private final InvocationTraceRecorder recorder;

    public ProxyFactory() {
        this(new InvocationTraceRecorder());
    }

    public ProxyFactory(InvocationTraceRecorder recorder) {
        if (recorder == null) {
            throw new MiniSpringException("InvocationTraceRecorder must not be null");
        }
        this.recorder = recorder;
        this.interceptors = List.of(
                new LoggingInterceptor(recorder),
                new TimingInterceptor(recorder));
    }

    public ProxyFactory(List<MethodInterceptor> interceptors, InvocationTraceRecorder recorder) {
        if (interceptors == null) {
            throw new MiniSpringException("Interceptors list must not be null");
        }
        for (MethodInterceptor interceptor : interceptors) {
            if (interceptor == null) {
                throw new MiniSpringException("Interceptors list must not contain null elements");
            }
        }
        this.interceptors = List.copyOf(interceptors);
        this.recorder = recorder;
    }

    public InvocationTraceRecorder getRecorder() {
        return recorder;
    }

    public Object wrapIfNeeded(Object target) {
        if (target == null) {
            throw new MiniSpringException("Proxy target must not be null");
        }

        Class<?> targetClass = target.getClass();
        if (!hasMonitoredMethods(targetClass)) {
            return target;
        }

        Set<Class<?>> interfaces = collectInterfaces(targetClass);
        if (interfaces.isEmpty()) {
            throw new MiniSpringException(
                    "Bean of type " + targetClass.getName()
                            + " has @Monitored methods and must implement at least one interface");
        }

        ClassLoader classLoader = targetClass.getClassLoader();
        if (classLoader == null) {
            classLoader = ProxyFactory.class.getClassLoader();
        }

        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return invokeDirect(target, method, args);
            }
            Method implMethod = findTargetMethod(targetClass, method);
            if (implMethod != null && implMethod.isAnnotationPresent(Monitored.class)) {
                ReflectiveMethodInvocation invocation = new ReflectiveMethodInvocation(
                        target, method, args, interceptors, recorder);
                return invocation.proceed();
            }
            return invokeDirect(target, method, args);
        };

        try {
            return Proxy.newProxyInstance(
                    classLoader,
                    interfaces.toArray(Class<?>[]::new),
                    handler);
        } catch (IllegalArgumentException exception) {
            throw new MiniSpringException(
                    "Failed to create JDK dynamic proxy for bean of type " + targetClass.getName()
                            + ": " + exception.getMessage(),
                    exception);
        }
    }

    private static boolean hasMonitoredMethods(Class<?> targetClass) {
        for (Class<?> current = targetClass;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Method declaredMethod : current.getDeclaredMethods()) {
                if (!declaredMethod.isAnnotationPresent(Monitored.class)) {
                    continue;
                }
                int modifiers = declaredMethod.getModifiers();
                if (!Modifier.isPublic(modifiers) || Modifier.isStatic(modifiers)) {
                    throw new MiniSpringException(
                            "@Monitored method must be public and non-static: "
                                    + current.getName() + "#" + declaredMethod.getName());
                }
            }
        }
        for (Method publicMethod : targetClass.getMethods()) {
            if (publicMethod.getDeclaringClass() != Object.class
                    && publicMethod.isAnnotationPresent(Monitored.class)) {
                return true;
            }
        }
        return false;
    }

    private static Set<Class<?>> collectInterfaces(Class<?> targetClass) {
        Set<Class<?>> interfaces = new LinkedHashSet<>();
        for (Class<?> current = targetClass;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Class<?> iface : current.getInterfaces()) {
                interfaces.add(iface);
            }
        }
        return interfaces;
    }

    private static Method findTargetMethod(Class<?> targetClass, Method interfaceMethod) {
        try {
            return targetClass.getMethod(
                    interfaceMethod.getName(), interfaceMethod.getParameterTypes());
        } catch (NoSuchMethodException ignored) {
            return null;
        }
    }

    private static Object invokeDirect(Object target, Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause != null) {
                throw cause;
            }
            throw new MiniSpringException("Target method invocation failed", exception);
        } catch (IllegalAccessException exception) {
            throw new MiniSpringException(
                    "Could not invoke target method '" + method.getName() + "'", exception);
        }
    }
}
