package edu.course.demo.library.policy;

public class BorrowPolicyRouter {
    private final BorrowPolicy studentPolicy = new StudentPolicy();
    private final BorrowPolicy teacherPolicy = new TeacherPolicy();

    public BorrowPolicy choose(String userType) {
        if ("STUDENT".equals(userType)) {
            return studentPolicy;
        }
        if ("TEACHER".equals(userType)) {
            return teacherPolicy;
        }
        throw new IllegalArgumentException("未知用户类型:" + userType);
    }
}
