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
import edu.course.minispring.aop.InvocationTraceRecorder;

/**
 * 图书借阅测试夹具：用真实 MiniSpring 容器装配同一套协作对象，
 * 仅切换通知渠道（邮件 / 短信适配器），借阅主流程代码保持不变。
 */
final class LibraryFixture implements AutoCloseable {

    enum Channel {
        EMAIL,
        SMS
    }

    final MiniApplicationContext context;
    final BookStore books;
    final BorrowRecordStore records;
    final BorrowEventPublisher publisher;
    final AuditListener audit;
    final LibraryOperations library;
    final EmailNoticeSender emailSender;
    final LegacySmsClient legacySmsClient;

    private LibraryFixture(Channel channel) {
        this.context = new MiniApplicationContext();
        context.register("bookStore", BookStore.class, ScopeType.SINGLETON);
        context.register("policyRouter", BorrowPolicyRouter.class, ScopeType.SINGLETON);
        context.register("recordStore", BorrowRecordStore.class, ScopeType.SINGLETON);
        context.register("eventPublisher", BorrowEventPublisher.class, ScopeType.SINGLETON);
        context.register("workflow", StandardBorrowWorkflow.class, ScopeType.SINGLETON);
        context.register("libraryService", LibraryService.class, ScopeType.SINGLETON);

        if (channel == Channel.EMAIL) {
            context.register("noticeSender", EmailNoticeSender.class, ScopeType.SINGLETON);
        } else {
            context.register("legacySmsClient", LegacySmsClient.class, ScopeType.SINGLETON);
            context.register("noticeSender", SmsNoticeAdapter.class, ScopeType.SINGLETON);
        }
        context.start();

        this.books = context.getBean(BookStore.class);
        this.records = context.getBean(BorrowRecordStore.class);
        this.publisher = context.getBean(BorrowEventPublisher.class);
        this.library = context.getBean(LibraryOperations.class);

        this.audit = new AuditListener();
        publisher.addListener(new NoticeListener(context.getBean(NoticeSender.class)));
        publisher.addListener(audit);

        this.emailSender = channel == Channel.EMAIL
                ? context.getBean(EmailNoticeSender.class) : null;
        this.legacySmsClient = channel == Channel.SMS
                ? context.getBean(LegacySmsClient.class) : null;
    }

    static LibraryFixture withEmail() {
        return new LibraryFixture(Channel.EMAIL);
    }

    static LibraryFixture withSms() {
        return new LibraryFixture(Channel.SMS);
    }

    /** 预置三本书：B-1、B-2 可借，B-3 维修中。 */
    void seedBooks() {
        books.add(new Book("B-1"));
        books.add(new Book("B-2"));
        books.add(new Book("B-3", BookStatus.MAINTENANCE));
    }

    InvocationTraceRecorder trace() {
        return context.getInvocationTraceRecorder();
    }

    @Override
    public void close() {
        context.close();
    }
}
