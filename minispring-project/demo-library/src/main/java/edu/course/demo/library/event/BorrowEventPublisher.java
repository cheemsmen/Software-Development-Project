package edu.course.demo.library.event;

import java.util.ArrayList;
import java.util.List;

public class BorrowEventPublisher {
    private final List<BorrowSucceededListener> listeners = new ArrayList<>();

    public void addListener(BorrowSucceededListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("监听器不能为空");
        }
        listeners.add(listener);
    }

    public void publish(BorrowSucceededEvent event) {
        for (BorrowSucceededListener listener : listeners) {
            listener.onBorrowSucceeded(event);
        }
    }

    public int listenerCount() {
        return listeners.size();
    }
}
