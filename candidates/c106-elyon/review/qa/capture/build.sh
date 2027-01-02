#!/bin/bash
set -euo pipefail
B=$(realpath "$1")
cd "$(dirname "$0")"
D=$(realpath ../../VillageMind-Dev/deps)
TEMP=../../tmp105/demo
mkdir -p "$TEMP"
dst=$(mktemp -d)
trap 'rm -rf -- "$dst"' EXIT
"$D/jdk25/bin/javac" -proc:none -encoding UTF-8 -cp "$B:$D/client.jar:$D/libs/*:$D/api-jars/*:$D/loader.jar:$D/client-gametest.jar" -d "$dst" $(find src -name '*.java')
cp -r res/. "$dst/"
"$D/jdk25/bin/jar" cf "$TEMP/demo.jar" -C "$dst" .
