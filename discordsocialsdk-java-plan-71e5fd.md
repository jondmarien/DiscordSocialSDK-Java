# DiscordSocialSDK-Java — Project Plan

Comprehensive development plan for a JNA-based Java wrapper around the Discord Social SDK's C ABI (`cdiscord.h`), targeting idiomatic Rich Presence support first, then expanding to auth, friends, lobbies, and voice.

---

## Current State (as of Feb 2025)

### What's Done
- **Gradle 9.2.1 project** scaffolded and compiling (`tech.chron0.discordsdk`)
- **JNA interface** (`DiscordNative.java`) mapping ~40 core `Discord_*` C functions for Rich Presence
- **Public API** — `DiscordClient` (lifecycle + presence) and `Activity` (fluent builder)
- **Enums** — `ActivityType`, `StatusDisplayType`, `ActivityGamePlatform`
- **Struct mapping** — `DiscordString` for `Discord_String { uint8_t* ptr; size_t size; }`
- **DLL exports verified** via `dumpbin /exports` against all 500+ `Discord_*` C functions
- **`cdiscord.h` available** in `discord_social_sdk/include/` — the authoritative C ABI header
- **Native SDK downloaded** — Windows x64/arm64 (debug+release), Linux .so, macOS .dylib, Android .aar, iOS .xcframework

### What Needs Fixing (discovered from `cdiscord.h`)
The actual C header reveals several calling convention mismatches in our current JNA interface:

| Issue | Current (wrong) | Correct (from `cdiscord.h`) |
|-------|-----------------|----------------------------|
| `SetState`, `SetDetails`, `SetDetailsUrl`, `SetStateUrl` | `DiscordString` (by-ref) | `Discord_String*` (pointer) ✅ already correct |
| `SetName`, `SetJoin`, `SetLabel`, `SetUrl` (Button) | `DiscordString` (by-ref) | `Discord_String` (by-value!) — passed as struct on stack |
| `Activity_Assets` return | Returns `Pointer` | Returns `bool`, takes `Discord_ActivityAssets*` out-param |
| `Activity_Timestamps` return | Returns `Pointer` | Returns `bool`, takes `Discord_ActivityTimestamps*` out-param |
| `Activity_Party` return | Returns `Pointer` | Returns `bool`, takes `Discord_ActivityParty*` out-param |
| `Activity_Secrets` return | Returns `Pointer` | Returns `bool`, takes `Discord_ActivitySecrets*` out-param |
| `SetStatusDisplayType` | Takes `int` | Takes `Discord_StatusDisplayTypes*` (pointer to enum) |
| `Discord_Client` struct | `{ void* opaque; }` (1 ptr) | Correct — all structs are `{ void* opaque; }` |
| `Discord_Call` struct | Same as above | **Exception**: `{ void* opaque[3]; }` — 3 pointers! |
| `UpdateRichPresence` callback | `void invoke(Pointer)` | `void invoke(Discord_ClientResult*, void*)` |

**Key insight from `cdiscord.h`**: Sub-object getters (`Assets`, `Timestamps`, `Party`, `Secrets`) are NOT simple pointer-returning getters. They follow the pattern:
```c
bool Discord_Activity_Assets(Discord_Activity* self, Discord_ActivityAssets* returnValue);
```
You must Init the sub-object, pass it as an out-param, and the function writes into it. Returns `false` if the field is unset.

For **setters**, the pattern is:
```c
void Discord_Activity_SetAssets(Discord_Activity* self, Discord_ActivityAssets* value);
```
So we should use `SetAssets` (whole sub-object) rather than getting a pointer and mutating in-place.

---

## Development Phases

### Phase 1: Rich Presence (No Auth) — 🔨 In Progress
**Goal:** Set Discord Rich Presence from Java without any OAuth flow.

#### 1a. Fix JNA Interface to Match `cdiscord.h` Exactly
- [ ] Fix `Discord_Activity_SetState/SetDetails/SetDetailsUrl/SetStateUrl` — these take `Discord_String*` (pointer, current impl is correct)
- [ ] Fix `Discord_Activity_SetName` — takes `Discord_String` by value (16 bytes on stack), needs `DiscordString.ByValue`
- [ ] Fix `Discord_ActivitySecrets_SetJoin` — takes `Discord_String` by value
- [ ] Fix `Discord_ActivityButton_SetLabel/SetUrl` — take `Discord_String` by value
- [ ] Fix `Discord_ActivityParty_SetId` — takes `Discord_String` by value
- [ ] Change sub-object access pattern: instead of `Assets()` returning a pointer, use `SetAssets()` which takes a fully-built sub-object
- [ ] Fix `UpdateRichPresenceCallback` signature: `void invoke(Discord_ClientResult* result, void* userData)`
- [ ] Add `Discord_Client_GetApplicationId` — returns `uint64_t` (currently declared, verify signature)
- [ ] Verify `Discord_Client_Init` vs `Discord_Client_InitWithOptions` — the header shows `Discord_Client { void* opaque; }` but Init may need `Discord_ClientCreateOptions`

#### 1b. Implement Correct Sub-Object Pattern
The correct pattern for setting assets (from `cdiscord.h`):
```java
// Init a standalone ActivityAssets
Pointer assets = new Memory(Native.POINTER_SIZE);
Discord_ActivityAssets_Init(assets);
Discord_ActivityAssets_SetLargeImage(assets, largeImageStr);
Discord_ActivityAssets_SetLargeText(assets, largeTextStr);
// Set the whole sub-object on the activity
Discord_Activity_SetAssets(activity, assets);
// Drop the local copy
Discord_ActivityAssets_Drop(assets);
```

#### 1c. Add Missing `DiscordString.ByValue` Support
Some functions take `Discord_String` by value (16 bytes: ptr + size on stack). Others take `Discord_String*` (8-byte pointer). We need both:
- `DiscordString` (default, passed by pointer) — for `SetState`, `SetDetails`, etc.
- `DiscordString.ByValue` — for `SetName`, `SetJoin`, `SetLabel`, `SetUrl`, `SetId` (Party)

#### 1d. Integration Test
- [ ] Write a standalone test that loads the DLL and sets Rich Presence
- [ ] Verify with Discord desktop client running
- [ ] Test on Windows x64 (primary target)
- [ ] Document any struct size issues discovered at runtime

#### 1e. Unit Tests
- [ ] Enum value tests (already done)
- [ ] `DiscordString.from()` / `toJavaString()` round-trip tests
- [ ] `Activity` builder API tests (mock or with real DLL)

---

### Phase 2: Harden & Polish
- [ ] Error handling: parse `Discord_ClientResult` (type, error, errorCode, status, successful, retryable)
- [ ] Add `ErrorType` and `HttpStatusCode` enums (all values in `cdiscord.h`)
- [ ] Add `ClientStatus` enum (`Disconnected`, `Connecting`, `Connected`, `Ready`, etc.)
- [ ] Proper callback support with `Discord_FreeFn` user data lifecycle
- [ ] Thread safety: call `Discord_SetFreeThreaded()` option
- [ ] Logging: wrap `Discord_Client_AddLogCallback` for SDK debug output
- [ ] Javadoc for all public API

---

### Phase 3: Multi-Platform Native Loading
- [ ] Bundle platform-specific DLLs in JAR resources (`natives/win-x86-64/`, `natives/linux-x86-64/`, etc.)
- [ ] Auto-extract to temp dir and set `jna.library.path` at runtime
- [ ] Support: Windows x64, Windows arm64, Linux x64, macOS (universal dylib)
- [ ] Android .aar integration path (document only — different classloader)

Available binaries in `discord_social_sdk/`:
```
bin/debug/discord_partner_sdk.dll          (Win x64 debug)
bin/debug/arm64/discord_partner_sdk.dll    (Win arm64 debug)
bin/release/discord_partner_sdk.dll        (Win x64 release)
bin/release/arm64/discord_partner_sdk.dll  (Win arm64 release)
lib/debug/libdiscord_partner_sdk.so        (Linux x64 debug)
lib/debug/libdiscord_partner_sdk.dylib     (macOS debug)
lib/release/libdiscord_partner_sdk.dylib   (macOS release)
```

---

### Phase 4: Authentication & OAuth
- [ ] Map `Discord_AuthorizationArgs`, `Discord_AuthorizationCodeVerifier`, `Discord_AuthorizationCodeChallenge`
- [ ] Implement `Client.Authorize()` flow with PKCE
- [ ] Token exchange: `GetToken`, `RefreshToken`, `RevokeToken`
- [ ] Device auth flow: `GetTokenFromDevice`
- [ ] Provisional accounts: `GetProvisionalToken`, `UnmergeIntoProvisionalAccount`
- [ ] `IsAuthenticated`, `UpdateToken`

---

### Phase 5: Friends & Relationships
- [ ] Map `Discord_RelationshipHandle`, `Discord_UserHandle`
- [ ] Friend requests: send, accept, reject, cancel (Discord + Game friends)
- [ ] Block/unblock users
- [ ] Get relationships list, search by username
- [ ] Relationship callbacks (created, deleted, groups updated)
- [ ] User info: avatar, display name, status, game activity

---

### Phase 6: Lobbies & Messaging
- [ ] Map `Discord_LobbyHandle`, `Discord_LobbyMemberHandle`
- [ ] Create/join/leave lobbies with metadata
- [ ] Link channels to lobbies
- [ ] Send/edit/delete messages (user + lobby)
- [ ] Message callbacks (created, updated, deleted)
- [ ] Guild channels integration

---

### Phase 7: Voice & Calls
- [ ] Map `Discord_Call` (note: `{ void* opaque[3]; }` — 3 pointers, 24 bytes!)
- [ ] Start/end calls, audio mode, PTT, VAD
- [ ] Participant management, volume control, mute/deaf
- [ ] Voice state callbacks
- [ ] Audio device enumeration and selection
- [ ] Custom audio callbacks (captured/received)

---

### Phase 8: Publish
- [ ] Maven Central publication via Sonatype
- [ ] GitHub Packages as alternative
- [ ] GitHub Actions CI (build + test on Windows/Linux/macOS)
- [ ] Semantic versioning: `1.0.0` for Phase 1 stable
- [ ] Example projects: standalone, Burp Suite extension integration

---

## Architecture

```
┌─────────────────────────────────────────────────┐
│  Layer 3: Public API (idiomatic Java)           │
│  DiscordClient, Activity, enums, exceptions     │
│  Fluent builders, AutoCloseable, thread-safe    │
├─────────────────────────────────────────────────┤
│  Layer 2: JNA Interface (C ABI mapping)         │
│  DiscordNative.java — 1:1 map of cdiscord.h    │
│  DiscordString, callback typedefs               │
├─────────────────────────────────────────────────┤
│  Layer 1: Native Library (Discord SDK)          │
│  discord_partner_sdk.dll / .so / .dylib         │
│  All structs are opaque: { void* opaque; }      │
└─────────────────────────────────────────────────┘
```

## Key Technical Details

### Struct Layout
Every SDK struct is opaque with a single pointer (except `Discord_Call` which has 3):
```c
struct Discord_Activity { void* opaque; };      // 8 bytes (1 pointer)
struct Discord_Client { void* opaque; };        // 8 bytes (1 pointer)
struct Discord_Call { void* opaque[3]; };        // 24 bytes (3 pointers)
```
In JNA: `new Memory(Native.POINTER_SIZE)` for most, `new Memory(Native.POINTER_SIZE * 3)` for Call.

### String Passing Convention (Mixed!)
`cdiscord.h` uses **two different conventions** for strings:
- **By pointer** (`Discord_String*`): `SetState`, `SetDetails`, `SetDetailsUrl`, `SetStateUrl`, `SetLargeImage`, `SetSmallImage`, etc.
- **By value** (`Discord_String`): `SetName`, `SetJoin`, `SetLabel`, `SetUrl` (Button), `SetId` (Party)

In JNA:
- By pointer → `DiscordString` (default Structure passing = pointer)
- By value → `DiscordString.ByValue` (inline 16 bytes on stack)

### Callback Pattern
All async callbacks follow: `callback(result, ..., userData)` with a paired `FreeFn` for cleanup:
```c
void Discord_Client_UpdateRichPresence(
    Discord_Client* self,
    Discord_Activity* activity,
    Discord_Client_UpdateRichPresenceCallback cb,  // void(*)(ClientResult*, void*)
    Discord_FreeFn cb__userDataFree,               // void(*)(void*)
    void* cb__userData
);
```

## Build & Run

```bash
# Build
.\gradlew.bat build

# Run tests
.\gradlew.bat test

# Run with native library
java -Djna.library.path=discord_social_sdk/bin/release -cp build/libs/discord-social-sdk-0.1.0-SNAPSHOT.jar ...
```

## References
- **`cdiscord.h`** — `discord_social_sdk/include/cdiscord.h` (1906 lines, the authoritative source)
- **`discordpp.h`** — `discord_social_sdk/include/discordpp.h` (C++ wrapper, useful for understanding intent)
- [Discord Social SDK Docs](https://discord.com/developers/docs/social-sdk/index.html)
- [C# Bindings](https://github.com/dartasen/Discord.SocialSdk-CSharp) — reference for calling conventions
- [JNA Documentation](https://github.com/java-native-access/jna)
