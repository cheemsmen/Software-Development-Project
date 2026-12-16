package edu.course.demo.library.store;

import java.util.ArrayList;
import java.util.List;

public class BorrowRecordStore {
    private final List<BorrowRecord> records = new ArrayList<>();

    public void save(BorrowRecord record) {
        records.add(record);
    }

    public int count() {
        return records.size();
    }

    public List<BorrowRecord> records() {
        return records;
    }
}
