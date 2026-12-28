#!/bin/bash
set -euo pipefail
D=$(cd "$(dirname "$0")" && pwd)
C=$(realpath "$1"); R=$(realpath -m "$2"); shift 2
mkdir -p "$R/mods"
# Always use an empty dedicated run directory, not a previous world.
if [[ -e "$R/run.log" ]]; then echo "Refusing existing run directory $R" >&2;exit 2;fi
cp "$C" "$R/mods/villagemind.jar"; cp "$D/api.jar" "$D/gametest.jar" "$R/mods/"
for t in "$@"; do cp "$t" "$R/mods/"; done
sha256sum "$R"/mods/*.jar > "$R/hash.txt"
CP="$D/loader.jar:$D/server-runtime/*"
for f in "$D"/libs/{asm*,sponge-mixin*,mixinextras*}.jar;do CP="$CP:$f";done
cd "$R"
set +e
"$D/run-slot.sh" server timeout 240 "$D/jdk25/bin/java" -Xmx1200m -XX:ActiveProcessorCount=2 -Dfabric.gameJarPath="$D/server-runtime/server-26.4.1.jar" -Dfabric-api.gametest=1 "-Dfabric-api.gametest.report-file=$R/report.xml" -cp "$CP" net.fabricmc.loader.impl.launch.knot.KnotServer nogui >"$R/run.log" 2>&1
rc=$?
set -e
echo "$rc" > "$R/exit"
grep -E 'All .*required tests|failed [0-9]|ERROR.*GameTest' "$R/run.log"|tail -6 || true
echo "$R EXIT $rc";exit "$rc"
