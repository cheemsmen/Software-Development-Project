package edu.course.minispring.support;

/** prototype Bean 依赖 singleton，用于验证依赖不会按调用刷新。 */
public class PrototypeDependentBean {
    private final Ping ping;

    public PrototypeDependentBean(Ping ping) {
        this.ping = ping;
        Recorder.record("construct:prototypeDependent");
    }

    public Ping dependency() {
        return ping;
    }
}
