package edu.course.minispring.support;

import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;

/** 带 @Init / @Destroy 回调的 Bean，用于验证生命周期计数与销毁顺序。 */
public class LifecycleBean implements Ping {
    private boolean initialized;

    public LifecycleBean() {
        Recorder.record("construct:lifecycle");
    }

    @Init
    public void init() {
        initialized = true;
        Recorder.record("init:lifecycle");
    }

    @Destroy
    public void destroy() {
        initialized = false;
        Recorder.record("destroy:lifecycle");
    }

    public boolean initialized() {
        return initialized;
    }

    @Override
    public String ping() {
        return initialized ? "ready" : "not-ready";
    }
}
