package edu.course.minispring.support;

/** 通过接口依赖被增强 Bean 的“外部”Bean，用于验证注入的仍是代理。 */
public class OuterService {
    private final Ping ping;

    public OuterService(Ping ping) {
        this.ping = ping;
    }

    public String call() {
        return ping.ping();
    }
}
