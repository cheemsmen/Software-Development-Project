package edu.course.demo.library.workflow;

import java.util.ArrayList;
import java.util.List;
import edu.course.demo.library.event.BorrowEventPublisher;
import edu.course.demo.library.policy.BorrowPolicyRouter;
import edu.course.demo.library.store.BookStore;
import edu.course.demo.library.store.BorrowRecord;
import edu.course.demo.library.store.BorrowRecordStore;

public class StandardBorrowWorkflow extends AbstractBorrowWorkflow {
    private final List<String> completedBorrows = new ArrayList<>();

    public StandardBorrowWorkflow(
            BookStore bookStore,
            BorrowPolicyRouter policyRouter,
            BorrowRecordStore recordStore,
            BorrowEventPublisher eventPublisher) {
        super(bookStore, policyRouter, recordStore, eventPublisher);
    }

    @Override
    protected void afterBorrow(BorrowRecord record, String userType) {
        completedBorrows.add(record.userId() + ":" + record.bookId() + ":" + userType);
    }

    public List<String> completedBorrows() {
        return completedBorrows;
    }
}
