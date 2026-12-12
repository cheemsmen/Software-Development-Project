package edu.course.minispring.definition;

import edu.course.minispring.ScopeType;

public record BeanDefinition(String name, Class<?> beanClass, ScopeType scope) {
}
