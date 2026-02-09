package tech.chron0.discordsdk;

import tech.chron0.discordsdk.enums.ActivityGamePlatform;
import tech.chron0.discordsdk.enums.ActivityType;
import tech.chron0.discordsdk.enums.StatusDisplayType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Java API layer.
 * <p>
 * Note: These tests verify the Java wrapper logic only.
 * Integration tests with the real native library require the Discord Social SDK
 * DLL and a running Discord client.
 */
class ActivityTest {

    @Test
    void activityTypeValues() {
        assertEquals(0, ActivityType.PLAYING.getValue());
        assertEquals(1, ActivityType.STREAMING.getValue());
        assertEquals(2, ActivityType.LISTENING.getValue());
        assertEquals(3, ActivityType.WATCHING.getValue());
        assertEquals(4, ActivityType.CUSTOM_STATUS.getValue());
        assertEquals(5, ActivityType.COMPETING.getValue());
        assertEquals(6, ActivityType.HANG_STATUS.getValue());
    }

    @Test
    void activityTypeFromValue() {
        assertEquals(ActivityType.PLAYING, ActivityType.fromValue(0));
        assertEquals(ActivityType.COMPETING, ActivityType.fromValue(5));
        assertThrows(IllegalArgumentException.class, () -> ActivityType.fromValue(99));
    }

    @Test
    void statusDisplayTypeValues() {
        assertEquals(0, StatusDisplayType.NAME.getValue());
        assertEquals(1, StatusDisplayType.STATE.getValue());
        assertEquals(2, StatusDisplayType.DETAILS.getValue());
    }

    @Test
    void platformCombine() {
        int desktop = ActivityGamePlatform.DESKTOP.getValue();
        assertEquals(1, desktop);

        int desktopAndIos = ActivityGamePlatform.combine(
                ActivityGamePlatform.DESKTOP,
                ActivityGamePlatform.IOS
        );
        assertEquals(1 | 8, desktopAndIos);

        int all = ActivityGamePlatform.combine(
                ActivityGamePlatform.DESKTOP,
                ActivityGamePlatform.XBOX,
                ActivityGamePlatform.SAMSUNG,
                ActivityGamePlatform.IOS,
                ActivityGamePlatform.ANDROID,
                ActivityGamePlatform.EMBEDDED,
                ActivityGamePlatform.PS4,
                ActivityGamePlatform.PS5
        );
        assertEquals(1 | 2 | 4 | 8 | 16 | 32 | 64 | 128, all);
    }
}
