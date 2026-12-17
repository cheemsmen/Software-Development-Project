package edu.course.minispring;

import edu.course.minispring.support.DependentService;
import edu.course.minispring.support.MonitoredPing;
import edu.course.minispring.support.NoticePort;
import edu.course.minispring.support.Ping;
import edu.course.minispring.support.PrototypeDependentBean;
import edu.course.minispring.support.Recorder;
import edu.course.minispring.support.SimpleService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * T12 / T13：MetricsBeanFactory 装饰器的统计语义，以及不改变原有获取行为的证明。
 */
class MetricsDecoratorTest {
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
    @DisplayName("T12 两次成功一次失败，统计三项准确且异常不被吞掉")
    void statsCountSuccessAndFailure() {
        context.register("ping", SimpleService.class, ScopeType.SINGLETON);
        context.start();
        assertEquals(new BeanAccessStats(0, 0, 0), context.getBeanAccessStats());

        context.getBean("ping");
        context.getBean(Ping.class);

        MiniSpringException failure = assertThrows(MiniSpringException.class,
                () -> context.getBean("absent"));
        assertEquals("Bean not found: absent", failure.getMessage(), "统计不得吞掉原异常");

        assertEquals(new BeanAccessStats(3, 2, 1), context.getBeanAccessStats());
    }

    @Test
    @DisplayName("T12 按类型获取失败同样计一次失败")
    void failedTypeLookupIsCountedOnce() {
        context.start();

        assertThrows(MiniSpringException.class, () -> context.getBean(NoticePort.class));

        assertEquals(new BeanAccessStats(1, 0, 1), context.getBeanAccessStats());
    }

    @Test
    @DisplayName("T12 register/start/close 与读取快照都不计入统计")
    void frameworkOperationsAreNotCounted() {
        context.register("ping", SimpleService.class, ScopeType.SINGLETON);
        assertEquals(new BeanAccessStats(0, 0, 0), context.getBeanAccessStats());

        context.start();
        assertEquals(new BeanAccessStats(0, 0, 0), context.getBeanAccessStats());

        context.getBean("ping");
        context.close();

        assertEquals(new BeanAccessStats(1, 1, 0), context.getBeanAccessStats(),
                "close 与读取统计快照不得计数");
    }

    @Test
    @DisplayName("T13 递归解析构造器依赖不增加对外 getBean 统计")
    void recursiveDependencyResolutionIsNotCounted() {
        context.register("ping", MonitoredPing.class, ScopeType.SINGLETON);
        context.register("dependent", DependentService.class, ScopeType.SINGLETON);
        context.start();

        context.getBean(DependentService.class);

        assertEquals(new BeanAccessStats(1, 1, 0), context.getBeanAccessStats(),
                "内部递归创建 ping 不是一次对外请求");

        context.getBean("dependent");

        assertEquals(new BeanAccessStats(2, 2, 0), context.getBeanAccessStats(),
                "singleton 命中也算一次对外请求");
    }

    @Test
    @DisplayName("T13 装饰器不改变作用域与代理语义")
    void decoratorPreservesScopeAndProxySemantics() {
        context.register("ping", MonitoredPing.class, ScopeType.SINGLETON);
        context.register("holder", PrototypeDependentBean.class, ScopeType.PROTOTYPE);
        context.start();

        PrototypeDependentBean first = context.getBean(PrototypeDependentBean.class);
        PrototypeDependentBean second = context.getBean(PrototypeDependentBean.class);
        assertNotSame(first, second, "prototype 语义不被装饰器改变");
        assertSame(first.dependency(), second.dependency(), "singleton 语义不被装饰器改变");

        Ping ping = context.getBean(Ping.class);
        assertEquals("pong", ping.ping());
        assertEquals(List.of("log-enter", "timer-start", "target", "timer-end", "log-exit"),
                context.getInvocationTraceRecorder().getPhases(),
                "代理增强不被装饰器改变");

        assertEquals(new BeanAccessStats(3, 3, 0), context.getBeanAccessStats());
    }

    @Test
    @DisplayName("T13 统计快照是不可变记录，重复读取不改变数值")
    void statsSnapshotIsStable() {
        context.register("ping", SimpleService.class, ScopeType.SINGLETON);
        context.start();
        context.getBean("ping");

        BeanAccessStats first = context.getBeanAccessStats();
        BeanAccessStats second = context.getBeanAccessStats();

        assertEquals(first, second);
        assertEquals(new BeanAccessStats(1, 1, 0), second);
    }
}
