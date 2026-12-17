package edu.course.minispring;

import edu.course.minispring.support.CircularA;
import edu.course.minispring.support.CircularB;
import edu.course.minispring.support.ExplodingBean;
import edu.course.minispring.support.Recorder;
import edu.course.minispring.support.SimpleService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * T07：构造器循环依赖检测、完整路径报告、失败后创建标记与缓存复位。
 */
class CircularDependencyTest {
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
    @DisplayName("T07 A→B→A 报循环依赖并展示完整路径")
    void circularDependencyReportsFullPath() {
        context.register("a", CircularA.class, ScopeType.SINGLETON);
        context.register("b", CircularB.class, ScopeType.SINGLETON);
        context.start();

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.getBean("a"));

        assertEquals("Circular constructor dependency: a -> b -> a", exception.getMessage());
    }

    @Test
    @DisplayName("T07 失败后创建标记复位，可以再次尝试并得到同样的错误")
    void creationMarkerIsResetAfterFailure() {
        context.register("a", CircularA.class, ScopeType.SINGLETON);
        context.register("b", CircularB.class, ScopeType.SINGLETON);
        context.start();

        MiniSpringException first = assertThrows(MiniSpringException.class,
                () -> context.getBean("a"));
        MiniSpringException second = assertThrows(MiniSpringException.class,
                () -> context.getBean("a"));

        assertEquals(first.getMessage(), second.getMessage());
        assertEquals("Circular constructor dependency: a -> b -> a", second.getMessage(),
                "标记未复位时路径会被错误拼接");
    }

    @Test
    @DisplayName("T07 循环依赖失败后其他 Bean 仍可正常创建")
    void otherBeansStillWorkAfterCircularFailure() {
        context.register("ping", SimpleService.class, ScopeType.SINGLETON);
        context.register("a", CircularA.class, ScopeType.SINGLETON);
        context.register("b", CircularB.class, ScopeType.SINGLETON);
        context.start();

        assertThrows(MiniSpringException.class, () -> context.getBean("a"));

        assertInstanceOf(SimpleService.class, context.getBean("ping"),
                "失败路径不得阻塞其他 Bean 的创建");
    }

    @Test
    @DisplayName("T07 创建失败的对象不进入 singleton 缓存，下次请求会重新构造")
    void failedCreationIsNotCached() {
        context.register("boom", ExplodingBean.class, ScopeType.SINGLETON);
        context.start();

        assertThrows(MiniSpringException.class, () -> context.getBean("boom"));
        assertThrows(MiniSpringException.class, () -> context.getBean("boom"));

        assertEquals(2, Recorder.count("construct:exploding"),
                "失败对象若被缓存，第二次请求不会再走构造器");
    }
}
