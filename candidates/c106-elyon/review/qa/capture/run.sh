#!/bin/bash
set -euo pipefail
P="$(cd "$(dirname "$0")" && pwd)"; D="$(realpath "$P/../../VillageMind-Dev/deps")"
MOD="$(realpath "$1")"; TEMP="$(realpath "$P/../../tmp105/demo")"
[[ "$2" =~ ^[a-zA-Z0-9_-]+$ ]] || exit 2
RUN="$PWD/$2";mkdir -p "$RUN/mods" "$RUN/frames" "$RUN/assets/indexes" "$RUN/xdg/cache"
if [ -n "$(find "$RUN/frames" -maxdepth 1 -type f -print -quit)" ]; then
 echo "Refusing to mix new native capture with existing frames in $RUN" >&2; exit 2
fi
echo '{"objects":{}}' > "$RUN/assets/indexes/36.json"
cp "$MOD" "$RUN/mods/villagemind.jar";cp "$D/api.jar" "$RUN/mods/api.jar";cp "$D/client-gametest.jar" "$RUN/mods/client-gametest.jar";cp "$TEMP/demo.jar" "$RUN/mods/demo.jar"
cd "$RUN"
sha256sum mods/villagemind.jar mods/demo.jar > INPUT-SHA256SUMS.txt
cat INPUT-SHA256SUMS.txt
export LP_NUM_THREADS="${LP_NUM_THREADS:-6}" XDG_RUNTIME_DIR="$RUN/xdg" XDG_CACHE_HOME="$RUN/xdg/cache" SDL_VIDEODRIVER=offscreen LIBGL_ALWAYS_SOFTWARE=1 SDL_AUDIODRIVER=dummy ALSOFT_DRIVERS=wave ALSOFT_CONF="$RUN/openal.conf"
printf '[general]\nfrequency=48000\nchannels=stereo\nsample-type=int16\n[wave]\nfile=%s\n' "$RUN/live.wav" >"$RUN/openal.conf"
exec timeout 2100 "$D/jdk25/bin/java" -Xmx2100m -XX:TieredStopAtLevel=1 -XX:ActiveProcessorCount=4 \
 -Djava.library.path="$D/natives" -Dorg.lwjgl.librarypath="$D/natives" -Dfabric.gameJarPath="$D/client.jar" -Dfabric.client.gametest -Dfabric.client.gametest.modid=vmc70solardemo \
 -Dvillagemind.solar.beat.trace=true -Dvillagemind.solar.music.trace=true -Dvm.retake="${RETAKE:-false}" -Dvm.range="${VM_RANGE:-4}" -Dvm.scenes="${VM_SCENES:-DISCS}" -Dvm.capture.raw="${VM_RAW:-false}" -Dvm.capture.dir="$RUN/frames" -cp "$D/client.jar:$D/libs/*:$D/loader.jar" net.fabricmc.loader.impl.launch.knot.KnotClient \
 --username SolarDemo --version 26.4.1 --gameDir "$RUN" --assetsDir "$RUN/assets" --assetIndex 36 --uuid 11111111-2222-3333-4444-555555555555 --accessToken 0 --userType legacy --versionType release --width 768 --height 432
