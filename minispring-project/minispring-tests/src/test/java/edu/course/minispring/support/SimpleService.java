package edu.course.minispring.support;

/** 无依赖、未标注 @Monitored 的普通 Bean。 */
public class SimpleService implements Ping {
    public SimpleService() {
        Recorder.record("construct:simple");
    }

    @Override
    public String ping() {
        return "pong";
    }
}
