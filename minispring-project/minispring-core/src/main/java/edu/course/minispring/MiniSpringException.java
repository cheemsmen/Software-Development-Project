package edu.course.minispring;

/**
 * Base exception for all failures reported by MiniSpring.
 */
public class MiniSpringException extends RuntimeException {
    public MiniSpringException(String message) {
        super(message);
    }

    public MiniSpringException(String message, Throwable cause) {
        super(message, cause);
    }
}
