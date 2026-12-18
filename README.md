# Brineflare

Brineflare 0.1.0 is an early alpha for **Minecraft Java 1.20.1 on Fabric**. Search shipwrecks and buried treasure for strange fruits, then unleash their powers with a Flare Seal.

## Getting started

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.16.14 or later for Minecraft 1.20.1. Use Java 17.
2. Put the Brineflare JAR and [Fabric API for 1.20.1](https://modrinth.com/mod/fabric-api/version/0.92.2%2B1.20.1) in your `mods` folder. For multiplayer, install both mods on the server and each client.
3. Open buried treasure or a shipwreck's treasure chest. Eat a fruit to awaken its power. Eating another fruit replaces your current power.
4. Craft a **Flare Seal** from one amethyst shard flanked by two copper ingots in a horizontal row. Hold the seal and right-click, or sneak and right-click for the alternate move. The two moves share a cooldown.

## Fruits in 0.1.0

| Fruit | Right-click | Sneak + right-click |
| --- | --- | --- |
| Gale | Dash and briefly slow your fall | Knock nearby hostile mobs back |
| Ember | Scorch a hostile mob you're aiming at | Gain temporary fire resistance |
| Rime | Slow and weaken nearby hostile mobs | Brace for reduced damage at the cost of speed |
| Reef | Breathe underwater and swim faster | Regenerate and gain absorption while in water |
| Storm | Shock an aimed hostile mob and up to two nearby enemies | Gain a burst of speed and haste |

Your power stays with you when you die or change dimensions.

## Build from source

Use JDK 17. Run `bash ./gradlew build` on macOS or Linux, or `.\gradlew.bat build` on Windows. The mod JAR is generated in `build/libs`.
