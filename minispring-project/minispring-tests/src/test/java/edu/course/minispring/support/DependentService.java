package edu.course.minispring.support;

import edu.course.minispring.annotation.Init;

/** 通过唯一构造器依赖接口 Ping 的 Bean，用于验证构造器注入与初始化时机。 */
public class DependentService {
    private final Ping dependency;

    public DependentService(Ping dependency) {
        this.dependency = dependency;
        Recorder.record("construct:dependent");
    }

    @Init
    public void init() {
        Recorder.record("init:dependent:" + (dependency != null));
    }

    public String delegate() {
        return dependency.ping();
    }

    public Ping dependency() {
        return dependency;
    }
}
