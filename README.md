# Brineflare

Brineflare is a seafaring adventure mod for **Minecraft Java 1.20.1 on Fabric**. Search shipwrecks and buried treasure for magical fruits that grant new powers.

## Latest update · v0.1.2 Alpha

- Every fruit now has a third move. Cast directly with Z, X and C.
- Eating a second fruit is fatal, even if it is the same kind. Your original power survives death.
- Added operator commands, a cooldown countdown on attempted casts, elemental trails and animated waves.
- Ember attacks ignite dry, flammable enemies even during brief damage immunity.

## Getting started

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.16.14 or later for Minecraft 1.20.1. Use Java 17.
2. Put the Brineflare JAR and [Fabric API for 1.20.1](https://modrinth.com/mod/fabric-api/version/0.92.2%2B1.20.1) in your `mods` folder. For multiplayer, install both mods on the server and each client.
3. Open buried treasure or a shipwreck's treasure chest. Eat a fruit to awaken its power. **Eating another fruit kills you.**
4. Use **Z**, **X** or **C** with any item or an empty hand. Rebind them in **Options → Controls → Key Binds → Brineflare**. All three moves share a cooldown.

In Creative mode, find every fruit in the **Brineflare** tab.

## Fruits

| Fruit | Z | X | C |
| --- | --- | --- | --- |
| Gale | Dash and slow your fall | Blast enemies back | Pull enemies into a rising cyclone |
| Ember | Ignite a target | Resist fire | Ignite nearby enemies and deal extra damage to burning targets |
| Rime | Chill and weaken enemies | Gain armor-like resistance at the cost of speed | Extinguish and freeze nearby enemies |
| Reef | Breathe underwater and swim faster | Heal in water | Refill air and surge through water, pushing mobs away |
| Storm | Chain sparks between enemies | Gain speed and haste | Strike nearby enemies for extra damage when wet |
| Sand | Weaken a target | Blind and slow enemies | Drain health from enemies to heal yourself |
| Prism | Repel and mark mobs with a glow | Gain absorption and resistance | Shatter the mark for extra damage |
| Bloom | Snare mobs | Cure poison and regenerate | Poison mobs and heal yourself and nearby teammates |

### Logia

Gale, Ember, Rime, Storm and Sand let you phase through ordinary melee attacks and physical projectiles. Submerging yourself in water disables that protection and prevents you from casting. Elemental abilities can affect other Logia players when server PvP and team rules allow it.

## Operator commands

Both commands require permission level 2 and one online player. Use a player name or a single-player selector such as `@s`.

- `/brineflare cooldown <player>` clears the current cooldown once.
- `/brineflare reset <player>` clears the fruit and cooldown. Use it before switching fruits.

## Build from source

Use JDK 17. Run `bash ./gradlew build` on macOS or Linux, or `.\gradlew.bat build` on Windows. The mod JAR is generated in `build/libs`.
