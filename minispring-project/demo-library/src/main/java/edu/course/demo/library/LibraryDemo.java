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
import edu.course.demo.library.store.BorrowRecord;
import edu.course.demo.library.store.BorrowRecordStore;
import edu.course.demo.library.workflow.StandardBorrowWorkflow;
import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;

public class LibraryDemo {
    public static void main(String[] args) {
        runWithEmail();
        runWithSms();
    }

    private static void runWithEmail() {
        System.out.println("=== 邮件通知配置 ===");
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            registerCore(ctx);
            ctx.register("noticeSender", EmailNoticeSender.class, ScopeType.SINGLETON);
            ctx.start();
            runScenario(ctx, "邮件");
        }
    }

    private static void runWithSms() {
        System.out.println("=== 短信通知配置 ===");
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            registerCore(ctx);
            ctx.register("legacySmsClient", LegacySmsClient.class, ScopeType.SINGLETON);
            ctx.register("noticeSender", SmsNoticeAdapter.class, ScopeType.SINGLETON);
            ctx.start();
            runScenario(ctx, "短信");
        }
    }

    private static void registerCore(MiniApplicationContext ctx) {
        ctx.register("bookStore", BookStore.class, ScopeType.SINGLETON);
        ctx.register("policyRouter", BorrowPolicyRouter.class, ScopeType.SINGLETON);
        ctx.register("recordStore", BorrowRecordStore.class, ScopeType.SINGLETON);
        ctx.register("eventPublisher", BorrowEventPublisher.class, ScopeType.SINGLETON);
        ctx.register("workflow", StandardBorrowWorkflow.class, ScopeType.SINGLETON);
        ctx.register("libraryService", LibraryService.class, ScopeType.SINGLETON);
    }

    private static void runScenario(MiniApplicationContext ctx, String channel) {
        BookStore books = ctx.getBean(BookStore.class);
        books.add(new Book("B-1"));
        books.add(new Book("B-2"));
        books.add(new Book("B-3", BookStatus.MAINTENANCE));

        BorrowEventPublisher publisher = ctx.getBean(BorrowEventPublisher.class);
        publisher.addListener(new NoticeListener(ctx.getBean(NoticeSender.class)));

        AuditListener audit = new AuditListener();
        publisher.addListener(audit);

        LibraryOperations library = ctx.getBean(LibraryOperations.class);

        BorrowRecord studentRecord = library.borrow("U01", "STUDENT", "B-1");
        BorrowRecord teacherRecord = library.borrow("T01", "TEACHER", "B-2");

        System.out.println("学生借期:" + studentRecord.loanDays());
        System.out.println("教师借期:" + teacherRecord.loanDays());
        System.out.println("借阅记录数:" + library.getBorrowRecordCount());
        System.out.println("审计次数:" + audit.count());
        System.out.println("B-1状态:" + books.require("B-1").status());
        System.out.println("B-2状态:" + books.require("B-2").status());

        library.returnBook("U01", "B-1");
        System.out.println("归还后B-1状态:" + books.require("B-1").status());

        NoticeSender sender = ctx.getBean(NoticeSender.class);
        if (sender instanceof EmailNoticeSender) {
            System.out.println("邮件通知次数:" + ((EmailNoticeSender) sender).count());
        } else {
            LegacySmsClient legacy = ctx.getBean(LegacySmsClient.class);
            System.out.println("短信调用次数:" + legacy.calls().size());
        }

        System.out.println("AOP轨迹:" + ctx.getInvocationTraceRecorder().getPhases());
    }
}
