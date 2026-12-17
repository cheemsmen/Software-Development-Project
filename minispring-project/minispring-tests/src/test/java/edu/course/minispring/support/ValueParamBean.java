package edu.course.minispring.support;

/** 构造器含值类型参数，框架不支持，必须明确报错。 */
public class ValueParamBean {
    public ValueParamBean(int value) {
        Recorder.record("construct:value:" + value);
    }
}
