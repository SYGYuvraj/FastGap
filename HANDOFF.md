# ChadFastGap Standalone — handoff

## Exact request

Decode the uploaded `DomxVexnClient (1).jar`, recover `ChadFastGap`, and port it into a standalone Fabric mod. The active target from the preceding project context is Minecraft 1.21.11, Java 21, Mojang mappings.

## Measured source facts

- Uploaded JAR metadata targets Minecraft `~1.21.1`, Fabric Loader `0.16.9`, Loom `1.6.12`, intermediary namespace.
- Recovered class: `bre2el.fpsreducer.feature.module.modules.combat.ChadFastGap`.
- Class SHA-256: `a26a0b762817f51a1c5fccbbf3d065ef1edf6e300b95da2f6c3e5b48fed36812`.
- Exact bytecode was inspected with `javap -p -c -v`.
- `Delay` is mutable via `NumberSetting.setValue`, initialized to 10 and constrained to 1–32.
- `Hold Gap` releases at 32; it overrides `Delay`.
- `Safe Gap` causes an early return without updating/resetting the eating counter.
- `Auto Enable` and `Only In Combat` are declared settings but are not read by `onTick()`; the standalone port omits them rather than presenting dead controls.
- The original release sequence is use-key false, then interaction-manager release-use call.

## Port facts

- Standalone project root: `ChadFastGap-Standalone/`.
- Target: Minecraft 1.21.11, Java 21, Fabric Loader 0.18.1, Fabric API 0.141.1+1.21.11, Loom 1.14 using the `net.fabricmc.fabric-loom-remap` plugin ID, Gradle 9.2.1, Mojang mappings.
- Entry point: `src/main/java/dev/theguy/chadfastgap/ChadFastGapClient.java`.
- Pure tick behavior: `src/main/java/dev/theguy/chadfastgap/GapTickCounter.java`.
- Settings persistence: `src/main/java/dev/theguy/chadfastgap/ChadFastGapConfig.java`.
- Config file created at runtime: `config/chadfastgap.properties`.
- Keybinds: G toggle, J/K delay decrement/increment, H Hold Gap, N Safe Gap. They are rebindable in Options → Controls.
- The mod contains no code copied into or loaded from the uploaded client JAR.

## Assumptions and limits

- Port target is 1.21.11 because that was the target of the previous GapControl project; the uploaded source JAR itself targets 1.21.1.
- Build API names are checked against 1.21.11 mapping references and Fabric's 1.21.11 key-mapping guide, but no actual Loom compilation was possible in this environment.
- No in-game test was performed.
- Early release before vanilla consumption completes is expected to cancel use; it does not shorten the server's consume timer.

## Checks run

- `javac --release 21` compiled `GapTickCounter.java` and a temporary scratch test harness successfully.
- 51 tick-logic assertions passed: delay edge cases, Delay=10 threshold, Hold Gap threshold, Safe Gap state preservation, reset behavior and clamping.
- Python JSON parsing passed for `fabric.mod.json` and `en_us.json`.
- Build command: `./gradlew build --no-daemon`.
- Build result: exit code 1 before Gradle startup; wrapper could not resolve `services.gradle.org` (`java.net.UnknownHostException`). The environment also cannot resolve `maven.fabricmc.net`.

## Next verifiable step

On a machine with internet access, run `gradlew.bat build` (Windows) or `./gradlew build` (Linux/macOS). Fix compiler errors against the resolved 1.21.11 dependencies, then test in singleplayer: Delay=10 should release on the tenth observed client tick; Hold Gap should release on tick 32; Safe Gap should suspend counter processing. Finally verify cancellation/consumption server-side. Do not claim a built JAR or in-game success until those steps pass.
