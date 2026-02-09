package tech.chron0.discordsdk;

import com.sun.jna.Memory;
import com.sun.jna.Pointer;
import tech.chron0.discordsdk.enums.ActivityGamePlatform;
import tech.chron0.discordsdk.enums.ActivityType;
import tech.chron0.discordsdk.enums.StatusDisplayType;
import tech.chron0.discordsdk.native_.DiscordNative;
import tech.chron0.discordsdk.native_.structs.DiscordString;

import com.sun.jna.Pointer;

/**
 * Represents a Discord Rich Presence activity.
 * <p>
 * Use the fluent builder API to configure the activity, then pass it to
 * {@link DiscordClient#updateRichPresence(Activity)}.
 * <p>
 * This class implements {@link AutoCloseable} and should be used in a
 * try-with-resources block to ensure native memory is freed.
 *
 * <pre>{@code
 * try (Activity activity = new Activity()) {
 *     activity.setType(ActivityType.PLAYING)
 *             .setDetails("Security Testing")
 *             .setState("Bug Bounty Hunting")
 *             .setLargeImage("burp", "Burp Suite");
 *     client.updateRichPresence(activity);
 * }
 * }</pre>
 */
public class Activity implements AutoCloseable {

    // All Discord SDK types are opaque handles containing a single pointer (IntPtr in C#).
    // Size = Native.POINTER_SIZE (8 bytes on 64-bit, 4 bytes on 32-bit).
    private static final int HANDLE_SIZE = com.sun.jna.Native.POINTER_SIZE;

    final Pointer handle;
    private boolean closed = false;

    /**
     * Creates a new Activity and initializes it via the native SDK.
     */
    public Activity() {
        this.handle = new Memory(HANDLE_SIZE);
        DiscordNative.INSTANCE.Discord_Activity_Init(handle);
    }

    /**
     * Sets the activity type (Playing, Streaming, Listening, etc.).
     *
     * @param type the activity type
     * @return this Activity for chaining
     */
    public Activity setType(ActivityType type) {
        DiscordNative.INSTANCE.Discord_Activity_SetType(handle, type.getValue());
        return this;
    }

    /**
     * Sets the "details" line — describes what the player is currently doing.
     * Appears as line 2 in the Discord presence display.
     *
     * @param details the details text
     * @return this Activity for chaining
     */
    public Activity setDetails(String details) {
        DiscordNative.INSTANCE.Discord_Activity_SetDetails(handle, DiscordString.from(details));
        return this;
    }

    /**
     * Sets the "state" line — describes the player's current party status.
     * Appears as line 3 in the Discord presence display.
     *
     * @param state the state text
     * @return this Activity for chaining
     */
    public Activity setState(String state) {
        DiscordNative.INSTANCE.Discord_Activity_SetState(handle, DiscordString.from(state));
        return this;
    }

    /**
     * Sets a clickable URL for the details line.
     *
     * @param url the URL
     * @return this Activity for chaining
     */
    public Activity setDetailsUrl(String url) {
        DiscordNative.INSTANCE.Discord_Activity_SetDetailsUrl(handle, DiscordString.from(url));
        return this;
    }

    /**
     * Sets a clickable URL for the state line.
     *
     * @param url the URL
     * @return this Activity for chaining
     */
    public Activity setStateUrl(String url) {
        DiscordNative.INSTANCE.Discord_Activity_SetStateUrl(handle, DiscordString.from(url));
        return this;
    }

    /**
     * Controls which field is displayed as the primary status text.
     *
     * @param type the display type
     * @return this Activity for chaining
     */
    public Activity setStatusDisplayType(StatusDisplayType type) {
        DiscordNative.INSTANCE.Discord_Activity_SetStatusDisplayType(handle, type.getValue());
        return this;
    }

    /**
     * Sets the supported platforms bitmask.
     * Use {@link ActivityGamePlatform#combine(ActivityGamePlatform...)} to build the bitmask.
     *
     * @param platformsBitmask combined platform flags
     * @return this Activity for chaining
     */
    public Activity setSupportedPlatforms(int platformsBitmask) {
        DiscordNative.INSTANCE.Discord_Activity_SetSupportedPlatforms(handle, platformsBitmask);
        return this;
    }

    // ========================================================================
    // Assets
    // ========================================================================

    /**
     * Sets the large image key and tooltip text.
     *
     * @param key     the asset key (configured in Discord Developer Portal)
     * @param tooltip text shown on hover
     * @return this Activity for chaining
     */
    public Activity setLargeImage(String key, String tooltip) {
        Pointer assets = DiscordNative.INSTANCE.Discord_Activity_Assets(handle);
        DiscordNative.INSTANCE.Discord_ActivityAssets_SetLargeImage(assets, DiscordString.from(key));
        if (tooltip != null) {
            DiscordNative.INSTANCE.Discord_ActivityAssets_SetLargeText(assets, DiscordString.from(tooltip));
        }
        return this;
    }

    /**
     * Sets the small image key and tooltip text.
     *
     * @param key     the asset key
     * @param tooltip text shown on hover
     * @return this Activity for chaining
     */
    public Activity setSmallImage(String key, String tooltip) {
        Pointer assets = DiscordNative.INSTANCE.Discord_Activity_Assets(handle);
        DiscordNative.INSTANCE.Discord_ActivityAssets_SetSmallImage(assets, DiscordString.from(key));
        if (tooltip != null) {
            DiscordNative.INSTANCE.Discord_ActivityAssets_SetSmallText(assets, DiscordString.from(tooltip));
        }
        return this;
    }

    // ========================================================================
    // Timestamps
    // ========================================================================

    /**
     * Sets the start timestamp (epoch seconds). Discord displays this as "elapsed time".
     *
     * @param epochSeconds the start time in epoch seconds
     * @return this Activity for chaining
     */
    public Activity setStartTimestamp(long epochSeconds) {
        Pointer ts = DiscordNative.INSTANCE.Discord_Activity_Timestamps(handle);
        DiscordNative.INSTANCE.Discord_ActivityTimestamps_SetStart(ts, epochSeconds);
        return this;
    }

    /**
     * Sets the end timestamp (epoch seconds). Discord displays this as "remaining time".
     *
     * @param epochSeconds the end time in epoch seconds
     * @return this Activity for chaining
     */
    public Activity setEndTimestamp(long epochSeconds) {
        Pointer ts = DiscordNative.INSTANCE.Discord_Activity_Timestamps(handle);
        DiscordNative.INSTANCE.Discord_ActivityTimestamps_SetEnd(ts, epochSeconds);
        return this;
    }

    // ========================================================================
    // Party
    // ========================================================================

    /**
     * Sets the party information for group/lobby display.
     *
     * @param partyId     unique party identifier
     * @param currentSize current number of players
     * @param maxSize     maximum number of players
     * @return this Activity for chaining
     */
    public Activity setParty(String partyId, int currentSize, int maxSize) {
        Pointer party = DiscordNative.INSTANCE.Discord_Activity_Party(handle);
        DiscordNative.INSTANCE.Discord_ActivityParty_SetId(party, DiscordString.from(partyId));
        DiscordNative.INSTANCE.Discord_ActivityParty_SetCurrentSize(party, currentSize);
        DiscordNative.INSTANCE.Discord_ActivityParty_SetMaxSize(party, maxSize);
        return this;
    }

    // ========================================================================
    // Secrets
    // ========================================================================

    /**
     * Sets the join secret for game invites.
     *
     * @param joinSecret the join secret string
     * @return this Activity for chaining
     */
    public Activity setJoinSecret(String joinSecret) {
        Pointer secrets = DiscordNative.INSTANCE.Discord_Activity_Secrets(handle);
        DiscordNative.INSTANCE.Discord_ActivitySecrets_SetJoin(secrets, DiscordString.from(joinSecret));
        return this;
    }

    @Override
    public void close() {
        if (!closed) {
            closed = true;
            DiscordNative.INSTANCE.Discord_Activity_Drop(handle);
        }
    }
}
