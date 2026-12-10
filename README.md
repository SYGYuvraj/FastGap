# ChadFastGap Standalone

A clean standalone Fabric client mod that ports the `ChadFastGap` tick behavior found in the supplied `DomxVexnClient` JAR. It does not load, call, or depend on any classes from that JAR.

## Target

- Minecraft 1.21.11
- Java 21
- Fabric Loader 0.18.1
- Fabric API 0.141.1+1.21.11
- Mojang mappings through Fabric Loom

## Build

Requires internet access on the first build so Gradle, Loom, Minecraft and Fabric dependencies can be resolved.

Linux/macOS:

```bash
./gradlew build
```

Windows:

```bat
gradlew.bat build
```

The mod JAR is written to `build/libs/chadfastgap-standalone-1.0.0.jar`.

Install the JAR in the Minecraft `mods` folder alongside Fabric API for Minecraft 1.21.11.

## Controls

All controls are rebindable in **Options → Controls → Key Binds → ChadFastGap**.

| Key | Action | Default |
|---|---|---:|
| Toggle ChadFastGap | Enable/disable the module | G |
| Decrease Delay | Decrease release threshold by one tick | J |
| Increase Delay | Increase release threshold by one tick | K |
| Toggle Hold Gap | Force release threshold to 32 ticks | H |
| Toggle Safe Gap | Suspend module processing | N |

The current values are saved in `config/chadfastgap.properties`.

## Ported behavior

- Watches for an active golden-apple use when a golden apple is in either hand.
- Confirms that the active item itself is a golden apple.
- Counts client ticks while the module is enabled.
- With **Hold Gap** off, releases use input when `eatingTicks >= Delay` (default 10; range 1–32).
- With **Hold Gap** on, releases at tick 32, regardless of Delay.
- **Safe Gap** returns before updating the counter, matching the source module's early return.
- Release order is `keyUse.setDown(false)` followed by `gameMode.releaseUsingItem(player)`.

The original `Auto Enable` and `Only In Combat` settings are not included: the decompiled `onTick()` never reads either setting. They were dead UI settings in the source module.

## Important behavior note

This is a client-side release controller, not a faster-eating implementation. Releasing before vanilla consumption completes normally cancels the use; it does not make the server consume the apple early. The 32-tick mode releases at the vanilla threshold, as the original module did.

## Scope and verification

The original JAR metadata identifies Minecraft `~1.21.1`. This standalone port targets 1.21.11 as requested in the preceding project context. Minecraft 1.21.11 names for the critical interaction-manager release call and use-key setter were checked against 1.21.11 mappings. The full Gradle build still needs to be run on a machine that can reach the Fabric and Mojang Maven repositories.
