package edu.course.minispring.support;

/** 目标方法抛出运行时异常的接口，用于验证异常传播与 finally 轨迹。 */
public interface FailingPort {
    void fail();
}
