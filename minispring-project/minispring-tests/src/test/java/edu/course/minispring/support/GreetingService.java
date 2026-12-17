package edu.course.minispring.support;

import edu.course.minispring.annotation.Monitored;

public class GreetingService implements Greeting {
    public GreetingService() {
        Recorder.record("construct:greeting");
    }

    @Override
    @Monitored
    public String greet(String name) {
        Recorder.record("target:greet");
        return "hello " + name;
    }

    @Override
    public String farewell(String name) {
        Recorder.record("target:farewell");
        return "bye " + name;
    }
}
