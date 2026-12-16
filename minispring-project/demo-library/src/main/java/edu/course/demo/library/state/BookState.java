package edu.course.demo.library.state;

public interface BookState {
    BookStatus status();

    void requireBorrowable(Book book);

    void borrow(Book book);

    void returnBook(Book book);
}
