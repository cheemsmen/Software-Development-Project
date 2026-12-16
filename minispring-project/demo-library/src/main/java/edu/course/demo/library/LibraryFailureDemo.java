package edu.course.demo.library;

import edu.course.demo.library.event.AuditListener;
import edu.course.demo.library.event.BorrowEventPublisher;
import edu.course.demo.library.event.NoticeListener;
import edu.course.demo.library.notice.EmailNoticeSender;
import edu.course.demo.library.notice.NoticeSender;
import edu.course.demo.library.notice.SmsNoticeAdapter;
import edu.course.demo.library.policy.BorrowPolicyRouter;
import edu.course.demo.library.state.Book;
import edu.course.demo.library.state.BookStatus;
import edu.course.demo.library.store.BookStore;
import edu.course.demo.library.store.BorrowRecordStore;
import edu.course.demo.library.workflow.StandardBorrowWorkflow;
import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;

public class LibraryFailureDemo {
    public static void main(String[] args) {
        demonstrateBorrowRejections();
        demonstrateSmsAdapterFailure();
    }

    private static void demonstrateBorrowRejections() {
        System.out.println("=== 借阅拒绝场景 ===");
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("bookStore", BookStore.class, ScopeType.SINGLETON);
            ctx.register("policyRouter", BorrowPolicyRouter.class, ScopeType.SINGLETON);
            ctx.register("recordStore", BorrowRecordStore.class, ScopeType.SINGLETON);
            ctx.register("eventPublisher", BorrowEventPublisher.class, ScopeType.SINGLETON);
            ctx.register("workflow", StandardBorrowWorkflow.class, ScopeType.SINGLETON);
            ctx.register("libraryService", LibraryService.class, ScopeType.SINGLETON);
            ctx.register("noticeSender", EmailNoticeSender.class, ScopeType.SINGLETON);
            ctx.start();

            BookStore books = ctx.getBean(BookStore.class);
            books.add(new Book("B-1"));
            books.add(new Book("B-3", BookStatus.MAINTENANCE));

            BorrowEventPublisher publisher = ctx.getBean(BorrowEventPublisher.class);
            publisher.addListener(new NoticeListener(ctx.getBean(NoticeSender.class)));
            AuditListener audit = new AuditListener();
            publisher.addListener(audit);

            LibraryOperations library = ctx.getBean(LibraryOperations.class);

            library.borrow("U01", "STUDENT", "B-1");
            System.out.println("B-1首次借阅成功，状态:" + books.require("B-1").status());

            try {
                library.borrow("U02", "STUDENT", "B-1");
            } catch (IllegalStateException e) {
                System.out.println("重复借阅被拒绝:" + e.getMessage());
            }
            System.out.println("重复借阅后记录数:" + library.getBorrowRecordCount());
            System.out.println("重复借阅后B-1状态:" + books.require("B-1").status());

            try {
                library.borrow("U03", "STUDENT", "B-3");
            } catch (IllegalStateException e) {
                System.out.println("维修中借阅被拒绝:" + e.getMessage());
            }
            System.out.println("维修中借阅后记录数:" + library.getBorrowRecordCount());
            System.out.println("维修中借阅后B-3状态:" + books.require("B-3").status());

            library.returnBook("U01", "B-1");
            try {
                library.returnBook("U01", "B-1");
            } catch (IllegalStateException e) {
                System.out.println("已归还图书再次归还被拒绝:" + e.getMessage());
            }
            System.out.println("再次归还后B-1状态:" + books.require("B-1").status());
            System.out.println("最终借阅记录数:" + library.getBorrowRecordCount());
            System.out.println("最终审计次数:" + audit.count());
        }
    }

    private static void demonstrateSmsAdapterFailure() {
        System.out.println("=== 短信适配器失败场景 ===");
        LegacySmsClient legacy = new LegacySmsClient();
        SmsNoticeAdapter adapter = new SmsNoticeAdapter(legacy);

        legacy.setNextSuccess(false);
        try {
            adapter.send("13800000001", "借阅成功");
        } catch (IllegalStateException e) {
            System.out.println("适配器映射失败:" + e.getMessage());
        }
        System.out.println("第三方pushText调用次数:" + legacy.calls().size());
    }
}
