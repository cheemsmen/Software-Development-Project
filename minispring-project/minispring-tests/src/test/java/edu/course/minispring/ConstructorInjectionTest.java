package edu.course.minispring;

import edu.course.minispring.support.DependentService;
import edu.course.minispring.support.NoticePort;
import edu.course.minispring.support.Ping;
import edu.course.minispring.support.Recorder;
import edu.course.minispring.support.SimpleService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T04：唯一 public 构造器依赖注入、依赖复用、缺失依赖不注入 null。
 */
class ConstructorInjectionTest {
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
    @DisplayName("T04 构造器依赖按类型解析，@Init 在注入完成后执行")
    void constructorDependencyIsInjected() {
        context.register("ping", SimpleService.class, ScopeType.SINGLETON);
        context.register("dependent", DependentService.class, ScopeType.SINGLETON);
        context.start();

        DependentService service = context.getBean(DependentService.class);

        assertEquals("pong", service.delegate());
        assertTrue(Recorder.events().contains("init:dependent:true"),
                "@Init 执行时必须已经拿到依赖对象");
    }

    @Test
    @DisplayName("T04 singleton 依赖在多次获取中复用同一对象")
    void singletonDependencyIsReused() {
        context.register("ping", SimpleService.class, ScopeType.SINGLETON);
        context.register("dependent", DependentService.class, ScopeType.SINGLETON);
        context.start();

        DependentService first = context.getBean(DependentService.class);
        DependentService second = (DependentService) context.getBean("dependent");

        assertSame(first, second);
        assertSame(first.dependency(), second.dependency());
        assertEquals(1, Recorder.count("construct:simple"), "依赖 Bean 只创建一次");
        assertEquals(1, Recorder.count("construct:dependent"));
    }

    @Test
    @DisplayName("T19-异常 未注册的构造器依赖报缺失，不会静默 new")
    void missingDependencyIsReported() {
        context.register("dependent", DependentService.class, ScopeType.SINGLETON);
        context.start();

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.getBean("dependent"));

        assertTrue(exception.getMessage().startsWith("Missing dependency"), exception.getMessage());
        assertTrue(exception.getMessage().contains(Ping.class.getName()), exception.getMessage());
        assertEquals(0, Recorder.count("construct:dependent"), "依赖缺失时不得构造目标对象");
    }

    @Test
    @DisplayName("T19-异常 未注册类型作为按类型查询同样报缺失")
    void unregisteredTypeIsNotAutoDiscovered() {
        context.register("ping", SimpleService.class, ScopeType.SINGLETON);
        context.start();

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.getBean(NoticePort.class));

        assertTrue(exception.getMessage().startsWith("Bean not found for type"), exception.getMessage());
    }
}
