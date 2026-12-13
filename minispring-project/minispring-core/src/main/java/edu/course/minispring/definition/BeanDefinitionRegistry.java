package edu.course.minispring.definition;

import edu.course.minispring.MiniSpringException;
import edu.course.minispring.ScopeType;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BeanDefinitionRegistry {
    private final Map<String, BeanDefinition> definitions = new LinkedHashMap<>();

    public void register(String name, Class<?> beanClass, ScopeType scope) {
        if (name == null || name.isBlank()) {
            throw new MiniSpringException("Bean name must not be blank");
        }
        if (beanClass == null) {
            throw new MiniSpringException("Bean class for '" + name + "' must not be null");
        }
        if (scope == null) {
            throw new MiniSpringException("Scope for bean '" + name + "' must not be null");
        }
        if (beanClass.isInterface()
                || Modifier.isAbstract(beanClass.getModifiers())
                || beanClass.isPrimitive()
                || beanClass.isArray()
                || beanClass.isEnum()
                || beanClass.isAnnotation()) {
            throw new MiniSpringException(
                    "Bean '" + name + "' must be a concrete class, but was " + beanClass.getName());
        }
        if (definitions.containsKey(name)) {
            throw new MiniSpringException("Bean name already registered: " + name);
        }

        definitions.put(name, new BeanDefinition(name, beanClass, scope));
    }

    public BeanDefinition get(String name) {
        return definitions.get(name);
    }

    public BeanDefinition require(String name) {
        BeanDefinition definition = definitions.get(name);
        if (definition == null) {
            throw new MiniSpringException("Bean not found: " + name);
        }
        return definition;
    }

    public List<BeanDefinition> findByType(Class<?> requiredType) {
        List<BeanDefinition> matches = new ArrayList<>();
        for (BeanDefinition definition : definitions.values()) {
            if (requiredType.isAssignableFrom(definition.beanClass())) {
                matches.add(definition);
            }
        }
        return List.copyOf(matches);
    }
}
