#!/usr/bin/env bash
# Builds every mod in mods/ with its own Gradle wrapper, copies each jar to build/mods/<name>.jar,
# then builds epoch-core, which nests all of them into one jar (epoch-core/build/libs).
#
#   tools/build-all.sh                      every mod, then epoch-core
#   tools/build-all.sh Create smallships    only these, then epoch-core (other jars in build/mods are kept)
#   tools/build-all.sh --changed            only mods with files newer than their jar; no epoch-core
#                                           (what the "Epoch Client" run uses before launching)
set -euo pipefail
cd "$(dirname "$0")/.."
OUT="$PWD/build/mods"
mkdir -p "$OUT"

CHANGED=0
if [ "${1:-}" = "--changed" ]; then CHANGED=1; shift; fi

# Fingerprint of a mod folder's current files (committed or not), via a private git index kept in build/mods.
# git only re-reads files whose size or time changed, so this takes about a second.
stamp() {
  GIT_INDEX_FILE="$OUT/.git-index" git -c core.safecrlf=false add -A -- "$1" 2>/dev/null && GIT_INDEX_FILE="$OUT/.git-index" git write-tree --prefix="$1/"
}
# True when the mod has no jar yet, or its files changed since that jar was built.
# ponytail: a mod is not rebuilt when only a library it compiles against changed (Golem Core for NTM,
# SuperbWarfare for DragonRise); build it by name for that.
changed() {
  [ ! -f "$OUT/$1.jar" ] || [ "$(cat "$OUT/$1.stamp" 2>/dev/null)" != "$(stamp "$2")" ]
}

# name | folder | gradle task | folder holding the built jar
MODS=(
  "Create|mods/Create|build|build/libs"
  "TerraFirmaCraft|mods/TerraFirmaCraft|build|build/libs"
  "Golem-Core|mods/Golem-Core|:1.21.1-neoforge:build|versions/1.21.1-neoforge/build/libs"
  "NTM-Continuum|mods/NTM-Continuum|:1.21.1-neoforge:build|versions/1.21.1-neoforge/build/libs"
  "NTM-Continuum-Space|mods/NTM-Continuum-Space|:1.21.1-neoforge:build|versions/1.21.1-neoforge/build/libs"
  "SuperbWarfare|mods/SuperbWarfare|build|build/libs"
  "DragonRise-Reforge|mods/DragonRise-Reforge|build|build/libs"   # compiles against SuperbWarfare's jar: keep after it
  "TFC-Ore-Washing|mods/TFC-Ore-Washing|build|build/libs"
  "smallships|mods/smallships|:neoforge:build|neoforge/build/libs"
  "ImmersiveRailroading|mods/ImmersiveRailroading|build|build/libs"
)

# Libraries a mod needs at runtime that are not in its own jar: name | URL.
# Mods we do not edit that the game needs: never bundled, only downloaded into addons/ (next to Patchouli and the
# other addons) so the test client has them. Players install these separately.
LIBS=(
  # GemRender (NTM's fast machine renderer) also brings the Flywheel that Create runs on; see mods/Create/build.gradle.
  "GemRender|https://cursemaven.com/curse/maven/gemrender-1735539/10182064/gemrender-1735539-10182064.jar"
  "KotlinForForge|https://cdn.modrinth.com/data/ordsPcFz/versions/9ZlVvei8/kotlinforforge-5.13.0-all.jar"   # SuperbWarfare is Kotlin
  # Immersive Railroading runs on Universal Mod Core and Track API (versions from its build.gradle).
  "UniversalModCore|https://teamopenindustry.cc/maven/cam72cam/universalmodcore/UniversalModCore/1.21.1-neoforge-1.3.2-18c2ae0/UniversalModCore-1.21.1-neoforge-1.3.2-18c2ae0.jar"
  "TrackAPI|https://teamopenindustry.cc/maven/trackapi/TrackAPI/1.21.1-neoforge-1.3/TrackAPI-1.21.1-neoforge-1.3.jar"
  # TFC addons and other mods for the pack.
  "Patchouli|https://cursemaven.com/curse/maven/patchouli-306770/7730942/patchouli-306770-7730942.jar"   # guide books (TFC needs it)
  "AstikorCartsTFC|https://cursemaven.com/curse/maven/astikor-carts-tfc-844019/8054123/astikor-carts-tfc-844019-8054123.jar"
  "TFCAgedAlcohol|https://cursemaven.com/curse/maven/tfc-aged-alcohol-880532/7172822/tfc-aged-alcohol-880532-7172822.jar"
  "TFCSupportIndicator|https://cursemaven.com/curse/maven/tfc-support-indicator-1195624/7699998/tfc-support-indicator-1195624-7699998.jar"
  "TFCHotOrNot|https://cursemaven.com/curse/maven/tfc-hot-or-not-499096/7342480/tfc-hot-or-not-499096-7342480.jar"
  "PrecisionProspecting|https://cursemaven.com/curse/maven/precision-prospecting-700638/8672142/precision-prospecting-700638-8672142.jar"
  "MacawsTFC|https://cursemaven.com/curse/maven/macaws-for-terrafirmacraft-reborn-1669399/8740467/macaws-for-terrafirmacraft-reborn-1669399-8740467.jar"
  "Corpse|https://cursemaven.com/curse/maven/corpse-316582/9289316/corpse-316582-9289316.jar"
  # Needed by the addons above.
  "TFCRegistryAPI|https://cursemaven.com/curse/maven/tfc-registry-api-1396119/7324760/tfc-registry-api-1396119-7324760.jar"   # Astikor Carts TFC, Hot or Not
  "AstikorCartsRedux|https://cursemaven.com/curse/maven/astikor-carts-redux-916493/8590778/astikor-carts-redux-916493-8590778.jar"   # Astikor Carts TFC
  "Jade|https://cursemaven.com/curse/maven/jade-324717/8591319/jade-324717-8591319.jar"   # Support Indicator
)

for entry in "${MODS[@]}"; do
  IFS='|' read -r name dir task libs <<<"$entry"
  if [ $# -gt 0 ] && [[ " $* " != *" $name "* ]]; then continue; fi
  if [ $CHANGED = 1 ] && ! changed "$name" "$dir"; then continue; fi
  echo "=== $name"
  (cd "$dir" && ./gradlew "$task" -x test --console=plain)
  # The mod jar is the newest one without a classifier (-sources, -dev, -api, -shadow, ...).
  jar=$(ls -t "$dir/$libs"/*.jar | grep -vE -- '-(sources|dev[a-z-]*|api|javadoc|slim|shadow|downgraded[a-z-]*)\.jar$' | head -1)
  cp "$jar" "$OUT/$name.jar"
  stamp "$dir" > "$OUT/$name.stamp"
done

for entry in "${LIBS[@]}"; do
  IFS='|' read -r name url <<<"$entry"
  [ -f "addons/$name.jar" ] || curl -fsSL -o "addons/$name.jar" "$url"
done
[ $CHANGED = 1 ] && exit 0

echo "=== epoch-core"
(cd epoch-core && ./gradlew build --console=plain)
ls -l epoch-core/build/libs
