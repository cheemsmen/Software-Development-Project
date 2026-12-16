package edu.course.demo.library.event;

public record BorrowSucceededEvent(
        String userId,
        String userType,
        String bookId,
        int loanDays) {
}
