package edu.course.demo.library.event;

import java.util.ArrayList;
import java.util.List;

public class AuditListener implements BorrowSucceededListener {
    private final List<String> auditRecords = new ArrayList<>();

    @Override
    public void onBorrowSucceeded(BorrowSucceededEvent event) {
        auditRecords.add("AUDIT:" + event.userId()
                + ":" + event.bookId()
                + ":" + event.loanDays() + "天");
    }

    public List<String> auditRecords() {
        return auditRecords;
    }

    public int count() {
        return auditRecords.size();
    }
}
