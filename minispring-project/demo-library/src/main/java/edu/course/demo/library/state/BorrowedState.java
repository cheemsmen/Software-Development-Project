package edu.course.demo.library.state;

public class BorrowedState implements BookState {
    @Override
    public BookStatus status() {
        return BookStatus.BORROWED;
    }

    @Override
    public void requireBorrowable(Book book) {
        throw new IllegalStateException("图书已借出，无法重复借阅");
    }

    @Override
    public void borrow(Book book) {
        requireBorrowable(book);
    }

    @Override
    public void returnBook(Book book) {
        book.changeState(new AvailableState());
    }
}
