package edu.course.demo.venue;

import java.util.ArrayList;
import java.util.List;

public class VenueStore {
    private final List<String> records = new ArrayList<>();

    public void save(String activityId, String room) {
        records.add(activityId + ":" + room);
    }

    public int count() {
        return records.size();
    }
}
