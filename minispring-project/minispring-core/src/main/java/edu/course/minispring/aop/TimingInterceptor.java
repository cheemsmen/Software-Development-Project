package edu.course.minispring.aop;

import edu.course.minispring.MiniSpringException;

/**
 * Inner interceptor measuring and recording method execution duration in nanoseconds.
 */
public final class TimingInterceptor implements MethodInterceptor {
    private final InvocationTraceRecorder recorder;

    public TimingInterceptor(InvocationTraceRecorder recorder) {
        if (recorder == null) {
            throw new MiniSpringException("InvocationTraceRecorder must not be null");
        }
        this.recorder = recorder;
    }

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        long startNanos = System.nanoTime();
        recorder.record("timer-start", invocation.getMethod());
        try {
            return invocation.proceed();
        } finally {
            long elapsedNanos = Math.max(0L, System.nanoTime() - startNanos);
            recorder.record("timer-end", invocation.getMethod(), elapsedNanos);
        }
    }
}
