package edu.course.minispring.support;

import edu.course.minispring.annotation.Qualifier;

/** @Qualifier 名称空白，属于非法声明。 */
public class BlankQualifierConsumer {
    private final NoticePort port;

    public BlankQualifierConsumer(@Qualifier(" ") NoticePort port) {
        this.port = port;
    }

    public String channel() {
        return port.channel();
    }
}
