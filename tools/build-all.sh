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
  "smallships|mods/smallships|:neoforge:build|neoforge/build/libs"
  # ponytail: Immersive Railroading needs `java -jar UMCSetup.jar 1.21.1-neoforge` run once in its folder
  # (generates its build.gradle) before it can be added here.
)

for entry in "${MODS[@]}"; do
  IFS='|' read -r name dir task libs <<<"$entry"
  if [ $# -gt 0 ] && [[ " $* " != *" $name "* ]]; then continue; fi
  echo "=== $name"
  (cd "$dir" && ./gradlew "$task" -x test --console=plain)
  # The mod jar is the one without a classifier (-sources, -dev, -api, ...).
  jars=$(find "$dir/$libs" -maxdepth 1 -name '*.jar' ! -name '*-sources.jar' ! -name '*-dev*.jar' ! -name '*-api.jar' ! -name '*-javadoc.jar' ! -name '*-slim.jar')
  if [ "$(echo "$jars" | grep -c .)" -ne 1 ]; then
    echo "Expected one jar in $dir/$libs, found: $jars" >&2
    exit 1
  fi
  cp "$jars" "$OUT/$name.jar"
done

echo "=== epoch-core"
(cd epoch-core && ./gradlew build --console=plain)
ls -l epoch-core/build/libs
