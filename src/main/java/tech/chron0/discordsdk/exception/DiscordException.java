package tech.chron0.discordsdk.exception;

/**
 * Exception thrown when a Discord Social SDK operation fails.
 */
public class DiscordException extends RuntimeException {

    public DiscordException(String message) {
        super(message);
    }

    public DiscordException(String message, Throwable cause) {
        super(message, cause);
    }
}
