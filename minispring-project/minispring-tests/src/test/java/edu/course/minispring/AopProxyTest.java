package edu.course.minispring;

import edu.course.minispring.aop.InvocationTraceRecorder;
import edu.course.minispring.support.FailingPort;
import edu.course.minispring.support.FailingService;
import edu.course.minispring.support.Greeting;
import edu.course.minispring.support.GreetingService;
import edu.course.minispring.support.MonitoredPing;
import edu.course.minispring.support.NoInterfaceMonitoredService;
import edu.course.minispring.support.OuterService;
import edu.course.minispring.support.Ping;
import edu.course.minispring.support.PrivateMonitoredService;
import edu.course.minispring.support.Recorder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T09 / T10 / T11：JDK 动态代理、拦截器链顺序、异常传播与代理注入语义。
 */
class AopProxyTest {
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
    @DisplayName("T09 监控方法轨迹为 log-enter→timer-start→target→timer-end→log-exit，目标只执行一次")
    void monitoredCallRecordsFixedChain() {
        context.register("greeting", GreetingService.class, ScopeType.SINGLETON);
        context.start();
        Greeting greeting = context.getBean(Greeting.class);

        assertEquals("hello 小林", greeting.greet("小林"));

        InvocationTraceRecorder recorder = context.getInvocationTraceRecorder();
        assertEquals(List.of("log-enter", "timer-start", "target", "timer-end", "log-exit"),
                recorder.getPhases());
        assertEquals(1, Recorder.count("target:greet"), "责任链不得重复执行目标方法");

        InvocationTraceRecorder.TraceEntry timerEnd = recorder.getEntries().stream()
                .filter(entry -> entry.phase().equals("timer-end"))
                .findFirst()
                .orElseThrow();
        // 代理入口收到的是接口方法，因此轨迹记录的是被调用接口及其方法名（当前实现的实际语义）
        assertEquals(Greeting.class.getName(), timerEnd.className());
        assertEquals("greet", timerEnd.methodName());
        assertTrue(timerEnd.durationNanos() >= 0L);
    }

    @Test
    @DisplayName("T09 未标注 @Monitored 的方法不会被增强")
    void unmonitoredMethodSkipsInterceptors() {
        context.register("greeting", GreetingService.class, ScopeType.SINGLETON);
        context.start();
        Greeting greeting = context.getBean(Greeting.class);

        assertEquals("bye 小林", greeting.farewell("小林"));

        assertEquals(List.of(), context.getInvocationTraceRecorder().getPhases(),
                "未标注方法不应产生任何拦截轨迹");
        assertEquals(1, Recorder.count("target:farewell"));
    }

    @Test
    @DisplayName("T10 目标抛出运行时异常时原样传播，且两层 finally 仍然记录轨迹")
    void runtimeExceptionPropagatesThroughChain() {
        context.register("failing", FailingService.class, ScopeType.SINGLETON);
        context.start();
        FailingPort port = context.getBean(FailingPort.class);

        IllegalStateException exception = assertThrows(IllegalStateException.class, port::fail);

        assertEquals("boom", exception.getMessage(), "业务异常必须原样传播");
        assertEquals(List.of("log-enter", "timer-start", "target", "timer-end", "log-exit"),
                context.getInvocationTraceRecorder().getPhases(),
                "异常路径下 timer-end 与 log-exit 仍须执行");
        assertEquals(1, Recorder.count("target:fail"));
    }

    @Test
    @DisplayName("T11 注入到其他 Bean 的接口依赖仍然是代理，调用仍被增强")
    void injectedDependencyIsStillProxied() {
        context.register("ping", MonitoredPing.class, ScopeType.SINGLETON);
        context.register("outer", OuterService.class, ScopeType.SINGLETON);
        context.start();

        OuterService outer = context.getBean(OuterService.class);
        assertEquals("pong", outer.call());

        assertEquals(List.of("log-enter", "timer-start", "target", "timer-end", "log-exit"),
                context.getInvocationTraceRecorder().getPhases());
    }

    @Test
    @DisplayName("T11 按具体实现类获取被代理的 Bean 时给出清晰类型错误")
    void proxiedBeanCannotBeFetchedByConcreteType() {
        context.register("greeting", GreetingService.class, ScopeType.SINGLETON);
        context.start();

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.getBean(GreetingService.class));

        assertTrue(exception.getMessage().contains("is proxied and cannot be retrieved by concrete type"),
                exception.getMessage());
        assertTrue(exception.getMessage().contains("request it by an implemented interface"),
                exception.getMessage());
    }

    @Test
    @DisplayName("T21-异常 标注 @Monitored 但未实现接口时报告明确异常")
    void monitoredWithoutInterfaceFails() {
        context.register("worker", NoInterfaceMonitoredService.class, ScopeType.SINGLETON);
        context.start();

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.getBean("worker"));

        assertTrue(exception.getMessage().contains("must implement at least one interface"),
                exception.getMessage());
    }

    @Test
    @DisplayName("T21-异常 @Monitored 标在非 public 方法上被拒绝")
    void monitoredOnNonPublicMethodIsRejected() {
        context.register("service", PrivateMonitoredService.class, ScopeType.SINGLETON);
        context.start();

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.getBean("service"));

        assertTrue(exception.getMessage().contains("@Monitored method must be public and non-static"),
                exception.getMessage());
    }

    @Test
    @DisplayName("T11 对外对象是 JDK 代理且保留接口全部方法")
    void exposedObjectIsJdkProxy() {
        context.register("greeting", GreetingService.class, ScopeType.SINGLETON);
        context.start();

        Object bean = context.getBean(Greeting.class);

        assertTrue(Proxy.isProxyClass(bean.getClass()));
        assertInstanceOf(Greeting.class, bean);
    }
}
