package edu.course.minispring.aop;

import java.lang.reflect.Method;

/**
 * Represents a single method invocation passing through an interceptor chain.
 */
public interface MethodInvocation {
    Object proceed() throws Throwable;

    Method getMethod();

    Object[] getArguments();

    Object getTarget();
}
