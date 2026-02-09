package tech.chron0.discordsdk.enums;

/**
 * Bitmask flags for supported game platforms.
 * Maps to {@code discordpp::ActivityGamePlatforms} in the Discord Social SDK.
 * <p>
 * These are bitwise flags and can be combined with {@code |} (OR).
 * Example: {@code ActivityGamePlatform.DESKTOP.getValue() | ActivityGamePlatform.IOS.getValue()}
 *
 * @see <a href="https://discord.com/developers/docs/social-sdk/namespacediscordpp.html">Discord Social SDK Reference</a>
 */
public enum ActivityGamePlatform {
    DESKTOP(1),
    XBOX(2),
    SAMSUNG(4),
    IOS(8),
    ANDROID(16),
    EMBEDDED(32),
    PS4(64),
    PS5(128);

    private final int value;

    ActivityGamePlatform(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    /**
     * Combines multiple platform flags into a single bitmask.
     *
     * @param platforms the platforms to combine
     * @return the combined bitmask value
     */
    public static int combine(ActivityGamePlatform... platforms) {
        int result = 0;
        for (ActivityGamePlatform p : platforms) {
            result |= p.value;
        }
        return result;
    }
}
