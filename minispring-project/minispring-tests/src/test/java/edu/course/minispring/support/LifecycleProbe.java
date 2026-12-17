package edu.course.minispring.support;

import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;

/** 生命周期探针基类，事件名带子类简单名，便于断言销毁逆序。 */
public abstract class LifecycleProbe {
    @Init
    public void onInit() {
        Recorder.record("init:" + getClass().getSimpleName());
    }

    @Destroy
    public void onDestroy() {
        Recorder.record("destroy:" + getClass().getSimpleName());
    }
}
