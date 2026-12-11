#!/usr/bin/env bash
# Builds every mod in mods/ with its own Gradle wrapper, copies each jar to build/mods/<name>.jar,
# then builds epoch-core, which nests all of them into one jar (epoch-core/build/libs).
#
#   tools/build-all.sh               every mod
#   tools/build-all.sh Create smallships   only these (jars already in build/mods are kept)
set -euo pipefail
cd "$(dirname "$0")/.."
OUT="$PWD/build/mods"
mkdir -p "$OUT"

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
LIBS=(
  # Immersive Railroading runs on Universal Mod Core and Track API (versions from its build.gradle).
  "UniversalModCore|https://teamopenindustry.cc/maven/cam72cam/universalmodcore/UniversalModCore/1.21.1-neoforge-1.3.2-18c2ae0/UniversalModCore-1.21.1-neoforge-1.3.2-18c2ae0.jar"
  "TrackAPI|https://teamopenindustry.cc/maven/trackapi/TrackAPI/1.21.1-neoforge-1.3/TrackAPI-1.21.1-neoforge-1.3.jar"
)

for entry in "${MODS[@]}"; do
  IFS='|' read -r name dir task libs <<<"$entry"
  if [ $# -gt 0 ] && [[ " $* " != *" $name "* ]]; then continue; fi
  echo "=== $name"
  (cd "$dir" && ./gradlew "$task" -x test --console=plain)
  # The mod jar is the newest one without a classifier (-sources, -dev, -api, -shadow, ...).
  jar=$(ls -t "$dir/$libs"/*.jar | grep -vE -- '-(sources|dev[a-z-]*|api|javadoc|slim|shadow|downgraded[a-z-]*)\.jar$' | head -1)
  cp "$jar" "$OUT/$name.jar"
done

if [ $# -eq 0 ]; then
  for entry in "${LIBS[@]}"; do
    IFS='|' read -r name url <<<"$entry"
    [ -f "$OUT/$name.jar" ] || curl -fsSL -o "$OUT/$name.jar" "$url"
  done
fi

echo "=== epoch-core"
(cd epoch-core && ./gradlew build --console=plain)
ls -l epoch-core/build/libs
