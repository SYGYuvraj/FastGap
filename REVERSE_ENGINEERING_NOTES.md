# ChadFastGap reverse-engineering notes

## Artifact inspected

- Input: `DomxVexnClient (1).jar`
- Manifest: Minecraft 1.21.1, Fabric Loader 0.16.9, Loom 1.6.12, intermediary namespace.
- Class: `bre2el/fpsreducer/feature/module/modules/combat/ChadFastGap.class`
- Class SHA-256: `a26a0b762817f51a1c5fccbbf3d065ef1edf6e300b95da2f6c3e5b48fed36812`
- Inspection command: `javap -p -c -v bre2el.fpsreducer.feature.module.modules.combat.ChadFastGap`

## Recovered state/settings

- `eatingTicks`: integer counter initialized to zero.
- `wasEating`: boolean transition state initialized false.
- `Delay`: NumberSetting default 10, minimum 1, maximum 32, step 1.
- `Hold Gap`: false by default.
- `Safe Gap`: false by default.
- `Auto Enable`: false by default; declared and registered but not read by `onTick()`.
- `Only In Combat`: false by default; declared and registered but not read by `onTick()`.

`NumberSetting.getDefaultValue()` returns its mutable `defaultValue`; `setValue()` updates that same field. Thus the Delay setting read by the tick method is the current slider value, not a fixed compile-time constant.

## Recovered tick behavior

1. Return if player or world is absent.
2. Return immediately if Safe Gap is enabled.
3. Read main-hand and off-hand stacks; a golden apple in either hand is required.
4. Require the player to be using an item and the active item to be a golden apple.
5. On the first observed use tick, zero the counter and set `wasEating`.
6. Increment the counter once per module tick.
7. If Hold Gap is enabled, release when the counter reaches 32.
8. Otherwise release when the counter reaches the current Delay value.
9. Release sequence: set the use key to false, then call the interaction manager's `releaseUsingItem(player)`; reset counter and state.
10. If not eating and `wasEating` was true, reset counter and state.

The implementation intentionally does not reset state while disabled or while Safe Gap causes its early return, because the original module did not do so.

## Porting evidence for Minecraft 1.21.11

- `MultiPlayerGameMode.releaseUsingItem(Player)` maps to intermediary `method_2897(class_1657)`.
- `KeyMapping.setDown(boolean)` maps to intermediary `method_23481(boolean)`.
- `LivingEntity.getActiveItem()` maps to intermediary `method_6030()`.
- `LivingEntity.isUsingItem()` maps to intermediary `method_6115()`.
- `Options.keyUse` remains the use-item key mapping.

The above mappings were checked against 1.21.11 mapping references. The source artifact itself is a 1.21.1 JAR; no claim is made that its full client is compatible with 1.21.11.
