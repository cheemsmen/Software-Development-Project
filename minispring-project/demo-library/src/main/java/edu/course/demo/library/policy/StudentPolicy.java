package edu.course.demo.library.policy;

public class StudentPolicy implements BorrowPolicy {
    @Override
    public int loanDays() {
        return 14;
    }
}
