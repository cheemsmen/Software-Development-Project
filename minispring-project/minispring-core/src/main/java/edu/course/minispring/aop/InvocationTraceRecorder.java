package edu.course.minispring.aop;

import edu.course.minispring.MiniSpringException;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Thread-safe recorder capturing observable AOP execution trajectories.
 */
public final class InvocationTraceRecorder {
    private final Object lock = new Object();
    private final List<TraceEntry> entries = new ArrayList<>();

    public void record(String phase, Method method) {
        record(phase, method, -1L);
    }

    public void record(String phase, Method method, long durationNanos) {
        if (phase == null || phase.isBlank()) {
            throw new MiniSpringException("Trace phase must not be null or blank");
        }
        if (method == null) {
            throw new MiniSpringException("Traced method must not be null");
        }
        TraceEntry entry = new TraceEntry(
                phase,
                method.getDeclaringClass().getName(),
                method.getName(),
                durationNanos);
        synchronized (lock) {
            entries.add(entry);
        }
    }

    public List<String> getPhases() {
        synchronized (lock) {
            List<String> phases = new ArrayList<>(entries.size());
            for (TraceEntry entry : entries) {
                phases.add(entry.phase());
            }
            return List.copyOf(phases);
        }
    }

    public List<TraceEntry> getEntries() {
        synchronized (lock) {
            return List.copyOf(entries);
        }
    }

    public void clear() {
        synchronized (lock) {
            entries.clear();
        }
    }

    public record TraceEntry(
            String phase,
            String className,
            String methodName,
            long durationNanos) {
    }
}
