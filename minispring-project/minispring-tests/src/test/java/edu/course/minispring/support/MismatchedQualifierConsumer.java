package edu.course.minispring.support;

import edu.course.minispring.annotation.Qualifier;

/** @Qualifier 指向的 Bean 类型与参数类型不兼容。 */
public class MismatchedQualifierConsumer {
    private final Ping ping;

    public MismatchedQualifierConsumer(@Qualifier("mailNotice") Ping ping) {
        this.ping = ping;
    }

    public String ping() {
        return ping.ping();
    }
}
