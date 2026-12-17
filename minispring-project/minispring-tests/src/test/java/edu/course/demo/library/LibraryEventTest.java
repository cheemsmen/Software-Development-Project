package edu.course.demo.library;

import edu.course.demo.library.event.BorrowSucceededEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * T16：观察者语义——借阅成功同步发布一次事件，通知与审计各收到一次；失败不发布。
 */
class LibraryEventTest {
    private LibraryFixture fixture;

    @BeforeEach
    void setUp() {
        fixture = LibraryFixture.withEmail();
        fixture.seedBooks();
    }

    @AfterEach
    void tearDown() {
        fixture.close();
    }

    @Test
    @DisplayName("T16 借阅成功后通知监听器与审计监听器各收到一次")
    void successEventReachesBothListeners() {
        fixture.library.borrow("U01", "STUDENT", "B-1");

        assertEquals(2, fixture.publisher.listenerCount());
        assertEquals(1, fixture.audit.count());
        assertEquals(List.of("AUDIT:U01:B-1:14天"), fixture.audit.auditRecords());
        assertEquals(1, fixture.emailSender.count());
        assertEquals(List.of("U01"), fixture.emailSender.recipients());
        assertEquals(List.of("借阅成功:U01:B-1:14天"), fixture.emailSender.messages());
    }

    @Test
    @DisplayName("T16 事件负载包含用户、身份、图书与借期")
    void eventCarriesExpectedPayload() {
        List<BorrowSucceededEvent> events = new ArrayList<>();
        fixture.publisher.addListener(events::add);

        fixture.library.borrow("T01", "TEACHER", "B-2");

        assertEquals(List.of(new BorrowSucceededEvent("T01", "TEACHER", "B-2", 30)), events);
    }

    @Test
    @DisplayName("T16 借阅失败不发布事件，两个监听器都不被触发")
    void failedBorrowPublishesNoEvent() {
        fixture.library.borrow("U01", "STUDENT", "B-1");

        assertThrows(IllegalStateException.class,
                () -> fixture.library.borrow("U02", "STUDENT", "B-1"));
        assertThrows(IllegalStateException.class,
                () -> fixture.library.borrow("U03", "STUDENT", "B-3"));

        assertEquals(1, fixture.audit.count(), "只有第一次成功借阅产生审计记录");
        assertEquals(1, fixture.emailSender.count(), "只有第一次成功借阅发送通知");
        assertEquals(1, fixture.records.count());
    }

    @Test
    @DisplayName("T16 事件发布器拒绝空监听器")
    void publisherRejectsNullListener() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> fixture.publisher.addListener(null));

        assertEquals("监听器不能为空", exception.getMessage());
    }

    @Test
    @DisplayName("T16 多次成功借阅各自发布一次事件")
    void eachSuccessPublishesOnce() {
        fixture.library.borrow("U01", "STUDENT", "B-1");
        fixture.library.borrow("T01", "TEACHER", "B-2");

        assertEquals(2, fixture.audit.count());
        assertEquals(List.of("AUDIT:U01:B-1:14天", "AUDIT:T01:B-2:30天"),
                fixture.audit.auditRecords());
        assertEquals(2, fixture.emailSender.count());
    }
}
