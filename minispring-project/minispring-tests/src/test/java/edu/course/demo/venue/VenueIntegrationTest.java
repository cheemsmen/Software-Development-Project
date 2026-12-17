package edu.course.demo.venue;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T14：真实容器装配场地登记应用，验证回执、记录数、模拟通知与 AOP 增强。
 * 对应验收场景 V01、V02。
 */
class VenueIntegrationTest {
    private MiniApplicationContext context;

    @BeforeEach
    void setUp() {
        context = new MiniApplicationContext();
        context.register("venueStore", VenueStore.class, ScopeType.SINGLETON);
        context.register("emailNotice", EmailNoticeSender.class, ScopeType.SINGLETON);
        context.register("venueService", VenueService.class, ScopeType.SINGLETON);
        context.start();
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @Test
    @DisplayName("T14/V01 场地登记返回回执、记录数+1、向负责人发送同内容通知")
    void reserveRegistersRoomAndNotifiesLeader() {
        VenueOperations service = context.getBean(VenueOperations.class);

        String receipt = service.reserve("A-801", "教学楼201", "小林");

        assertEquals("场地已登记:A-801:教学楼201", receipt);
        assertEquals(1, service.getRegisteredCount(), "登记总数应增加 1");

        EmailNoticeSender sender = context.getBean(EmailNoticeSender.class);
        assertEquals(List.of("小林"), sender.recipients());
        assertEquals(List.of(receipt), sender.messages(), "通知内容必须与回执完全一致");
        assertEquals(1, sender.count());
    }

    @Test
    @DisplayName("T14 reserve 方法经代理增强，拦截轨迹完整且目标只执行一次")
    void reserveIsMonitored() {
        VenueOperations service = context.getBean(VenueOperations.class);

        service.reserve("A-801", "教学楼201", "小林");

        assertEquals(List.of("log-enter", "timer-start", "target", "timer-end", "log-exit"),
                context.getInvocationTraceRecorder().getPhases());
        assertEquals("reserve", context.getInvocationTraceRecorder().getEntries().getFirst().methodName());
        assertEquals(1, service.getRegisteredCount());
    }

    @Test
    @DisplayName("T14/V02 两次获取场地服务接口为同一 singleton 代理")
    void venueServiceIsSingletonProxy() {
        VenueOperations first = context.getBean(VenueOperations.class);
        VenueOperations second = context.getBean(VenueOperations.class);

        assertSame(first, second);
        assertTrue(Proxy.isProxyClass(first.getClass()), "对外对象应为 JDK 动态代理");
    }

    @Test
    @DisplayName("T14 未标注 @Monitored 的查询方法不产生拦截轨迹")
    void countQueryIsNotIntercepted() {
        VenueOperations service = context.getBean(VenueOperations.class);

        assertEquals(0, service.getRegisteredCount());

        assertEquals(List.of(), context.getInvocationTraceRecorder().getPhases());
    }

    @Test
    @DisplayName("T14 多次登记按顺序累积记录")
    void multipleReservationsAccumulate() {
        VenueOperations service = context.getBean(VenueOperations.class);

        service.reserve("A-801", "教学楼201", "小林");
        service.reserve("A-802", "教学楼202", "小周");

        assertEquals(2, service.getRegisteredCount());
        EmailNoticeSender sender = context.getBean(EmailNoticeSender.class);
        assertEquals(List.of("小林", "小周"), sender.recipients());
        assertEquals(List.of("场地已登记:A-801:教学楼201", "场地已登记:A-802:教学楼202"),
                sender.messages());
    }
}
