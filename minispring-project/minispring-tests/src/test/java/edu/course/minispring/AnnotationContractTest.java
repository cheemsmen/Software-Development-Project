package edu.course.minispring;

import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;
import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.annotation.Qualifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 补充测试：四个自定义注解的保留策略与作用目标。
 * 注解语义错误会导致容器在运行时无法反射识别，属于最基础的契约。
 */
class AnnotationContractTest {

    @Test
    @DisplayName("T00 四个自定义注解均为 RUNTIME 保留")
    void annotationsAreRuntimeRetained() {
        List<Class<?>> annotations =
                List.of(Qualifier.class, Init.class, Destroy.class, Monitored.class);
        for (Class<?> annotation : annotations) {
            Retention retention = annotation.getAnnotation(Retention.class);
            assertNotNull(retention, annotation.getSimpleName() + " 缺少 @Retention");
            assertEquals(RetentionPolicy.RUNTIME, retention.value(),
                    annotation.getSimpleName() + " 必须是 RUNTIME 保留");
        }
    }

    @Test
    @DisplayName("T00 @Qualifier 作用于参数，其余注解作用于方法")
    void annotationTargetsMatchUsage() {
        Target qualifierTarget = Qualifier.class.getAnnotation(Target.class);
        assertNotNull(qualifierTarget);
        assertEquals(List.of(ElementType.PARAMETER), Arrays.asList(qualifierTarget.value()));

        for (Class<?> annotation : List.of(Init.class, Destroy.class, Monitored.class)) {
            Target target = annotation.getAnnotation(Target.class);
            assertNotNull(target, annotation.getSimpleName() + " 缺少 @Target");
            assertEquals(List.of(ElementType.METHOD), Arrays.asList(target.value()),
                    annotation.getSimpleName());
        }
    }
}
