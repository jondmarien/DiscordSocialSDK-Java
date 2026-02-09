import tech.chron0.discordsdk.Activity;
import tech.chron0.discordsdk.DiscordClient;
import tech.chron0.discordsdk.enums.ActivityGamePlatform;
import tech.chron0.discordsdk.enums.ActivityType;
import tech.chron0.discordsdk.enums.StatusDisplayType;

/**
 * Minimal example: set Discord Rich Presence using the Discord Social SDK.
 * <p>
 * Prerequisites:
 * <ol>
 *   <li>Download the Discord Social SDK from the Developer Portal</li>
 *   <li>Place {@code discord_partner_sdk.dll} (or .so/.dylib) in the {@code libs/} folder</li>
 *   <li>Run with: {@code java -Djna.library.path=libs -cp ... BasicPresence}</li>
 * </ol>
 */
public class BasicPresence {

    // Replace with your Discord Application ID from the Developer Portal
    private static final long APP_ID = 1457789708753965206L;

    public static void main(String[] args) throws Exception {
        System.out.println("Starting Discord Rich Presence...");

        try (DiscordClient client = new DiscordClient(APP_ID)) {
            try (Activity activity = new Activity()) {
                activity.setType(ActivityType.PLAYING)
                        .setDetails("Security Testing")
                        .setState("Bug Bounty Hunting")
                        .setStatusDisplayType(StatusDisplayType.NAME)
                        .setLargeImage("burp", "Burp Suite Professional")
                        .setSmallImage("shield", "Protected")
                        .setStartTimestamp(System.currentTimeMillis() / 1000)
                        .setSupportedPlatforms(ActivityGamePlatform.DESKTOP.getValue());

                client.updateRichPresence(activity);
                System.out.println("Rich Presence updated!");
            }

            // Keep the process alive and pump callbacks
            System.out.println("Running callbacks for 60 seconds... (Ctrl+C to stop)");
            for (int i = 0; i < 60; i++) {
                client.runCallbacks();
                Thread.sleep(1000);
            }
        }

        System.out.println("Done.");
    }
}
