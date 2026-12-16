package edu.course.demo.library.notice;

import edu.course.demo.library.LegacySmsClient;

public class SmsNoticeAdapter implements NoticeSender {
    private final LegacySmsClient legacySmsClient;

    public SmsNoticeAdapter(LegacySmsClient legacySmsClient) {
        this.legacySmsClient = legacySmsClient;
    }

    @Override
    public void send(String recipient, String message) {
        boolean success = legacySmsClient.pushText(recipient, message);
        if (!success) {
            throw new IllegalStateException("短信通知发送失败:" + recipient);
        }
    }
}
