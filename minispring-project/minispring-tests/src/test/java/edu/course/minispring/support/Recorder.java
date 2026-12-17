package edu.course.minispring.support;

import java.util.ArrayList;
import java.util.List;

/**
 * 测试替身：以静态事件序列记录构造、初始化、销毁、目标方法执行等可观察行为。
 * 断言一律基于该记录器，不依赖 System.out。
 */
public final class Recorder {
    private static final List<String> EVENTS = new ArrayList<>();

    private Recorder() {
    }

    public static void record(String event) {
        EVENTS.add(event);
    }

    public static List<String> events() {
        return List.copyOf(EVENTS);
    }

    public static long count(String event) {
        return EVENTS.stream().filter(event::equals).count();
    }

    public static void reset() {
        EVENTS.clear();
    }
}
