package edu.course.demo.library.state;

public class AvailableState implements BookState {
    @Override
    public BookStatus status() {
        return BookStatus.AVAILABLE;
    }

    @Override
    public void requireBorrowable(Book book) {
    }

    @Override
    public void borrow(Book book) {
        book.changeState(new BorrowedState());
    }

    @Override
    public void returnBook(Book book) {
        throw new IllegalStateException("图书尚未借出，无法归还");
    }
}
