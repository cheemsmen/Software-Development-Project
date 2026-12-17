package edu.course.minispring.support;

/** 存在两个 public 构造器，容器必须明确报错。 */
public class TwoConstructorBean {
    public TwoConstructorBean() {
    }

    public TwoConstructorBean(String value) {
        Recorder.record("construct:two:" + value);
    }
}
