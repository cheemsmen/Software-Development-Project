package edu.course.minispring;

import edu.course.minispring.aop.InvocationTraceRecorder;
import edu.course.minispring.bean.DefaultBeanFactory;
import edu.course.minispring.bean.MetricsBeanFactory;
import edu.course.minispring.definition.BeanDefinitionRegistry;

public final class MiniApplicationContext implements AutoCloseable {
    private final BeanDefinitionRegistry registry;
    private final DefaultBeanFactory defaultBeanFactory;
    private final MetricsBeanFactory beanFactory;

    private ContainerState state = ContainerState.NEW;

    public MiniApplicationContext() {
        this.registry = new BeanDefinitionRegistry();
        this.defaultBeanFactory = new DefaultBeanFactory(registry);
        this.beanFactory = new MetricsBeanFactory(defaultBeanFactory);
    }

    public void register(String name, Class<?> beanClass, ScopeType scope) {
        requireState(ContainerState.NEW, "register");
        registry.register(name, beanClass, scope);
    }

    public void start() {
        requireState(ContainerState.NEW, "start");
        state = ContainerState.RUNNING;
    }

    public Object getBean(String name) {
        requireRunning("getBean");
        return beanFactory.getBean(name);
    }

    public <T> T getBean(Class<T> type) {
        requireRunning("getBean");
        return beanFactory.getBean(type);
    }

    public BeanAccessStats getBeanAccessStats() {
        return beanFactory.getBeanAccessStats();
    }

    public InvocationTraceRecorder getInvocationTraceRecorder() {
        return defaultBeanFactory.getProxyFactory().getRecorder();
    }

    @Override
    public void close() {
        if (state == ContainerState.CLOSED) {
            return;
        }
        try {
            beanFactory.close();
        } finally {
            state = ContainerState.CLOSED;
        }
    }

    private void requireRunning(String operation) {
        if (state == ContainerState.CLOSED) {
            throw new MiniSpringException("Container is closed; cannot " + operation);
        }
        requireState(ContainerState.RUNNING, operation);
    }

    private void requireState(ContainerState expected, String operation) {
        if (state != expected) {
            throw new MiniSpringException(
                    "Cannot " + operation + " while container is " + state + "; expected " + expected);
        }
    }

    private enum ContainerState {
        NEW,
        RUNNING,
        CLOSED
    }
}
