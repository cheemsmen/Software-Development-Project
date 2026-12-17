package edu.course.minispring;

import edu.course.minispring.support.DestroyFailingBean;
import edu.course.minispring.support.Greeting;
import edu.course.minispring.support.GreetingService;
import edu.course.minispring.support.LifecycleBean;
import edu.course.minispring.support.MonitoredLifecycleBean;
import edu.course.minispring.support.Ping;
import edu.course.minispring.support.ProbeA;
import edu.course.minispring.support.ProbeB;
import edu.course.minispring.support.ProbeC;
import edu.course.minispring.support.PrototypeDependentBean;
import edu.course.minispring.support.Recorder;
import edu.course.minispring.support.SimpleService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T02 / T03 / T08：singleton 与 prototype 的对象身份、@Init/@Destroy 次数与销毁顺序。
 */
class ScopeAndLifecycleTest {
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
    @DisplayName("T02 singleton 两次获取为同一对外引用，构造与初始化各一次")
    void singletonIsCreatedOnce() {
        context.register("lifecycle", LifecycleBean.class, ScopeType.SINGLETON);
        context.start();

        Object first = context.getBean("lifecycle");
        Object second = context.getBean("lifecycle");

        assertSame(first, second);
        assertEquals(1, Recorder.count("construct:lifecycle"), "构造器只应执行一次");
        assertEquals(1, Recorder.count("init:lifecycle"), "@Init 只应执行一次");
        assertEquals("ready", ((Ping) first).ping());
    }

    @Test
    @DisplayName("T02 被增强的 singleton 两次获取仍是同一代理对象")
    void proxiedSingletonIsSameProxy() {
        context.register("greeting", GreetingService.class, ScopeType.SINGLETON);
        context.start();

        Greeting first = context.getBean(Greeting.class);
        Greeting second = context.getBean(Greeting.class);

        assertTrue(Proxy.isProxyClass(first.getClass()), "对外对象必须是 JDK 动态代理");
        assertSame(first, second);
        assertEquals(1, Recorder.count("construct:greeting"));
    }

    @Test
    @DisplayName("T03 prototype 两次获取为不同实例，且每次都执行初始化")
    void prototypeCreatesNewInstanceEachTime() {
        context.register("lifecycle", LifecycleBean.class, ScopeType.PROTOTYPE);
        context.start();

        Object first = context.getBean("lifecycle");
        Object second = context.getBean("lifecycle");

        assertNotSame(first, second);
        assertEquals(2, Recorder.count("construct:lifecycle"));
        assertEquals(2, Recorder.count("init:lifecycle"), "每个 prototype 对象都要完成初始化");
        assertEquals("ready", ((Ping) second).ping());
    }

    @Test
    @DisplayName("T03 prototype 注入的 singleton 依赖保持同一引用")
    void prototypeKeepsSingletonDependency() {
        context.register("ping", SimpleService.class, ScopeType.SINGLETON);
        context.register("holder", PrototypeDependentBean.class, ScopeType.PROTOTYPE);
        context.start();

        PrototypeDependentBean first = context.getBean(PrototypeDependentBean.class);
        PrototypeDependentBean second = context.getBean(PrototypeDependentBean.class);

        assertNotSame(first, second);
        assertSame(first.dependency(), second.dependency(), "singleton 依赖在多次创建中复用");
        assertEquals(1, Recorder.count("construct:simple"));
    }

    @Test
    @DisplayName("T08 @Init 与 @Destroy 各执行一次，重复 close 不重复销毁")
    void destroyRunsOnceEvenIfClosedTwice() {
        context.register("lifecycle", LifecycleBean.class, ScopeType.SINGLETON);
        context.start();
        LifecycleBean bean = (LifecycleBean) context.getBean("lifecycle");
        assertTrue(bean.initialized());

        context.close();
        context.close();

        assertEquals(1, Recorder.count("destroy:lifecycle"), "@Destroy 只能执行一次");
        assertFalse(bean.initialized(), "销毁回调应真正作用在目标对象上");
    }

    @Test
    @DisplayName("T08 单例按成功初始化的顺序逆序销毁")
    void singletonsAreDestroyedInReverseOrder() {
        context.register("probeA", ProbeA.class, ScopeType.SINGLETON);
        context.register("probeB", ProbeB.class, ScopeType.SINGLETON);
        context.register("probeC", ProbeC.class, ScopeType.SINGLETON);
        context.start();

        context.getBean("probeA");
        context.getBean("probeB");
        context.getBean("probeC");

        context.close();

        List<String> destroyEvents = Recorder.events().stream()
                .filter(event -> event.startsWith("destroy:"))
                .toList();
        assertEquals(List.of("destroy:ProbeC", "destroy:ProbeB", "destroy:ProbeA"), destroyEvents);
    }

    @Test
    @DisplayName("T08 prototype 对象不由容器自动销毁")
    void prototypeIsNotDestroyedByContainer() {
        context.register("lifecycle", LifecycleBean.class, ScopeType.PROTOTYPE);
        context.start();

        assertInstanceOf(LifecycleBean.class, context.getBean("lifecycle"));
        context.close();

        assertEquals(0, Recorder.count("destroy:lifecycle"), "prototype 生命周期由调用方负责");
    }

    @Test
    @DisplayName("T08 某个 @Destroy 抛异常时仍继续清理其他单例，并在最后报告错误")
    void destroyFailureDoesNotStopRemainingDestruction() {
        context.register("probeA", ProbeA.class, ScopeType.SINGLETON);
        context.register("badDestroy", DestroyFailingBean.class, ScopeType.SINGLETON);
        context.start();
        context.getBean("probeA");
        context.getBean("badDestroy");

        MiniSpringException exception = assertThrows(MiniSpringException.class, context::close);

        assertEquals("One or more bean destroy methods failed", exception.getMessage());
        assertEquals(1, exception.getSuppressed().length, "失败原因应以 suppressed 形式保留");
        MiniSpringException callbackFailure =
                assertInstanceOf(MiniSpringException.class, exception.getSuppressed()[0]);
        assertTrue(callbackFailure.getMessage()
                        .contains("@destroy method on bean 'badDestroy' threw an exception"),
                callbackFailure.getMessage());
        assertInstanceOf(IllegalStateException.class, callbackFailure.getCause(),
                "@Destroy 回调抛出的原始异常应作为 cause 保留");

        List<String> destroyEvents = Recorder.events().stream()
                .filter(event -> event.startsWith("destroy:"))
                .toList();
        assertEquals(List.of("destroy:fail", "destroy:ProbeA"), destroyEvents,
                "一个销毁失败不得中断其余单例的清理");
    }

    @Test
    @DisplayName("T08 被代理的 singleton 由原始目标对象执行 @Destroy")
    void proxiedSingletonDestroysTarget() {
        context.register("monitored", MonitoredLifecycleBean.class, ScopeType.SINGLETON);
        context.start();

        Ping proxy = context.getBean(Ping.class);
        assertTrue(Proxy.isProxyClass(proxy.getClass()), "对外对象应为代理");
        assertEquals("ready", proxy.ping());

        context.close();

        assertEquals(1, Recorder.count("destroy:monitoredLifecycle"),
                "容器必须保存原始目标对象来执行销毁");
        assertEquals(1, Recorder.count("init:monitoredLifecycle"));
    }
}
