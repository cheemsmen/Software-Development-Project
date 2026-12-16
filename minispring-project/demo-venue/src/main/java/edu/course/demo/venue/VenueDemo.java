package edu.course.demo.venue;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;

public class VenueDemo {
    public static void main(String[] args) {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("venueStore", VenueStore.class, ScopeType.SINGLETON);
            ctx.register("emailNotice", EmailNoticeSender.class, ScopeType.SINGLETON);
            ctx.register("venueService", VenueService.class, ScopeType.SINGLETON);

            ctx.start();

            VenueOperations service = ctx.getBean(VenueOperations.class);
            VenueOperations serviceAgain = ctx.getBean(VenueOperations.class);

            System.out.println("同一服务实例:" + (service == serviceAgain));

            String receipt = service.reserve("A-801", "教学楼 201", "小林");
            System.out.println(receipt);
            System.out.println("场地登记总数:" + service.getRegisteredCount());

            EmailNoticeSender sender = ctx.getBean(EmailNoticeSender.class);
            System.out.println("通知接收人:" + sender.recipients());
            System.out.println("通知内容:" + sender.messages());
            System.out.println("通知次数:" + sender.count());
            System.out.println("AOP轨迹:" + ctx.getInvocationTraceRecorder().getPhases());
        }
    }
}
