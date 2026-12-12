# Epoch

One NeoForge 1.21.1 mod that takes you from the stone age to the nuclear and space age.
It is built from several open-source mods that we edit freely, plus our own glue mod, Epoch Core.

Players install **one jar** (`epoch-core/build/libs/epochcore-*.jar`). Every mod in `mods/` is nested
inside it (NeoForge jar-in-jar) and keeps its own mod id (`create`, `tfc`, `hbm`, ...).

## Layout

| Folder | What it is | Upstream | License |
|---|---|---|---|
| `epoch-core/` | **Our mod.** Cross-mod glue, progression, and the final bundled jar | (ours) | All Rights Reserved |
| `mods/Create/` | Create | Creators-of-Create/Create `mc1.21.1/dev` | Code MIT, assets All Rights Reserved |
| `mods/TerraFirmaCraft/` | TerraFirmaCraft | TerraFirmaCraft/TerraFirmaCraft `1.21.x` | EUPL-1.2 |
| `mods/NTM-Continuum/` | HBM's Nuclear Tech (Continuum) | Warfactory-Official/NTM-Continuum `main` | GPL-3.0 |
| `mods/NTM-Continuum-Space/` | NTM Space addon | Warfactory-Official/NTM-Continuum-Space `main` | GPL-3.0 |
| `mods/Golem-Core/` | Library NTM and NTM Space need | Warfactory-Official/Golem-Core `main` | GPL-3.0 |
| `mods/SuperbWarfare/` | Superb Warfare | Mercurows/SuperbWarfare `0.8.9.2-1.21` (stable; the `1.21` dev branch does not compile) | Code GPL-3.0, assets All Rights Reserved |
| `mods/ImmersiveRailroading/` | Immersive Railroading (UMC) | TeamOpenIndustry/ImmersiveRailroading `master` | LGPL-2.1, models CC BY-NC-SA 4.0 |
| `mods/DragonRise-Reforge/` | DragonRise:Reforge (SBW addon) | no public source: decompiled from the 1.5.1 release jar | MIT |
| `mods/TFC-Ore-Washing/` | TFC Ore Washing | no public source: decompiled from the 1.1.7 release jar | Academic Free License 3.0 |
| `mods/smallships/` | Small Ships (Architectury: only `neoforge/` matters) | talhanation/smallships `1.21.1` | none stated |

The Epoch jar holds only the mods above, the ones we edit. Everything else is a separate jar installed next to it:

| Required mod | Needed by | Get it |
|---|---|---|
| Patchouli 1.21.1-93 | TerraFirmaCraft | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/patchouli) |
| Kotlin for Forge 5.13.0 | SuperbWarfare | [Modrinth](https://modrinth.com/mod/kotlin-for-forge) |
| Universal Mod Core 1.3.2, Track API 1.3 | Immersive Railroading | [teamopenindustry.cc maven](https://teamopenindustry.cc/maven/) |
| GemRender 0.2.0 | Create (runs on GemRender's Flywheel), NTM machine rendering | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/gemrender) |

Addons we do **not** edit, also separate jars:

| Addon | Needs | Get it |
|---|---|---|
| Astikor Carts TFC 1.2.4 | AstikorCarts Redux, TFC Registry API | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/astikor-carts-tfc) |
| TFC Aged Alcohol 3.1 | TFC | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/tfc-aged-alcohol) |
| TFC Support Indicator 1.0.7 | Jade | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/tfc-support-indicator) |
| TFC Hot or Not 1.2 | TFC Registry API | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/tfc-hot-or-not) |
| Precision Prospecting 2.1 | TFC | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/precision-prospecting) |
| Macaw's for TFC Reborn 1.1.0 | TFC, Patchouli | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/macaws-for-terrafirmacraft-reborn) |
| Corpse 1.1.22 | nothing | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/corpse) |
| AstikorCarts Redux 1.2.4 | (needed by Astikor Carts TFC) | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/astikor-carts-redux) |
| TFC Registry API 1.2 | (needed by Astikor Carts TFC, Hot or Not) | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/tfc-registry-api) |
| Jade 15.10.6 | (needed by TFC Support Indicator) | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/jade) |

`tools/build-all.sh` downloads every one of these into `addons/` (exact links in its `LIBS` list), and so does the
Epoch Client run. To add a mod, add its link to `LIBS`.

Each mod keeps its own Gradle build, because they use different Gradle versions and build plugins.
Open a single mod folder in IntelliJ to work on it, or `epoch-core/` to work on the glue.

## Rules

- **NeoForge 1.21.1 only.** NTM, NTM Space and Golem Core are multi-version (Stonecutter) projects;
  they are trimmed to the `1.21.1-neoforge` node. Build them with `./gradlew :1.21.1-neoforge:build`.
- NTM and NTM Space recipe tables are committed as JSON in `mods/NTM-Continuum*/generated-data/pack/`.
  Upstream generates them from `src/recipes` on Minecraft 26.1, which we do not build. Edit the JSON directly.
- Immersive Railroading is a UMC mod. Its build files were generated once with `UMCSetup.jar 1.21.1-neoforge`
  and are committed; do not run the setup again (it deletes `ImmersiveRailroadingIntegration/`). It needs
  Universal Mod Core and Track API at runtime (separate jars, see above).
- DragonRise:Reforge and TFC Ore Washing were decompiled (Vineflower) because their authors publish no
  source. The code builds into the same classes as the release jars, but comments and some local variable
  names are lost. Credit their authors (listed in each `neoforge.mods.toml`) in any release.
- Never rename a mod id. Worlds and recipes depend on them.
- One branch per feature (`tfc-metals-in-create`), PR into `main`. Do not make branches per mod.
- Cross-mod content (recipes, progression) goes in `epoch-core/` when possible, so the forks stay easy to diff.
- Licenses: keep each mod's LICENSE file. Create and Superb Warfare assets are All Rights Reserved:
  ask their authors before publishing a jar that contains them.

## Set up IntelliJ and test in game

1. Install [IntelliJ IDEA](https://www.jetbrains.com/idea/) and [Git for Windows](https://git-scm.com/) (it brings Git Bash).
2. In IntelliJ: **File > New > Project from Version Control**, URL `https://github.com/Kaader0/Epoch`.
3. **File > Project Structure > SDK**: download or pick a **JDK 21** (any vendor).
4. IntelliJ links epoch-core and every mod as Gradle projects by itself (from `.idea/gradle.xml`). The first
   sync takes a while: it downloads Minecraft and every mod's libraries.
5. Put the addon jars in `addons/`. **Patchouli** is required (TFC needs it):
   [Patchouli-1.21.1-93-NEOFORGE.jar](https://modrinth.com/mod/patchouli). Others (Astikor Carts TFC, Corpse, ...) as we add them.
6. Pick **Epoch Client** in the run menu (top right) and press Run, or the bug icon to debug.

**Epoch Client** rebuilds only the mods you changed, copies every mod and addon into `epoch-core/run/mods`, starts
NeoForge 1.21.1 and goes straight into the creative world **Epoch Test**, without the title screen. Delete
`epoch-core/run/saves/Epoch Test` to start over with a new world. Outside IntelliJ, double-click `launch_epoch.bat`.

Push your work from **Git > Commit** (Ctrl+K), then **Git > Push** (Ctrl+Shift+K). Use one branch per feature
(**Git > New Branch**) and open a pull request on GitHub.

## Build everything

Needs JDK 21 (`JAVA_HOME`). From the repo root:

```
tools/build-all.sh                # every mod, then epoch-core
tools/build-all.sh Create         # one mod, then epoch-core
tools/build-all.sh --changed      # only the mods that changed since their last build (no epoch-core)
```

Each mod's jar is copied to `build/mods/`, and `epoch-core` nests all of them into its jar.

## Pull a fix from the original mod

Mods were added with `git subtree --squash`, so upstream changes can still be merged:

```
git subtree pull --prefix=mods/Create https://github.com/Creators-of-Create/Create mc1.21.1/dev --squash
```

Expect merge conflicts where we changed the same lines.
