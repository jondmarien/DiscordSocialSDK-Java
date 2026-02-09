package tech.chron0.discordsdk.enums;

/**
 * Controls which field is displayed as the primary status text in Discord.
 * Maps to {@code discordpp::StatusDisplayTypes} in the Discord Social SDK.
 *
 * @see <a href="https://discord.com/developers/docs/social-sdk/namespacediscordpp.html">Discord Social SDK Reference</a>
 */
public enum StatusDisplayType {
    NAME(0),
    STATE(1),
    DETAILS(2);

    private final int value;

    StatusDisplayType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static StatusDisplayType fromValue(int value) {
        for (StatusDisplayType type : values()) {
            if (type.value == value) return type;
        }
        throw new IllegalArgumentException("Unknown StatusDisplayType value: " + value);
    }
}
