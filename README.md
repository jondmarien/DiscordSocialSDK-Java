# Discord Social SDK for Java

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java 21+](https://img.shields.io/badge/Java-21%2B-blue.svg)](https://openjdk.org/)

JNA-based Java bindings for the [Discord Social SDK](https://discord.com/developers/docs/social-sdk/index.html), providing idiomatic Java access to Discord's native C library.

> **Status:** Phase 1 — Rich Presence support only. Authentication, friends, lobbies, and voice are planned for future phases.

## Architecture

```
┌─────────────────────────────────────────────┐
│  Layer 3: Public API (idiomatic Java)       │
│  DiscordClient, Activity, enums             │
├─────────────────────────────────────────────┤
│  Layer 2: JNA Interface (C ABI mapping)     │
│  DiscordNative.java — maps Discord_* funcs  │
│  DiscordString struct mapping               │
├─────────────────────────────────────────────┤
│  Layer 1: Native Library (Discord SDK)      │
│  discord_partner_sdk.dll / .so / .dylib     │
│  Downloaded from Discord Developer Portal   │
└─────────────────────────────────────────────┘
```

## Quick Start

### Prerequisites

- Java 21+
- Discord desktop client running
- Discord Social SDK native library ([download from Developer Portal](https://discord.com/developers/docs/discord-social-sdk/getting-started))

### 1. Download the SDK

Download the Discord Social SDK from the Developer Portal and place the native library in the `libs/` folder:

- **Windows:** `libs/discord_partner_sdk.dll`
- **Linux:** `libs/libdiscord_partner_sdk.so`
- **macOS:** `libs/libdiscord_partner_sdk.dylib`

### 2. Usage

```java
import tech.chron0.discordsdk.*;
import tech.chron0.discordsdk.enums.*;

public class MyApp {
    public static void main(String[] args) throws Exception {
        try (DiscordClient client = new DiscordClient(YOUR_APP_ID)) {
            try (Activity activity = new Activity()) {
                activity.setType(ActivityType.PLAYING)
                        .setDetails("Security Testing")
                        .setState("Bug Bounty Hunting")
                        .setLargeImage("app-icon", "My App")
                        .setStartTimestamp(System.currentTimeMillis() / 1000);

                client.updateRichPresence(activity);
            }

            // Pump callbacks
            while (true) {
                client.runCallbacks();
                Thread.sleep(1000);
            }
        }
    }
}
```

### 3. Run

```bash
# Build
./gradlew build

# Run with native library path
java -Djna.library.path=libs -cp build/libs/discord-social-sdk-0.1.0-SNAPSHOT.jar:... MyApp
```

## Project Structure

```
src/main/java/tech/chron0/discordsdk/
├── DiscordClient.java          # Public API — client lifecycle & presence
├── Activity.java               # Public API — fluent activity builder
├── enums/
│   ├── ActivityType.java       # Playing, Streaming, Listening, etc.
│   ├── StatusDisplayType.java  # Name, State, Details
│   └── ActivityGamePlatform.java  # Desktop, Xbox, PS5, etc. (bitmask)
├── native_/
│   ├── DiscordNative.java      # JNA interface mapping Discord_* C functions
│   └── structs/
│       └── DiscordString.java  # JNA struct for Discord_String
└── exception/
    └── DiscordException.java   # Runtime exception for SDK errors
```

## Development Phases

| Phase | Scope | Status |
|-------|-------|--------|
| **1** | Rich Presence (no auth) | 🔨 In Progress |
| **2** | Validate struct sizes with real DLL exports | ⏳ Pending |
| **3** | Integration test with Discord client | ⏳ Pending |
| **4** | Multi-platform native lib loading (extract from JAR) | ⏳ Pending |
| **5** | Publish to Maven Central / GitHub Packages | ⏳ Pending |
| **6** | Auth, friends, lobbies, voice | 📋 Future |

## How It Works

The Discord Social SDK is a **native C++ library** with a **C ABI** (`cdiscord.h`). The C++ header `discordpp.h` is a header-only wrapper over this C ABI.

This project uses [JNA (Java Native Access)](https://github.com/java-native-access/jna) to call the C functions directly from Java — no JNI or C code needed. The JNA interface was derived from:

- The [C# P/Invoke bindings](https://github.com/dartasen/Discord.SocialSdk-CSharp) (`NativeMethods.cs`)
- The official `discordpp.h` [source](https://discord.com/developers/docs/social-sdk/discordpp_8h_source.html)
- The Discord Social SDK [API reference](https://discord.com/developers/docs/social-sdk/classdiscordpp_1_1Client.html)

### Key Insight: Rich Presence Without Auth

The Social SDK supports Rich Presence **without authentication**. You only need to:
1. Set the application ID via `Client::SetApplicationId`
2. Build an `Activity`
3. Call `Client::UpdateRichPresence`

No `Connect()` or OAuth flow required. This makes it ideal for tools like [Burpcord](https://github.com/jondmarien/Burpcord).

## Next Steps

Before this library is fully functional, we need to:

1. **Download the SDK DLL** from Discord Developer Portal
2. **Inspect exports** with `dumpbin /exports discord_partner_sdk.dll` to verify C function names
3. **Determine struct sizes** — the `STRUCT_SIZE` constants in `Activity.java` and `DiscordClient.java` are placeholders
4. **Test** with a real Discord client

## References

- [Discord Social SDK Documentation](https://discord.com/developers/docs/social-sdk/index.html)
- [Setting Rich Presence Guide](https://discord.com/developers/docs/discord-social-sdk/development-guides/setting-rich-presence)
- [discordpp::Client Reference](https://discord.com/developers/docs/social-sdk/classdiscordpp_1_1Client.html)
- [discordpp::Activity Reference](https://discord.com/developers/docs/social-sdk/classdiscordpp_1_1Activity.html)
- [C# Bindings (dartasen)](https://github.com/dartasen/Discord.SocialSdk-CSharp) — used as reference for C ABI mapping
- [JNA Documentation](https://github.com/java-native-access/jna)

## License

MIT
