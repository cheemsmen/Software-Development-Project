package edu.course.minispring.support;

import edu.course.minispring.annotation.Monitored;

/** @Monitored 标在非 public 方法上属于非法声明，容器必须拒绝。 */
public class PrivateMonitoredService implements Ping {
    @Override
    public String ping() {
        return "pong";
    }

    @Monitored
    private void hidden() {
        Recorder.record("target:hidden");
    }
}
