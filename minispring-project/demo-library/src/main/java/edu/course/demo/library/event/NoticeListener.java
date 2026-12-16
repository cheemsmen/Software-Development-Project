package edu.course.demo.library.event;

import edu.course.demo.library.notice.NoticeSender;

public class NoticeListener implements BorrowSucceededListener {
    private final NoticeSender noticeSender;

    public NoticeListener(NoticeSender noticeSender) {
        this.noticeSender = noticeSender;
    }

    @Override
    public void onBorrowSucceeded(BorrowSucceededEvent event) {
        String message = "借阅成功:" + event.userId()
                + ":" + event.bookId()
                + ":" + event.loanDays() + "天";
        noticeSender.send(event.userId(), message);
    }
}
