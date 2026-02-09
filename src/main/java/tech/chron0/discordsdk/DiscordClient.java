package tech.chron0.discordsdk;

import com.sun.jna.Memory;
import com.sun.jna.Pointer;
import tech.chron0.discordsdk.exception.DiscordException;
import tech.chron0.discordsdk.native_.DiscordNative;

/**
 * High-level Java client for the Discord Social SDK.
 * <p>
 * For Rich Presence without authentication, usage is simple:
 * <pre>{@code
 * try (DiscordClient client = new DiscordClient(YOUR_APP_ID)) {
 *     try (Activity activity = new Activity()) {
 *         activity.setType(ActivityType.PLAYING)
 *                 .setDetails("Hacking the planet")
 *                 .setState("Bug Bounty Hunting");
 *         client.updateRichPresence(activity);
 *     }
 *
 *     // Poll for callbacks
 *     while (running) {
 *         client.runCallbacks();
 *         Thread.sleep(1000);
 *     }
 * }
 * }</pre>
 * <p>
 * This class implements {@link AutoCloseable} for use in try-with-resources.
 *
 * @see Activity
 * @see <a href="https://discord.com/developers/docs/discord-social-sdk/development-guides/setting-rich-presence">Discord Rich Presence Guide</a>
 */
public class DiscordClient implements AutoCloseable {

    // All Discord SDK types are opaque handles containing a single pointer (IntPtr in C#).
    // Size = Pointer.SIZE (8 bytes on 64-bit, 4 bytes on 32-bit).
    private static final int HANDLE_SIZE = com.sun.jna.Native.POINTER_SIZE;

    private final Pointer handle;
    private volatile boolean closed = false;

    /**
     * Creates a new Discord client and sets the application ID.
     * <p>
     * For Rich Presence without authentication, no {@code connect()} call is needed.
     * Just set the app ID and call {@link #updateRichPresence(Activity)}.
     *
     * @param applicationId your Discord application ID from the Developer Portal
     * @throws DiscordException if the native library cannot be loaded
     */
    public DiscordClient(long applicationId) {
        try {
            this.handle = new Memory(HANDLE_SIZE);
            DiscordNative.INSTANCE.Discord_Client_Init(handle);
            DiscordNative.INSTANCE.Discord_Client_SetApplicationId(handle, applicationId);
        } catch (UnsatisfiedLinkError e) {
            throw new DiscordException(
                    "Failed to load discord_partner_sdk native library. "
                    + "Ensure the Discord Social SDK DLL/SO/DYLIB is on the library path. "
                    + "Set -Djna.library.path=<path-to-libs> or place it in the system PATH.",
                    e
            );
        }
    }

    /**
     * Creates a new Discord client without setting an application ID.
     * You must call {@link #setApplicationId(long)} before updating presence.
     *
     * @throws DiscordException if the native library cannot be loaded
     */
    public DiscordClient() {
        try {
            this.handle = new Memory(HANDLE_SIZE);
            DiscordNative.INSTANCE.Discord_Client_Init(handle);
        } catch (UnsatisfiedLinkError e) {
            throw new DiscordException(
                    "Failed to load discord_partner_sdk native library. "
                    + "Ensure the Discord Social SDK DLL/SO/DYLIB is on the library path.",
                    e
            );
        }
    }

    /**
     * Sets the Discord application ID.
     *
     * @param applicationId the app ID from the Discord Developer Portal
     */
    public void setApplicationId(long applicationId) {
        ensureOpen();
        DiscordNative.INSTANCE.Discord_Client_SetApplicationId(handle, applicationId);
    }

    /**
     * Gets the currently configured application ID.
     *
     * @return the application ID
     */
    public long getApplicationId() {
        ensureOpen();
        return DiscordNative.INSTANCE.Discord_Client_GetApplicationId(handle);
    }

    /**
     * Updates the user's Rich Presence on Discord.
     * <p>
     * The activity should be configured with at least a type and details/state.
     * The activity can be closed after this call returns.
     *
     * @param activity the configured Activity to display
     */
    public void updateRichPresence(Activity activity) {
        ensureOpen();
        DiscordNative.INSTANCE.Discord_Client_UpdateRichPresence(
                handle, activity.handle, null, null, null
        );
    }

    /**
     * Processes pending SDK callbacks. Must be called periodically
     * to receive async results from the SDK.
     * <p>
     * Typical usage: call this on a timer or in a loop every ~1 second.
     */
    public void runCallbacks() {
        ensureOpen();
        DiscordNative.INSTANCE.Discord_RunCallbacks();
    }

    /**
     * Clears the user's Rich Presence on Discord.
     */
    public void clearRichPresence() {
        ensureOpen();
        DiscordNative.INSTANCE.Discord_Client_ClearRichPresence(handle);
    }

    /**
     * Returns the raw native pointer to the Client struct.
     * For advanced usage only.
     *
     * @return the native pointer
     */
    public Pointer getNativeHandle() {
        ensureOpen();
        return handle;
    }

    private void ensureOpen() {
        if (closed) {
            throw new DiscordException("DiscordClient has been closed");
        }
    }

    @Override
    public void close() {
        if (!closed) {
            closed = true;
            try {
                DiscordNative.INSTANCE.Discord_Client_Drop(handle);
            } catch (Exception e) {
                // Best-effort cleanup
            }
        }
    }
}
