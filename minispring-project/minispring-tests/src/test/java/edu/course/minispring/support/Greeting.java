package edu.course.minispring.support;

/** 用于验证 @Monitored 只增强被标注方法、未标注方法保持原样。 */
public interface Greeting {
    String greet(String name);

    String farewell(String name);
}
