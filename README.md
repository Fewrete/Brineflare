# Brineflare

Brineflare is a seafaring adventure mod for **Minecraft Java 1.20.1 on Fabric**. Search shipwrecks and buried treasure for magical fruits that grant new powers.

## Getting started

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.16.14 or later for Minecraft 1.20.1. Use Java 17.
2. Put the Brineflare JAR and [Fabric API for 1.20.1](https://modrinth.com/mod/fabric-api/version/0.92.2%2B1.20.1) in your `mods` folder. For multiplayer, install both mods on the server and each client.
3. Open buried treasure or a shipwreck's treasure chest. Eat a fruit to awaken its power. Eating another fruit replaces your current power.
4. Press **Z** for the primary ability and **X** for the secondary ability. Change either key in **Options → Controls → Key Binds → Brineflare**. The two abilities share a cooldown.

Find every fruit and the Flare Seal in the **Brineflare** Creative tab. The seal also lets you cast with right-click and sneak + right-click. Craft it with an amethyst shard between two copper ingots.

## Fruits

| Fruit | Primary (Z) | Secondary (X) |
| --- | --- | --- |
| Gale | Dash and briefly slow your fall | Damage and knock nearby enemies back |
| Ember | Scorch an enemy you're aiming at | Gain temporary fire resistance |
| Rime | Damage, slow and weaken nearby enemies | Brace for reduced damage at the cost of speed |
| Reef | Breathe underwater and swim faster | Regenerate and gain absorption while in water |
| Storm | Shock an aimed enemy and up to two nearby enemies | Gain a burst of speed and haste |
| Sand | Strike and weaken an aimed enemy | Damage, blind and slow nearby enemies in a sandstorm |
| Prism | Push hostile mobs back and make them glow | Gain absorption and brief resistance |
| Bloom | Snare nearby hostile mobs | Clear poison and regenerate health |

Your power stays with you when you die or change dimensions.

### Logia

Gale, Ember, Rime, Storm and Sand let you phase through ordinary melee attacks and physical projectiles. Submerging yourself in water disables that protection and prevents you from casting. Elemental abilities can affect other Logia players when server PvP and team rules allow it.

## Build from source

Use JDK 17. Run `bash ./gradlew build` on macOS or Linux, or `.\gradlew.bat build` on Windows. The mod JAR is generated in `build/libs`.
