package edu.course.demo.library;

import edu.course.demo.library.store.BorrowRecord;

public interface LibraryOperations {
    BorrowRecord borrow(String userId, String userType, String bookId);

    void returnBook(String userId, String bookId);

    int getBorrowRecordCount();
}
