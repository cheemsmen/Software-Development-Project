package edu.course.minispring.aop;

/**
 * Intercepts a method invocation in a chain of responsibility.
 */
@FunctionalInterface
public interface MethodInterceptor {
    Object invoke(MethodInvocation invocation) throws Throwable;
}
