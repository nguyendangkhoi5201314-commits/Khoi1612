# Xianxia Cultivation: Immortal Sword Art (Minecraft 26.3 — Fabric)

## Quick Build Instructions (MacBook Air M2 / macOS / Linux / Windows)

1. **Install Java 25** (required for Minecraft Java Edition 26.3):
   ```bash
   brew install openjdk@25
   ```
2. **Verify Fabric API version tag** (if Mojang/Fabric released a newer patch for `26.3`):
   - Open `gradle.properties` and check `fabric_version` against [Modrinth Fabric API](https://modrinth.com/mod/fabric-api).
3. **Build the Mod `.jar`**:
   ```bash
   gradle build
   ```
   *(Or `./gradlew build` if you generate the Gradle wrapper via `gradle wrapper`).*
4. **Install into Minecraft 26.3**:
   - Copy `build/libs/immortal-sword-art-1.0.0.jar` into your `.minecraft/mods/` folder alongside `fabric-api` for `26.3`.

## Controls (Configurable in-game via `K` or Minecraft Controls)
- **`V`**: Summon / Dismiss Floating Swords
- **`R`**: Mount / Dismount Flying Sword (`WASD` steer, `Space` ascend, `Shift` descend)
- **`G`**: Cycle Sword Formation (`Lotus Halo`, `Big Dipper`, `Sword Wings`, `Guardian Sphere`, `Heavenly Taiji Wheel`)
- **`H`**: Cycle Sword Count (`1`, `2`, `4`, `6`, `8`)
- **`Z`**: Sword Qi (`Shift + Z`: Crescent Sword Slash)
- **`X`**: Flying Sword Formation Strike (Swords orbit enemies then pierce & recall)
- **`C`**: Sword Shield (`Shift + C`: Sword Domain)
- **`B`**: Sword Rain (`Shift + B`: Spatial Rift)
- **`N`**: Instant Sword Movement (Aerial Sword-Step Dash)
- **`K`**: Open Xianxia Cultivation & Performance Config Menu
