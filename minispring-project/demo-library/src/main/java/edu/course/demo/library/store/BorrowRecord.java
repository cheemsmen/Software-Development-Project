package edu.course.demo.library.store;

public record BorrowRecord(String userId, String bookId, int loanDays) {
}
