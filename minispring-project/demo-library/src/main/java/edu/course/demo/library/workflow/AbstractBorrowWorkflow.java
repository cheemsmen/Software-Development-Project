package edu.course.demo.library.workflow;

import edu.course.demo.library.event.BorrowEventPublisher;
import edu.course.demo.library.event.BorrowSucceededEvent;
import edu.course.demo.library.policy.BorrowPolicy;
import edu.course.demo.library.policy.BorrowPolicyRouter;
import edu.course.demo.library.state.Book;
import edu.course.demo.library.store.BookStore;
import edu.course.demo.library.store.BorrowRecord;
import edu.course.demo.library.store.BorrowRecordStore;

public abstract class AbstractBorrowWorkflow {
    private final BookStore bookStore;
    private final BorrowPolicyRouter policyRouter;
    private final BorrowRecordStore recordStore;
    private final BorrowEventPublisher eventPublisher;

    protected AbstractBorrowWorkflow(
            BookStore bookStore,
            BorrowPolicyRouter policyRouter,
            BorrowRecordStore recordStore,
            BorrowEventPublisher eventPublisher) {
        this.bookStore = bookStore;
        this.policyRouter = policyRouter;
        this.recordStore = recordStore;
        this.eventPublisher = eventPublisher;
    }

    public final BorrowRecord borrow(String userId, String userType, String bookId) {
        Book book = bookStore.require(bookId);

        book.requireBorrowable();

        BorrowPolicy policy = policyRouter.choose(userType);
        int loanDays = policy.loanDays();

        book.borrow();

        BorrowRecord record = new BorrowRecord(userId, bookId, loanDays);
        recordStore.save(record);

        BorrowSucceededEvent event =
                new BorrowSucceededEvent(userId, userType, bookId, loanDays);
        eventPublisher.publish(event);

        afterBorrow(record, userType);

        return record;
    }

    protected void afterBorrow(BorrowRecord record, String userType) {
        // 默认不做事，留给具体工作流覆盖
    }

    public final void returnBook(String userId, String bookId) {
        Book book = bookStore.require(bookId);
        book.returnBook();
    }

    public final int getBorrowRecordCount() {
        return recordStore.count();
    }
}
