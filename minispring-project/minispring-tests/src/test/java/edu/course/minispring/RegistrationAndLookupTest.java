package edu.course.minispring;

import edu.course.minispring.support.MonitoredPing;
import edu.course.minispring.support.NoticePort;
import edu.course.minispring.support.Ping;
import edu.course.minispring.support.Recorder;
import edu.course.minispring.support.SimpleService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T01：显式注册、按名称/类型查找、按需创建；以及注册与生命周期状态的异常测试。
 */
class RegistrationAndLookupTest {
    private MiniApplicationContext context;

    @BeforeEach
    void setUp() {
        Recorder.reset();
        context = new MiniApplicationContext();
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @Test
    @DisplayName("T01 register 只保存定义，start 与首次 getBean 之前不创建对象")
    void registerOnlyStoresDefinition() {
        context.register("ping", SimpleService.class, ScopeType.SINGLETON);
        assertEquals(List.of(), Recorder.events(), "register 阶段不允许实例化");

        context.start();
        assertEquals(List.of(), Recorder.events(), "start 不预创建 singleton");

        Object byName = context.getBean("ping");
        assertInstanceOf(SimpleService.class, byName);
        assertEquals("pong", ((Ping) byName).ping());
        assertEquals(1, Recorder.count("construct:simple"), "首次 getBean 才创建对象");
    }

    @Test
    @DisplayName("T01 按业务接口类型查找得到同一 singleton")
    void lookupByInterfaceType() {
        context.register("ping", SimpleService.class, ScopeType.SINGLETON);
        context.start();

        Ping byType = context.getBean(Ping.class);
        Object byName = context.getBean("ping");

        assertEquals("pong", byType.ping());
        assertSame(byName, byType, "同一名称的 singleton 只能有一个对外对象");
    }

    @Test
    @DisplayName("T19-异常 重复注册同名 Bean 立即失败且不覆盖")
    void duplicateRegistrationFails() {
        context.register("ping", SimpleService.class, ScopeType.SINGLETON);

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.register("ping", MonitoredPing.class, ScopeType.SINGLETON));

        assertEquals("Bean name already registered: ping", exception.getMessage());
    }

    @Test
    @DisplayName("T19-异常 start 之后继续注册被拒绝")
    void registerAfterStartFails() {
        context.start();

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.register("ping", SimpleService.class, ScopeType.SINGLETON));

        assertTrue(exception.getMessage().contains("Cannot register while container is RUNNING"),
                exception.getMessage());
    }

    @Test
    @DisplayName("T19-异常 start 之前 getBean 被拒绝")
    void getBeanBeforeStartFails() {
        context.register("ping", SimpleService.class, ScopeType.SINGLETON);

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.getBean("ping"));

        assertTrue(exception.getMessage().contains("expected RUNNING"), exception.getMessage());
    }

    @Test
    @DisplayName("T19-异常 按名称与按类型获取未注册 Bean 均报缺失")
    void missingBeanReportsMissing() {
        context.register("ping", SimpleService.class, ScopeType.SINGLETON);
        context.start();

        MiniSpringException byName = assertThrows(MiniSpringException.class,
                () -> context.getBean("absent"));
        assertEquals("Bean not found: absent", byName.getMessage());

        MiniSpringException byType = assertThrows(MiniSpringException.class,
                () -> context.getBean(NoticePort.class));
        assertTrue(byType.getMessage().startsWith("Bean not found for type"), byType.getMessage());
    }

    @Test
    @DisplayName("T19-异常 close 幂等且关闭后 getBean 被拒绝")
    void closedContainerRejectsGetBean() {
        context.register("ping", SimpleService.class, ScopeType.SINGLETON);
        context.start();
        context.close();
        context.close();

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.getBean("ping"));

        assertTrue(exception.getMessage().contains("Container is closed"), exception.getMessage());
    }

    @Test
    @DisplayName("T19-异常 注册参数为空时给出明确错误")
    void registrationArgumentsAreValidated() {
        assertEquals("Bean name must not be blank",
                assertThrows(MiniSpringException.class,
                        () -> context.register(" ", SimpleService.class, ScopeType.SINGLETON))
                        .getMessage());
        assertEquals("Bean class for 'x' must not be null",
                assertThrows(MiniSpringException.class,
                        () -> context.register("x", null, ScopeType.SINGLETON))
                        .getMessage());
        assertEquals("Scope for bean 'x' must not be null",
                assertThrows(MiniSpringException.class,
                        () -> context.register("x", SimpleService.class, null))
                        .getMessage());
    }
}
