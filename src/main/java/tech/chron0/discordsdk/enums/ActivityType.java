package tech.chron0.discordsdk.enums;

/**
 * Represents the type of activity a user is performing.
 * Maps to {@code discordpp::ActivityTypes} in the Discord Social SDK.
 *
 * @see <a href="https://discord.com/developers/docs/social-sdk/namespacediscordpp.html">Discord Social SDK Reference</a>
 */
public enum ActivityType {
    PLAYING(0),
    STREAMING(1),
    LISTENING(2),
    WATCHING(3),
    CUSTOM_STATUS(4),
    COMPETING(5),
    HANG_STATUS(6);

    private final int value;

    ActivityType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static ActivityType fromValue(int value) {
        for (ActivityType type : values()) {
            if (type.value == value) return type;
        }
        throw new IllegalArgumentException("Unknown ActivityType value: " + value);
    }
}
