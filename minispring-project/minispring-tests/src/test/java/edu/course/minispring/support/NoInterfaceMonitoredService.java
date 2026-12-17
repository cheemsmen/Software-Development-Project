package edu.course.minispring.support;

import edu.course.minispring.annotation.Monitored;

/** 需要增强但没有实现任何接口，容器必须报告明确异常。 */
public class NoInterfaceMonitoredService {
    @Monitored
    public String work() {
        return "work";
    }
}
