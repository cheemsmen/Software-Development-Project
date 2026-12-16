package edu.course.demo.venue;

import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.annotation.Qualifier;

public class VenueService implements VenueOperations {
    private final VenueStore store;
    private final NoticeSender noticeSender;

    public VenueService(
            VenueStore store,
            @Qualifier("emailNotice") NoticeSender noticeSender) {
        this.store = store;
        this.noticeSender = noticeSender;
    }

    @Override
    @Monitored
    public String reserve(String activityId, String room, String leader) {
        store.save(activityId, room);

        String receipt = "场地已登记:" + activityId + ":" + room;
        noticeSender.send(leader, receipt);

        return receipt;
    }

    @Override
    public int getRegisteredCount() {
        return store.count();
    }
}
