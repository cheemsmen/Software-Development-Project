package edu.course.minispring.support;

/** 未使用 @Qualifier 的同类型依赖，用于构造歧义场景。 */
public class AmbiguousConsumer {
    private final NoticePort port;

    public AmbiguousConsumer(NoticePort port) {
        this.port = port;
    }

    public String channel() {
        return port.channel();
    }
}
