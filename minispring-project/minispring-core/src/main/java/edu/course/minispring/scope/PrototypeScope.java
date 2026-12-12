package edu.course.minispring.scope;

import java.util.function.Supplier;

public final class PrototypeScope implements Scope {
    @Override
    public Object get(String beanName, Supplier<Object> objectFactory) {
        return objectFactory.get();
    }

    @Override
    public void clear() {
        // Prototype objects are not owned by the container.
    }
}
