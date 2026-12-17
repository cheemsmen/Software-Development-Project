package edu.course.demo.library;

import edu.course.demo.library.notice.SmsNoticeAdapter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T17：适配器模式——NoticeSender 与不可修改的 LegacySmsClient 之间的兼容层。
 * 对应验收场景 L08。
 */
class SmsAdapterTest {

    @Test
    @DisplayName("T17 适配器把 send 映射为 pushText，参数顺序与内容正确")
    void adapterDelegatesToLegacyClient() {
        LegacySmsClient legacy = new LegacySmsClient();
        SmsNoticeAdapter adapter = new SmsNoticeAdapter(legacy);

        adapter.send("13800000001", "借阅成功");

        assertEquals(List.of("13800000001:借阅成功"), legacy.calls());
        assertEquals(1, legacy.calls().size(), "第三方接口只能被调用一次");
    }

    @Test
    @DisplayName("T17/L08 pushText 返回 false 时映射为可识别的通知失败异常")
    void adapterMapsFalseResultToException() {
        LegacySmsClient legacy = new LegacySmsClient();
        SmsNoticeAdapter adapter = new SmsNoticeAdapter(legacy);
        legacy.setNextSuccess(false);

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> adapter.send("13800000001", "借阅成功"));

        assertEquals("短信通知发送失败:13800000001", exception.getMessage());
        assertEquals(1, legacy.calls().size());
    }

    @Test
    @DisplayName("T17 第三方组件类声明与公开方法签名未被修改")
    void legacyClientSignatureIsUnchanged() throws NoSuchMethodException {
        assertTrue(Modifier.isFinal(LegacySmsClient.class.getModifiers()),
                "LegacySmsClient 必须保持 final");

        Method pushText = LegacySmsClient.class.getMethod("pushText", String.class, String.class);
        assertEquals(boolean.class, pushText.getReturnType());
        assertTrue(Modifier.isPublic(pushText.getModifiers()));
    }

    @Test
    @DisplayName("T17 适配器实现 NoticeSender 接口，可被容器按接口注入")
    void adapterImplementsNoticeContract() {
        assertTrue(edu.course.demo.library.notice.NoticeSender.class
                .isAssignableFrom(SmsNoticeAdapter.class));

        SmsNoticeAdapter adapter = new SmsNoticeAdapter(new LegacySmsClient());
        assertTrue(adapter instanceof edu.course.demo.library.notice.NoticeSender);
    }
}
