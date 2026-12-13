package edu.course.minispring;

public record BeanAccessStats(
        long totalRequests,
        long successfulRequests,
        long failedRequests) {
    public BeanAccessStats {
        if (totalRequests < 0 || successfulRequests < 0 || failedRequests < 0) {
            throw new MiniSpringException("Bean access counts must not be negative");
        }
        if (totalRequests != successfulRequests + failedRequests) {
            throw new MiniSpringException(
                    "totalRequests must equal successfulRequests + failedRequests");
        }
    }
}
