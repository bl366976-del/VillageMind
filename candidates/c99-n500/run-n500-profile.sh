#!/bin/bash
set -euo pipefail
B=$(cd "$(dirname "$0")" && pwd)
D="$B/dev/deps"; J="$B/dev/delivery/villagemind-0.14.99-regente-redesign.1.jar"; QA="$B/qa/stress-500-qa.jar"
mode=$1; R="$B/$2"; [[ "$mode" == baseline || "$mode" == profile || "$mode" == tuned ]]; [[ ! -e "$R" ]]
mkdir -p "$R/mods";cp "$J" "$R/mods/villagemind.jar";cp "$D/api.jar" "$D/gametest.jar" "$QA" "$R/mods/"
sha256sum "$R"/mods/*.jar > "$R/hash.txt"
printf 'level-seed=85170023\n' > "$R/server.properties"
CP="$D/loader.jar:$D/server-runtime/*";for f in "$D"/libs/{asm*,sponge-mixin*,mixinextras*}.jar;do CP="$CP:$f";done
opts=()
case "$mode" in
 baseline) ;;
 tuned) opts+=(-XX:+UnlockExperimentalVMOptions -XX:G1MaxNewSizePercent=25) ;;
 profile) opts+=(-XX:+UnlockExperimentalVMOptions -XX:G1MaxNewSizePercent=25 "-XX:StartFlightRecording=name=VillageMindN500,settings=profile,filename=$R/c99-n500.jfr,dumponexit=true,maxsize=128m") ;;
esac
printf '%s\n' "$mode" "${opts[@]}" > "$R/launch-options.txt"
cd "$R";set +e
timeout 420 "$D/jdk25/bin/java" -Xms1200m -Xmx1200m -XX:ActiveProcessorCount=2 -XX:+UseG1GC "-Xlog:gc*:file=$R/gc.log:time,uptimemillis,level,tags" "${opts[@]}" -Dfabric.gameJarPath="$D/server-runtime/server-26.4.1.jar" -Dfabric-api.gametest=1 "-Dfabric-api.gametest.report-file=$R/report.xml" -Dvillagemind.stress.population=500 -cp "$CP" net.fabricmc.loader.impl.launch.knot.KnotServer nogui >"$R/run.log" 2>&1
rc=$?;echo "$rc" > "$R/exit";grep -E 'VM_PROFILE_WINDOW|C90_STRESS_(BEGIN|RESULT|CAPACITY|ABORT|GROUP)|All .*required tests|failed' "$R/run.log"|tail -18||true;exit "$rc"
