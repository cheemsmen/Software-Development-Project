package edu.course.demo.library.policy;

public class TeacherPolicy implements BorrowPolicy {
    @Override
    public int loanDays() {
        return 30;
    }
}
