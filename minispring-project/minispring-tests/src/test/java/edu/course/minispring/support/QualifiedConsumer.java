package edu.course.minispring.support;

import edu.course.minispring.annotation.Qualifier;

/** 使用 @Qualifier("mailNotice") 精确选择通知实现。 */
public class QualifiedConsumer {
    private final NoticePort port;

    public QualifiedConsumer(@Qualifier("mailNotice") NoticePort port) {
        this.port = port;
    }

    public String channel() {
        return port.channel();
    }
}
