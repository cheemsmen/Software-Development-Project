package edu.course.demo.library.notice;

import java.util.ArrayList;
import java.util.List;

public class EmailNoticeSender implements NoticeSender {
    private final List<String> recipients = new ArrayList<>();
    private final List<String> messages = new ArrayList<>();

    @Override
    public void send(String recipient, String message) {
        recipients.add(recipient);
        messages.add(message);
    }

    public List<String> recipients() {
        return recipients;
    }

    public List<String> messages() {
        return messages;
    }

    public int count() {
        return messages.size();
    }
}
