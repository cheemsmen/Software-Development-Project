package edu.course.minispring;

import edu.course.minispring.support.AbstractBean;
import edu.course.minispring.support.ExplodingBean;
import edu.course.minispring.support.Ping;
import edu.course.minispring.support.Recorder;
import edu.course.minispring.support.SimpleService;
import edu.course.minispring.support.TwoConstructorBean;
import edu.course.minispring.support.ValueParamBean;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 补充异常测试：Bean 定义合法性（具体类、唯一 public 构造器、值类型参数、构造器抛异常）。
 */
class DefinitionValidationTest {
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
    @DisplayName("T19-异常 存在多个 public 构造器时明确报错")
    void multiplePublicConstructorsAreRejected() {
        context.register("two", TwoConstructorBean.class, ScopeType.SINGLETON);
        context.start();

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.getBean("two"));

        assertTrue(exception.getMessage().contains("must have exactly one public constructor"),
                exception.getMessage());
        assertTrue(exception.getMessage().contains("found 2"), exception.getMessage());
    }

    @Test
    @DisplayName("T19-异常 值类型构造器参数不被支持")
    void valueTypeConstructorParameterIsRejected() {
        context.register("value", ValueParamBean.class, ScopeType.SINGLETON);
        context.start();

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.getBean("value"));

        assertTrue(exception.getMessage().contains("Value-type constructor parameter"),
                exception.getMessage());
    }

    @Test
    @DisplayName("T19-异常 接口与抽象类不能注册为 Bean")
    void interfaceAndAbstractClassAreRejected() {
        assertTrue(assertThrows(MiniSpringException.class,
                () -> context.register("ping", Ping.class, ScopeType.SINGLETON))
                .getMessage().contains("must be a concrete class"));

        assertTrue(assertThrows(MiniSpringException.class,
                () -> context.register("abstract", AbstractBean.class, ScopeType.SINGLETON))
                .getMessage().contains("must be a concrete class"));
    }

    @Test
    @DisplayName("T19-异常 构造器异常被包装为框架异常并保留原因")
    void constructorFailureIsWrapped() {
        context.register("boom", ExplodingBean.class, ScopeType.SINGLETON);
        context.start();

        MiniSpringException exception = assertThrows(MiniSpringException.class,
                () -> context.getBean("boom"));

        assertTrue(exception.getMessage().contains("Constructor for bean 'boom' threw an exception"),
                exception.getMessage());
        assertInstanceOf(IllegalStateException.class, exception.getCause());
    }

    @Test
    @DisplayName("T19-异常 创建失败不会破坏后续其他 Bean 的创建")
    void failedCreationDoesNotBreakOtherBeans() {
        context.register("boom", ExplodingBean.class, ScopeType.SINGLETON);
        context.register("ping", SimpleService.class, ScopeType.SINGLETON);
        context.start();

        assertThrows(MiniSpringException.class, () -> context.getBean("boom"));
        Object bean = context.getBean("ping");

        assertInstanceOf(Ping.class, bean);
        assertTrue(Recorder.count("construct:simple") >= 1);
    }
}
