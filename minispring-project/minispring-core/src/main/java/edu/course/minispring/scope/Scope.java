package edu.course.minispring.scope;

import java.util.function.Supplier;

public interface Scope {
    Object get(String beanName, Supplier<Object> objectFactory);

    void clear();
}
