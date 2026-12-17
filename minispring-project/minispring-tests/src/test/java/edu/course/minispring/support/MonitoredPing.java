package edu.course.minispring.support;

import edu.course.minispring.annotation.Monitored;

/** 实现了接口且业务方法标注 @Monitored 的 Bean，会被 JDK 动态代理增强。 */
public class MonitoredPing implements Ping {
    public MonitoredPing() {
        Recorder.record("construct:monitoredPing");
    }

    @Override
    @Monitored
    public String ping() {
        Recorder.record("target:ping");
        return "pong";
    }
}
