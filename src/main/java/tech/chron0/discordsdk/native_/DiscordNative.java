package tech.chron0.discordsdk.native_;

import com.sun.jna.Callback;
import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import tech.chron0.discordsdk.native_.structs.DiscordString;

/**
 * JNA interface mapping the Discord Social SDK's C ABI ({@code cdiscord.h}).
 * <p>
 * The native library is {@code discord_partner_sdk} (distributed by Discord).
 * Function names are derived from the C# P/Invoke signatures in
 * <a href="https://github.com/dartasen/Discord.SocialSdk-CSharp">Discord.SocialSdk-CSharp</a>
 * and the C++ header {@code discordpp.h} which wraps {@code cdiscord.h}.
 * <p>
 * <b>Phase 1 scope:</b> Rich Presence only (no auth, no friends, no lobbies).
 *
 * @see <a href="https://discord.com/developers/docs/social-sdk/index.html">Discord Social SDK Docs</a>
 */
public interface DiscordNative extends Library {

    /**
     * Singleton instance. Loads {@code discord_partner_sdk.dll} / {@code .so} / {@code .dylib}
     * from the system library path or {@code jna.library.path}.
     */
    DiscordNative INSTANCE = Native.load("discord_partner_sdk", DiscordNative.class);

    // ========================================================================
    // Global functions
    // ========================================================================

    /**
     * Processes pending callbacks from the SDK. Must be called periodically
     * (e.g., once per frame or on a timer) to receive async results.
     */
    void Discord_RunCallbacks();

    /**
     * Resets all pending callbacks. Useful during cleanup.
     */
    void Discord_ResetCallbacks();

    /**
     * Allocates memory through the SDK's allocator.
     *
     * @param size number of bytes to allocate
     * @return pointer to allocated memory
     */
    Pointer Discord_Alloc(long size);

    /**
     * Frees memory allocated by {@link #Discord_Alloc(long)}.
     *
     * @param ptr pointer to free
     */
    void Discord_Free(Pointer ptr);

    /**
     * Marks the SDK as free-threaded, allowing calls from any thread.
     */
    void Discord_SetFreeThreaded();

    // ========================================================================
    // Client lifecycle
    // ========================================================================

    /**
     * Initializes a Client struct at the given pointer.
     *
     * @param client pointer to a Client-sized memory block
     */
    void Discord_Client_Init(Pointer client);

    /**
     * Destroys a Client, releasing all internal resources.
     *
     * @param client pointer to the Client struct
     */
    void Discord_Client_Drop(Pointer client);

    /**
     * Connects the client to Discord. Required for authenticated features,
     * but NOT required for Rich Presence without auth.
     *
     * @param client pointer to the Client struct
     */
    void Discord_Client_Connect(Pointer client);

    /**
     * Disconnects the client from Discord.
     *
     * @param client pointer to the Client struct
     */
    void Discord_Client_Disconnect(Pointer client);

    /**
     * Gets the client's current connection status.
     *
     * @param client pointer to the Client struct
     * @return status code
     */
    int Discord_Client_GetStatus(Pointer client);

    // ========================================================================
    // Application ID (no auth needed for Rich Presence)
    // ========================================================================

    /**
     * Gets the application ID currently set on the client.
     *
     * @param client pointer to the Client struct
     * @return the Discord application ID
     */
    long Discord_Client_GetApplicationId(Pointer client);

    /**
     * Sets the Discord application ID. Required before updating Rich Presence.
     * <p>
     * For Rich Presence without authentication, this is the only setup needed —
     * no {@code Connect()} call is required.
     *
     * @param client pointer to the Client struct
     * @param appId  the Discord application ID from the Developer Portal
     */
    void Discord_Client_SetApplicationId(Pointer client, long appId);

    // ========================================================================
    // Rich Presence
    // ========================================================================

    /**
     * Callback type for {@link #Discord_Client_UpdateRichPresence}.
     */
    interface UpdateRichPresenceCallback extends Callback {
        void invoke(Pointer userData);
    }

    /**
     * Updates the user's Rich Presence on Discord.
     *
     * @param client           pointer to the Client struct
     * @param activity         pointer to an Activity struct
     * @param callback         completion callback (may be null)
     * @param callbackFree     free function for userData (may be null)
     * @param callbackUserData opaque user data for callback (may be null)
     */
    void Discord_Client_UpdateRichPresence(
            Pointer client,
            Pointer activity,
            UpdateRichPresenceCallback callback,
            Pointer callbackFree,
            Pointer callbackUserData
    );

    /**
     * Clears the user's Rich Presence on Discord.
     *
     * @param client pointer to the Client struct
     */
    void Discord_Client_ClearRichPresence(Pointer client);

    // ========================================================================
    // Activity lifecycle
    // ========================================================================

    void Discord_Activity_Init(Pointer activity);

    void Discord_Activity_Drop(Pointer activity);

    void Discord_Activity_Clone(Pointer dest, Pointer src);

    // ========================================================================
    // Activity setters
    // ========================================================================

    void Discord_Activity_SetType(Pointer activity, int type);

    void Discord_Activity_SetDetails(Pointer activity, DiscordString details);

    void Discord_Activity_SetState(Pointer activity, DiscordString state);

    void Discord_Activity_SetDetailsUrl(Pointer activity, DiscordString detailsUrl);

    void Discord_Activity_SetStateUrl(Pointer activity, DiscordString stateUrl);

    void Discord_Activity_SetStatusDisplayType(Pointer activity, int type);

    void Discord_Activity_SetName(Pointer activity, DiscordString name);

    void Discord_Activity_SetSupportedPlatforms(Pointer activity, int platformsBitmask);

    /**
     * Adds a button to the activity. Up to 2 buttons are supported.
     *
     * @param activity pointer to the Activity struct
     * @param button   pointer to an ActivityButton struct
     */
    void Discord_Activity_AddButton(Pointer activity, Pointer button);

    // ========================================================================
    // Activity > Assets (sub-object, accessed via getter — NO "Get" prefix)
    // ========================================================================

    /**
     * Returns a pointer to the Activity's embedded Assets sub-object.
     *
     * @param activity pointer to the Activity struct
     * @return pointer to the ActivityAssets sub-struct
     */
    Pointer Discord_Activity_Assets(Pointer activity);

    void Discord_ActivityAssets_SetLargeImage(Pointer assets, DiscordString key);

    void Discord_ActivityAssets_SetLargeText(Pointer assets, DiscordString text);

    void Discord_ActivityAssets_SetLargeUrl(Pointer assets, DiscordString url);

    void Discord_ActivityAssets_SetSmallImage(Pointer assets, DiscordString key);

    void Discord_ActivityAssets_SetSmallText(Pointer assets, DiscordString text);

    void Discord_ActivityAssets_SetSmallUrl(Pointer assets, DiscordString url);

    // ========================================================================
    // Activity > Timestamps (sub-object accessed via getter)
    // ========================================================================

    Pointer Discord_Activity_Timestamps(Pointer activity);

    void Discord_ActivityTimestamps_SetStart(Pointer timestamps, long start);

    void Discord_ActivityTimestamps_SetEnd(Pointer timestamps, long end);

    // ========================================================================
    // Activity > Party (sub-object accessed via getter)
    // ========================================================================

    Pointer Discord_Activity_Party(Pointer activity);

    void Discord_ActivityParty_SetId(Pointer party, DiscordString id);

    void Discord_ActivityParty_SetCurrentSize(Pointer party, int size);

    void Discord_ActivityParty_SetMaxSize(Pointer party, int max);

    // ========================================================================
    // Activity > Secrets (sub-object accessed via getter)
    // ========================================================================

    Pointer Discord_Activity_Secrets(Pointer activity);

    void Discord_ActivitySecrets_SetJoin(Pointer secrets, DiscordString joinSecret);

    // ========================================================================
    // ActivityButton lifecycle (for Activity_AddButton)
    // ========================================================================

    void Discord_ActivityButton_Init(Pointer button);

    void Discord_ActivityButton_Drop(Pointer button);

    void Discord_ActivityButton_SetLabel(Pointer button, DiscordString label);

    void Discord_ActivityButton_SetUrl(Pointer button, DiscordString url);
}
