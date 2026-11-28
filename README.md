# Nightime

A PvP utility client mod for Fabric (Minecraft 1.21.11, Java 21). Original code, not derived from any other client.
Press **Right Shift** in-game for the menu. Zoom is **C**. Settings save to `config/nightime.json`.

## Build
    ./gradlew build        # jar appears in build/libs/nightime-1.0.0.jar
Install Fabric Loader + Fabric API, drop the jar in `mods/`.
If Gradle complains about versions, grab the current ones from https://fabricmc.net/develop and edit `gradle.properties` / `build.gradle`.

## Modules included
PvP: Damage Tint, Crosshair, Crosshair Addons, Crossbow Tweaks, Optimizers, Auto Deafen, Shield Tweaks
Visuals: Weather Changer
HUD: Keystrokes (+CPS), Ping, Potion HUD, Armor HUD, Watermark, Saturation Overlay, FPS Counter, Coordinates
Player: Zoom
Misc: Sound Controller

## Roadmap (need rendering hooks / mixins, not in this first version)
Transparent Players, Renders, Pop Chams, Hand Tweaks, Nametags, Cobweb Tweaks, Block Overlay, Fullbright,
Ambience, Totem Tweaks, Death Animation, Motion Blur, Nostalgia, Custom End Crystals, Item Highlighter,
GUI Tweaks, Music, Shulker Tooltips, Hide Armor, Clean View, Hide Inventory Model, Auto Text, Screenshot, Chat,
Discord RPC. (TierTagger, Anti Alt: need an external service / more detail on intended behaviour.)

## Getting the most FPS
The **Optimizers** module drops particles, clouds, shadows, smooth lighting, biome blend, mipmaps, entity and
render distance, and removes the FPS cap. It restores your original settings when switched off.
That is settings-level tuning. For the really big jumps, rendering has to be replaced, which is what these do:
- **Sodium** (rendering engine, biggest single gain), **Lithium** (game logic), **FerriteCore** (memory),
  **EntityCulling**, **ImmediatelyFast**, **ModernFix**
- Give Minecraft 4-6 GB (not more) and use Java 21 with: `-XX:+UseG1GC -XX:MaxGCPauseMillis=50 -XX:+UnlockExperimentalVMOptions -XX:+AlwaysPreTouch`
