package edu.course.minispring.aop;

import edu.course.minispring.MiniSpringException;

/**
 * Outer interceptor recording method entry and exit around downstream invocation steps.
 */
public final class LoggingInterceptor implements MethodInterceptor {
    private final InvocationTraceRecorder recorder;

    public LoggingInterceptor(InvocationTraceRecorder recorder) {
        if (recorder == null) {
            throw new MiniSpringException("InvocationTraceRecorder must not be null");
        }
        this.recorder = recorder;
    }

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        recorder.record("log-enter", invocation.getMethod());
        try {
            return invocation.proceed();
        } finally {
            recorder.record("log-exit", invocation.getMethod());
        }
    }
}
