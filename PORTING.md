# ForgeCompat 1.20.4 Fabric port (Sinytra Connector wrapper)

Goal: **Forge mods for Minecraft 1.20.4 usable on Fabric 1.20.4.**

Upstream ForgeCompat (1.1.11) does this for **1.8.9** by vendoring the Forge 1.8.9
API (176 stub files under `net.minecraftforge.*`), bundled MCP mapping tables, and a
LaunchWrapper-based loader that remaps legacy Forge mod jars at startup. None of
that carries to 1.20.4: Forge mods there use `@Mod` constructor injection,
`IEventBus`, `DeferredRegister` and payload networking, and there is no
LaunchWrapper. Rebuilding that loader is what
[Sinytra Connector](https://modrinth.com/mod/connector) already does for
1.20.4 (Forge → Fabric).

So this port takes the wrapper route: **ForgeCompat becomes a thin 1.20.4 Fabric
mod that depends on Sinytra Connector at runtime** and reports the setup in the
log. Users install Connector + their 1.20.4 Forge mods; ForgeCompat requires
Connector (`fabric.mod.json` depends) so the combination is always installed
together. The port was written source-only: **nothing was built** (no Gradle run).

## What changed

- **Deleted (1.8.9-only):** vendored `net.minecraftforge.*` stubs,
  `net.minecraft.launchwrapper` stubs, `cc.polyfrost.oneconfig` legacy shim,
  `com.mojang.realmsclient` stubs, the whole `org.polyfrost.forgecompat` engine
  (bytecode remapper, FML lifecycle simulation, hooks), `src/essentialApi`,
  Essential 1.8.9-forge libraries, `forgecompat_mappings.gz` /
  `forgecompat_mcp.gz`, `forge_at.cfg`, mixin config + overwrites, and the
  `oldanimations` mapping CSVs.
- **New wrapper** (`org.polyfrost.forgecompat.ForgeCompat`): a client entrypoint
  that checks for Sinytra Connector via Fabric Loader, logs its version (or warns
  how to install it), and reads a small `config/forgecompat.properties`
  (`enabled=false` silences the report). Uses only Loader + Log4j APIs, so it is
  version-stable.
- **Kept:** the empty placeholder stub mods (`src/stub/viafabric`,
  `src/stub/creamykeys`) — nested jars, harmless on Fabric, and they satisfy
  legacy Forge mods that look those mod ids up.
- **Build:** Loom with official Mojang mappings against **1.20.4**, Loader
  **0.16.10**, Fabric API **0.97.0+1.20.4**, Java **17** toolchain/release
  (Error Prone checks dropped — they need a JDK 21+ javac). Ploceus/Feather and
  Pylon (Ornithe 1.8.9) removed. Publishing targets Fabric/1.20.4.
- **`fabric.mod.json`:** `minecraft: 1.20.4`, `java: >=17`, depends on
  `connector: *` (any 1.20.4 Connector build; pin a minimum once you pick one).

## Using it

1. Build this project (`./gradlew build`, JDK 21+ for Gradle; targets Java 17).
2. Install on Fabric 1.20.4: this mod + **Sinytra Connector for 1.20.4**
   (+ whatever Connector itself requires at install time — read its Modrinth
   page; it may pull additional runtime libraries).
3. Drop 1.20.4 Forge mod jars into `mods/` — Connector loads them; ForgeCompat
   logs the detected Connector version at startup.

## First-build checklist

1. `./gradlew build` — the wrapper is intentionally tiny (Loader/Log4j only),
   so this should compile clean; fix any checkstyle/spotless complaints in the
   one source file if the finalizers flag them.
2. Confirm Loader `0.16.10` / Fabric API `0.97.0+1.20.4` resolve; if Loom
   1.17-SNAPSHOT refuses 1.20.4, pin an older Loom in `build.gradle.kts`.
3. Launch with Connector installed and confirm the startup log line; then
   without Connector and confirm the depends error mentions `connector`.
4. Optionally pin `connector` in `fabric.mod.json` to the exact minimum
   Connector version you tested with.
