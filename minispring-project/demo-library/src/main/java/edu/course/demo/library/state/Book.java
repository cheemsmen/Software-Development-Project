package edu.course.demo.library.state;

public class Book {
    private final String id;
    private BookState state;

    public Book(String id) {
        this(id, BookStatus.AVAILABLE);
    }

    public Book(String id, BookStatus initialStatus) {
        this.id = id;
        this.state = stateFor(initialStatus);
    }

    public String id() {
        return id;
    }

    public BookStatus status() {
        return state.status();
    }

    public void requireBorrowable() {
        state.requireBorrowable(this);
    }

    public void borrow() {
        state.borrow(this);
    }

    public void returnBook() {
        state.returnBook(this);
    }

    void changeState(BookState newState) {
        this.state = newState;
    }

    private static BookState stateFor(BookStatus status) {
        if (status == BookStatus.AVAILABLE) {
            return new AvailableState();
        }
        if (status == BookStatus.BORROWED) {
            return new BorrowedState();
        }
        if (status == BookStatus.MAINTENANCE) {
            return new MaintenanceState();
        }
        throw new IllegalArgumentException("未知图书状态:" + status);
    }
}
