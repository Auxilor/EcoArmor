<div align="center">

# EcoArmor

**Custom armor sets with full set effects, tiers and upgrades.**

[![Version](https://img.shields.io/github/v/tag/Auxilor/EcoArmor?sort=semver&style=for-the-badge&label=version&color=2ea44f)](https://ecohub.wiki/resources/ecoarmor)
[![Build](https://img.shields.io/github/actions/workflow/status/Auxilor/EcoArmor/build.yml?branch=master&style=for-the-badge&label=build)](https://github.com/Auxilor/EcoArmor/actions/workflows/build.yml)
[![Servers](https://img.shields.io/bstats/servers/10002?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoArmor/10002)
[![Players](https://img.shields.io/bstats/players/10002?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoArmor/10002)
[![Discord](https://img.shields.io/discord/452518336627081236?style=for-the-badge&label=discord&color=5865F2)](https://discord.gg/ZcwpSsE)

![Minecraft 1.21+](https://img.shields.io/badge/Minecraft-1.21+-62B47A?style=flat-square)
![Spigot, Paper and Folia](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Folia-supported-F7CF0D?style=flat-square)
[![License](https://img.shields.io/badge/license-GPLv3-lightgrey?style=flat-square)](LICENSE.md)

[Buy](#buy) · [Documentation](https://ecohub.wiki/wiki/ecoarmor) · [Features](#features) · [Build](#build) · [Discord](https://ecohub.wiki/discord) · [Donate](https://ecohub.wiki/donate)

</div>

---

## Features

- **Set effects.** Effects for wearing the full set, and optional partial effects for wearing some of it.
- **Tiers.** Attribute upgrades for each piece, applied by dropping an Upgrade Crystal on it.
- **Advancement.** Advancement Shards unlock a second, stronger group of effects for a set.
- **Conditions.** Limit a set to the worlds, levels or situations you choose.
- **Config files.** Every set, tier and recipe is yours to change, and the defaults are there to build from.

## Buy

| | |
| --- | --- |
| **EcoArmor** | [EcoHub](https://ecohub.wiki/resources/ecoarmor), [SpigotMC](https://www.spigotmc.org/resources/88246/), [BuiltByBit](https://builtbybit.com/resources/23939/), [VoxelShop](https://polymart.org/resource/687) or [McModels](https://mcmodels.net/products/18028/ecoarmor/) |
| **Requires** | [eco](https://ecohub.wiki/resources/eco) 2027.01 or newer |
| **Minecraft** | 1.21 or newer |
| **Server** | Paper (recommended), Spigot or Folia |

Put EcoArmor and eco in `plugins/` and restart.

> [!IMPORTANT]
> **Coming from a version before 2027.01?** Back up your server and database, then update eco and all of your eco plugins
> together. Old and new versions do not work with each other. The [eco README](https://github.com/Auxilor/eco#download) has the
> details.

## Documentation

The [wiki](https://ecohub.wiki/wiki/ecoarmor) covers everything. Good places to start:

- [How to Make an Armor Set](ecohub/ecoarmor/how-to-make-a-custom-set.md)
- [How to Make a Tier](ecohub/ecoarmor/how-to-make-a-custom-tier.md)
- [Commands and Permissions](ecohub/ecoarmor/commands-and-permissions.md)
- [Plugin Config](ecohub/ecoarmor/plugin-config.md)

## Build

You need Java 25 or newer to run Gradle.

```bash
git clone https://github.com/Auxilor/EcoArmor
cd EcoArmor
./gradlew build
```

### API

`build.gradle.kts`

```kotlin
repositories {
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("wiki.ecohub:EcoArmor:2027.01")
}
```

Questions are welcome in the [Discord](https://ecohub.wiki/discord).

## License

EcoArmor is licensed under the [GNU GPLv3](LICENSE.md).

---

<div align="center">

### Our hosting partner

<a href="https://bearded.wtf/eco"><img src="https://ecohub.wiki/api/public/media/beardedhost-wide" alt="BeardedHost"></a>

</div>
