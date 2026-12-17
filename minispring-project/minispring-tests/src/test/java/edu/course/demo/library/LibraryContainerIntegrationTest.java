package edu.course.demo.library;

import edu.course.demo.library.state.BookStatus;
import edu.course.demo.library.store.BorrowRecord;
import edu.course.minispring.aop.InvocationTraceRecorder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * T18：不修改 minispring-core 即可在不同通知渠道下装配图书借阅，AOP 仍然生效。
 * 对应验收场景 L06、L07。
 */
class LibraryContainerIntegrationTest {
    private LibraryFixture fixture;

    @BeforeEach
    void setUp() {
        fixture = LibraryFixture.withSms();
        fixture.seedBooks();
    }

    @AfterEach
    void tearDown() {
        fixture.close();
    }

    @Test
    @DisplayName("T18/L07 短信渠道装配下借阅成功：pushText 调用一次且内容正确")
    void smsChannelBorrowSucceeds() {
        BorrowRecord record = fixture.library.borrow("U01", "STUDENT", "B-1");

        assertEquals(14, record.loanDays());
        assertEquals(BookStatus.BORROWED, fixture.books.require("B-1").status());
        assertEquals(1, fixture.records.count());
        assertEquals(List.of("U01:借阅成功:U01:B-1:14天"), fixture.legacySmsClient.calls());
        assertEquals(1, fixture.audit.count());
    }

    @Test
    @DisplayName("T18/L06 通过 LibraryOperations 接口调用被监控方法，业务只执行一次且轨迹完整")
    void borrowThroughMonitoredInterface() {
        fixture.library.borrow("U01", "STUDENT", "B-1");

        InvocationTraceRecorder recorder = fixture.trace();
        assertEquals(List.of("log-enter", "timer-start", "target", "timer-end", "log-exit"),
                recorder.getPhases());
        assertEquals(1, recorder.getEntries().stream()
                .filter(entry -> entry.phase().equals("target"))
                .count(), "目标方法只能执行一次");
        assertEquals(1, fixture.records.count(), "业务只应产生一条记录");
    }

    @Test
    @DisplayName("T18 切换通知渠道不改变借阅主流程：邮件与短信结果一致")
    void switchingChannelKeepsBorrowWorkflow() {
        BorrowRecord smsRecord = fixture.library.borrow("U01", "STUDENT", "B-1");

        try (LibraryFixture emailFixture = LibraryFixture.withEmail()) {
            emailFixture.seedBooks();
            BorrowRecord emailRecord = emailFixture.library.borrow("U01", "STUDENT", "B-1");

            assertEquals(emailRecord, smsRecord, "同一输入在两种渠道下业务结果一致");
            assertEquals(1, emailFixture.emailSender.count());
            assertEquals(1, fixture.legacySmsClient.calls().size());
        }
    }

    @Test
    @DisplayName("T18 归还操作经由同一工作流完成，状态恢复且记录数不变")
    void returnBookThroughContainer() {
        fixture.library.borrow("U01", "STUDENT", "B-1");
        fixture.library.returnBook("U01", "B-1");

        assertEquals(BookStatus.AVAILABLE, fixture.books.require("B-1").status());
        assertEquals(1, fixture.library.getBorrowRecordCount());
    }
}
