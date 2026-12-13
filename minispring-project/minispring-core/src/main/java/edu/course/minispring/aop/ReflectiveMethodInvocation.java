package edu.course.minispring.aop;

import edu.course.minispring.MiniSpringException;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Stateful per-call {@link MethodInvocation} advancing through interceptors before invoking the target once.
 */
public final class ReflectiveMethodInvocation implements MethodInvocation {
    private static final Object[] EMPTY_ARGS = new Object[0];

    private final Object target;
    private final Method method;
    private final Object[] arguments;
    private final List<MethodInterceptor> interceptors;
    private final InvocationTraceRecorder recorder;

    private int currentIndex = 0;
    private boolean targetInvoked = false;

    public ReflectiveMethodInvocation(
            Object target,
            Method method,
            Object[] arguments,
            List<MethodInterceptor> interceptors,
            InvocationTraceRecorder recorder) {
        if (target == null) {
            throw new MiniSpringException("Invocation target must not be null");
        }
        if (method == null) {
            throw new MiniSpringException("Invocation method must not be null");
        }
        if (interceptors == null) {
            throw new MiniSpringException("Interceptors list must not be null");
        }
        for (MethodInterceptor interceptor : interceptors) {
            if (interceptor == null) {
                throw new MiniSpringException("Interceptors list must not contain null elements");
            }
        }
        this.target = target;
        this.method = method;
        this.arguments = arguments == null ? EMPTY_ARGS : arguments.clone();
        this.interceptors = List.copyOf(interceptors);
        this.recorder = recorder;
    }

    @Override
    public Object proceed() throws Throwable {
        if (currentIndex < interceptors.size()) {
            return interceptors.get(currentIndex++).invoke(this);
        }
        if (targetInvoked) {
            throw new MiniSpringException("Target method already invoked for this MethodInvocation");
        }
        targetInvoked = true;
        if (recorder != null) {
            recorder.record("target", method);
        }
        try {
            return method.invoke(target, arguments);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause != null) {
                throw cause;
            }
            throw new MiniSpringException("Target method invocation failed", exception);
        } catch (IllegalAccessException exception) {
            throw new MiniSpringException(
                    "Could not invoke target method '" + method.getName() + "'", exception);
        }
    }

    @Override
    public Method getMethod() {
        return method;
    }

    @Override
    public Object[] getArguments() {
        return arguments.clone();
    }

    @Override
    public Object getTarget() {
        return target;
    }
}
