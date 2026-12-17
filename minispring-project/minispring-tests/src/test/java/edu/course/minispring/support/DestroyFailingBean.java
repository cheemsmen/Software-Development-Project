package edu.course.minispring.support;

import edu.course.minispring.annotation.Destroy;

/** @Destroy 方法本身抛异常，用于验证容器“继续清理其余单例并报告错误”。 */
public class DestroyFailingBean {
    public DestroyFailingBean() {
        Recorder.record("construct:failDestroy");
    }

    @Destroy
    public void destroy() {
        Recorder.record("destroy:fail");
        throw new IllegalStateException("销毁失败");
    }
}
