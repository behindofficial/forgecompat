# ForgeCompat (1.20.4 Fabric)

Run **Forge mods for Minecraft 1.20.4** on **Fabric 1.20.4**.

Upstream ForgeCompat does this for 1.8.9 Forge mods by vendoring the Forge 1.8.9
API and remapping mod jars at startup. For 1.20.4 that engine is replaced by
[Sinytra Connector](https://modrinth.com/mod/connector), which bridges
Forge/NeoForge mods onto Fabric. This mod is the thin 1.20.4 wrapper around it:
it depends on Connector, checks it at startup, and logs the detected version —
Connector itself does the mod loading, SRG remapping, and FML lifecycle bridging.
Full rationale in [PORTING.md](PORTING.md).

## Supported versions

- Minecraft 1.8.9 on Ornithe (upstream ForgeCompat 1.1.11)
- **Minecraft 1.20.4 on Fabric** — this repository, tag `v1.1.11+1.20.4`

## Requirements (1.20.4)

- Minecraft 1.20.4, Fabric Loader ≥ 0.16.10, **Java 17**, Fabric API
- **Sinytra Connector** for 1.20.4 (declared as a hard dependency in
  `fabric.mod.json`; install it next to this mod, plus whatever Connector
  itself requires — see its Modrinth page)

## Usage

1. Install this mod + Sinytra Connector (1.20.4) into Fabric 1.20.4.
2. Drop 1.20.4 **Forge** mod jars into `mods/` — Connector loads them.
3. Optional: set `enabled=false` in `config/forgecompat.properties` to silence
   the startup report.

## Building

JDK 21+ to run Gradle (the mod targets Java 17). No sibling builds needed —
Connector is a runtime-only dependency:

```sh
./gradlew build
```

## License

GPL-3.0 — see [LICENSE](LICENSE).
