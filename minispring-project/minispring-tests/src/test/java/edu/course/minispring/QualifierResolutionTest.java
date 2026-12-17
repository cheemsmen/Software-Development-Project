package edu.course.minispring;

import edu.course.minispring.support.AmbiguousConsumer;
import edu.course.minispring.support.BlankQualifierConsumer;
import edu.course.minispring.support.MailNoticePort;
import edu.course.minispring.support.MismatchedQualifierConsumer;
import edu.course.minispring.support.MissingQualifierConsumer;
import edu.course.minispring.support.NoticePort;
import edu.course.minispring.support.QualifiedConsumer;
import edu.course.minispring.support.Recorder;
import edu.course.minispring.support.SmsNoticePort;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T05 / T06：同类型多候选的歧义报告，以及 @Qualifier 的精确选择与三类错误。
 */
class QualifierResolutionTest {
    private MiniApplicationContext context;

    @BeforeEach
    void setUp() {
        Recorder.reset();
        context = new MiniApplicationContext();
        context.register("mailNotice", MailNoticePort.class, ScopeType.SINGLETON);
        context.register("smsNotice", SmsNoticePort.class, ScopeType.SINGLETON);
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @Test
    @DisplayName("T05 两个同类型候选且无 @Qualifier 时报歧义并列出候选名称")
    void ambiguousDependencyIsReported() {
        context.register("consumer", AmbiguousConsumer.class, ScopeType.SINGLETON);
        context.start();

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.getBean("consumer"));

        assertTrue(exception.getMessage()
                        .startsWith("Multiple beans found for dependency type " + NoticePort.class.getName()),
                exception.getMessage());
        assertTrue(exception.getMessage().contains("mailNotice"), exception.getMessage());
        assertTrue(exception.getMessage().contains("smsNotice"), exception.getMessage());
        assertTrue(exception.getMessage().contains("use @Qualifier"), exception.getMessage());
    }

    @Test
    @DisplayName("T06 @Qualifier 精确选择指定名称的 Bean")
    void qualifierSelectsExpectedBean() {
        context.register("consumer", QualifiedConsumer.class, ScopeType.SINGLETON);
        context.start();

        QualifiedConsumer consumer = context.getBean(QualifiedConsumer.class);

        assertEquals("mail", consumer.channel());
        assertEquals(1, Recorder.count("construct:mailNotice"));
        assertEquals(0, Recorder.count("construct:smsNotice"), "未被选中的候选不应被创建");
    }

    @Test
    @DisplayName("T06-异常 @Qualifier 名称不存在时明确失败")
    void qualifierWithMissingNameFails() {
        context.register("consumer", MissingQualifierConsumer.class, ScopeType.SINGLETON);
        context.start();

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.getBean("consumer"));

        assertTrue(exception.getMessage().contains("@Qualifier references missing bean 'noSuchNotice'"),
                exception.getMessage());
    }

    @Test
    @DisplayName("T06-异常 @Qualifier 目标类型不兼容时明确失败")
    void qualifierWithIncompatibleTypeFails() {
        context.register("consumer", MismatchedQualifierConsumer.class, ScopeType.SINGLETON);
        context.start();

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.getBean("consumer"));

        assertTrue(exception.getMessage().contains("is not assignable to"), exception.getMessage());
    }

    @Test
    @DisplayName("T06-异常 @Qualifier 名称为空白时明确失败")
    void blankQualifierFails() {
        context.register("consumer", BlankQualifierConsumer.class, ScopeType.SINGLETON);
        context.start();

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.getBean("consumer"));

        assertTrue(exception.getMessage().contains("@Qualifier name must not be blank"),
                exception.getMessage());
    }
}
