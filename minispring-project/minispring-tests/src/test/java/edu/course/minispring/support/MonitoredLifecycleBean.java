package edu.course.minispring.support;

import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;
import edu.course.minispring.annotation.Monitored;

/**
 * 同时具备 @Init / @Destroy 与 @Monitored 的 Bean：
 * 对外返回的是代理，销毁必须作用在原始目标对象上。
 */
public class MonitoredLifecycleBean implements Ping {
    private boolean initialized;

    public MonitoredLifecycleBean() {
        Recorder.record("construct:monitoredLifecycle");
    }

    @Init
    public void init() {
        initialized = true;
        Recorder.record("init:monitoredLifecycle");
    }

    @Destroy
    public void destroy() {
        initialized = false;
        Recorder.record("destroy:monitoredLifecycle");
    }

    @Override
    @Monitored
    public String ping() {
        Recorder.record("target:ping");
        return initialized ? "ready" : "not-ready";
    }
}
