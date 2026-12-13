package edu.course.minispring.bean;

import edu.course.minispring.BeanAccessStats;
import edu.course.minispring.MiniSpringException;

public final class MetricsBeanFactory implements BeanFactory {
    private final BeanFactory delegate;
    private final Object statsLock = new Object();

    private long successfulRequests;
    private long failedRequests;

    public MetricsBeanFactory(BeanFactory delegate) {
        if (delegate == null) {
            throw new MiniSpringException("Delegate BeanFactory must not be null");
        }
        this.delegate = delegate;
    }

    @Override
    public Object getBean(String name) {
        Object bean;
        try {
            bean = delegate.getBean(name);
        } catch (Throwable throwable) {
            recordFailure();
            throw throwable;
        }
        recordSuccess();
        return bean;
    }

    @Override
    public <T> T getBean(Class<T> type) {
        T bean;
        try {
            bean = delegate.getBean(type);
        } catch (Throwable throwable) {
            recordFailure();
            throw throwable;
        }
        recordSuccess();
        return bean;
    }

    @Override
    public void close() {
        delegate.close();
    }

    public BeanAccessStats getBeanAccessStats() {
        synchronized (statsLock) {
            long success = successfulRequests;
            long failure = failedRequests;
            return new BeanAccessStats(success + failure, success, failure);
        }
    }

    private void recordSuccess() {
        synchronized (statsLock) {
            successfulRequests++;
        }
    }

    private void recordFailure() {
        synchronized (statsLock) {
            failedRequests++;
        }
    }
}
