package edu.course.minispring.support;

public class MailNoticePort implements NoticePort {
    public MailNoticePort() {
        Recorder.record("construct:mailNotice");
    }

    @Override
    public String channel() {
        return "mail";
    }
}
