package edu.course.minispring.bean;

public interface BeanFactory extends AutoCloseable {
    Object getBean(String name);

    <T> T getBean(Class<T> type);

    @Override
    void close();
}
