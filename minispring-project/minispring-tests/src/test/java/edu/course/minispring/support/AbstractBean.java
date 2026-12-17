package edu.course.minispring.support;

/** 抽象类不允许注册为 Bean。 */
public abstract class AbstractBean {
    public AbstractBean() {
    }

    public abstract void work();
}
