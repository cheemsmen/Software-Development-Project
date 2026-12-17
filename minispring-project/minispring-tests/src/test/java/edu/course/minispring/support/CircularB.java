package edu.course.minispring.support;

/** 循环依赖的另一端：B 依赖 A。 */
public class CircularB {
    private final CircularA a;

    public CircularB(CircularA a) {
        this.a = a;
    }

    public CircularA a() {
        return a;
    }
}
