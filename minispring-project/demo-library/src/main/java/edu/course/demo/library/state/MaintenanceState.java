package edu.course.demo.library.state;

public class MaintenanceState implements BookState {
    @Override
    public BookStatus status() {
        return BookStatus.MAINTENANCE;
    }

    @Override
    public void requireBorrowable(Book book) {
        throw new IllegalStateException("图书维修中，无法借阅");
    }

    @Override
    public void borrow(Book book) {
        requireBorrowable(book);
    }

    @Override
    public void returnBook(Book book) {
        throw new IllegalStateException("图书维修中，无法归还");
    }
}
