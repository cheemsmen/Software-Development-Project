package edu.course.minispring.support;

/** 循环依赖的一端：A 依赖 B。 */
public class CircularA {
    private final CircularB b;

    public CircularA(CircularB b) {
        this.b = b;
    }

    public CircularB b() {
        return b;
    }
}
