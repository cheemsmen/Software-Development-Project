package edu.course.minispring.support;

import edu.course.minispring.annotation.Monitored;

public class FailingService implements FailingPort {
    @Override
    @Monitored
    public void fail() {
        Recorder.record("target:fail");
        throw new IllegalStateException("boom");
    }
}
