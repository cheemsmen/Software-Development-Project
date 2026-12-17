package edu.course.minispring.support;

import edu.course.minispring.annotation.Qualifier;

/** @Qualifier 指向不存在的 Bean 名称。 */
public class MissingQualifierConsumer {
    private final NoticePort port;

    public MissingQualifierConsumer(@Qualifier("noSuchNotice") NoticePort port) {
        this.port = port;
    }

    public String channel() {
        return port.channel();
    }
}
