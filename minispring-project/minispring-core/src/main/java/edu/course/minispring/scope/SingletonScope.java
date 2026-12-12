package edu.course.minispring.scope;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class SingletonScope implements Scope {
    private final Map<String, Object> objects = new LinkedHashMap<>();

    @Override
    public Object get(String beanName, Supplier<Object> objectFactory) {
        if (objects.containsKey(beanName)) {
            return objects.get(beanName);
        }

        Object object = objectFactory.get();
        objects.put(beanName, object);
        return object;
    }

    @Override
    public void clear() {
        objects.clear();
    }
}
