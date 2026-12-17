package edu.course.minispring.support;

public class SmsNoticePort implements NoticePort {
    public SmsNoticePort() {
        Recorder.record("construct:smsNotice");
    }

    @Override
    public String channel() {
        return "sms";
    }
}
