package edu.course.demo.library;

import java.util.ArrayList;
import java.util.List;

public final class LegacySmsClient {
    private boolean nextSuccess = true;
    private final List<String> calls = new ArrayList<>();

    public boolean pushText(String phone, String text) {
        calls.add(phone + ":" + text);
        return nextSuccess;
    }

    // 包内测试辅助：不改变 public 方法签名
    void setNextSuccess(boolean nextSuccess) {
        this.nextSuccess = nextSuccess;
    }

    List<String> calls() {
        return calls;
    }
}
