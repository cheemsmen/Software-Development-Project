package edu.course.minispring.support;

/** 构造器抛异常的 Bean，用于验证失败对象不进入 singleton 缓存、异常被包装。 */
public class ExplodingBean {
    public ExplodingBean() {
        Recorder.record("construct:exploding");
        throw new IllegalStateException("构造失败");
    }
}
