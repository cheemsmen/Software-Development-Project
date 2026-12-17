package edu.course.demo.library;

import edu.course.demo.library.state.BookStatus;
import edu.course.demo.library.store.BorrowRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * T15：图书借阅业务规则 B01—B05（借期、状态转换、拒绝操作的不变式）。
 * 对应验收场景 L01—L05。
 */
class LibraryBorrowRulesTest {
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
    @DisplayName("T15/L01 学生借阅 AVAILABLE 图书：14 天、转为 BORROWED、记录+1")
    void studentBorrowsForFourteenDays() {
        BorrowRecord record = fixture.library.borrow("U01", "STUDENT", "B-1");

        assertEquals(new BorrowRecord("U01", "B-1", 14), record);
        assertEquals(BookStatus.BORROWED, fixture.books.require("B-1").status());
        assertEquals(1, fixture.records.count());
    }

    @Test
    @DisplayName("T15/L02 教师借阅 AVAILABLE 图书：30 天、转为 BORROWED、记录+1")
    void teacherBorrowsForThirtyDays() {
        BorrowRecord record = fixture.library.borrow("T01", "TEACHER", "B-2");

        assertEquals(new BorrowRecord("T01", "B-2", 30), record);
        assertEquals(BookStatus.BORROWED, fixture.books.require("B-2").status());
        assertEquals(1, fixture.records.count());
    }

    @Test
    @DisplayName("T15/L03 重复借阅 BORROWED 图书被拒绝，状态与记录数不变")
    void borrowingBorrowedBookIsRejected() {
        fixture.library.borrow("U01", "STUDENT", "B-1");

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> fixture.library.borrow("U02", "STUDENT", "B-1"));

        assertEquals("图书已借出，无法重复借阅", exception.getMessage());
        assertEquals(BookStatus.BORROWED, fixture.books.require("B-1").status());
        assertEquals(1, fixture.records.count(), "被拒绝的操作不得新增借阅记录");
    }

    @Test
    @DisplayName("T15/L04 借阅 MAINTENANCE 图书被拒绝，状态与记录数不变")
    void borrowingMaintenanceBookIsRejected() {
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> fixture.library.borrow("U03", "STUDENT", "B-3"));

        assertEquals("图书维修中，无法借阅", exception.getMessage());
        assertEquals(BookStatus.MAINTENANCE, fixture.books.require("B-3").status());
        assertEquals(0, fixture.records.count());
    }

    @Test
    @DisplayName("T15/L05 归还 BORROWED 图书后恢复 AVAILABLE 并可再次借阅")
    void returnedBookCanBeBorrowedAgain() {
        fixture.library.borrow("U01", "STUDENT", "B-1");
        fixture.library.returnBook("U01", "B-1");

        assertEquals(BookStatus.AVAILABLE, fixture.books.require("B-1").status());

        BorrowRecord second = fixture.library.borrow("U02", "TEACHER", "B-1");

        assertEquals(30, second.loanDays(), "再次借阅按新借阅者身份重新计算借期");
        assertEquals(BookStatus.BORROWED, fixture.books.require("B-1").status());
        assertEquals(2, fixture.records.count());
    }

    @Test
    @DisplayName("T15 归还未借出的图书被拒绝，状态不变")
    void returningAvailableBookIsRejected() {
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> fixture.library.returnBook("U01", "B-1"));

        assertEquals("图书尚未借出，无法归还", exception.getMessage());
        assertEquals(BookStatus.AVAILABLE, fixture.books.require("B-1").status());
        assertEquals(0, fixture.records.count());
    }

    @Test
    @DisplayName("T15 归还维修中的图书被拒绝，状态不变")
    void returningMaintenanceBookIsRejected() {
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> fixture.library.returnBook("U01", "B-3"));

        assertEquals("图书维修中，无法归还", exception.getMessage());
        assertEquals(BookStatus.MAINTENANCE, fixture.books.require("B-3").status());
    }

    @Test
    @DisplayName("T15 未知身份类别被拒绝，且不改变图书状态与记录")
    void unknownUserTypeIsRejected() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> fixture.library.borrow("U09", "GUEST", "B-1"));

        assertEquals("未知用户类型:GUEST", exception.getMessage());
        assertEquals(BookStatus.AVAILABLE, fixture.books.require("B-1").status());
        assertEquals(0, fixture.records.count());
    }

    @Test
    @DisplayName("T15 借阅不存在的图书被拒绝")
    void borrowingUnknownBookIsRejected() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> fixture.library.borrow("U01", "STUDENT", "B-404"));

        assertEquals("图书不存在:B-404", exception.getMessage());
        assertEquals(0, fixture.records.count());
    }
}
