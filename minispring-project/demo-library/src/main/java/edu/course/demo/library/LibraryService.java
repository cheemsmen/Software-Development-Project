package edu.course.demo.library;

import edu.course.minispring.annotation.Monitored;
import edu.course.demo.library.store.BorrowRecord;
import edu.course.demo.library.workflow.AbstractBorrowWorkflow;

public class LibraryService implements LibraryOperations {
    private final AbstractBorrowWorkflow workflow;

    public LibraryService(AbstractBorrowWorkflow workflow) {
        this.workflow = workflow;
    }

    @Override
    @Monitored
    public BorrowRecord borrow(String userId, String userType, String bookId) {
        return workflow.borrow(userId, userType, bookId);
    }

    @Override
    public void returnBook(String userId, String bookId) {
        workflow.returnBook(userId, bookId);
    }

    @Override
    public int getBorrowRecordCount() {
        return workflow.getBorrowRecordCount();
    }
}
