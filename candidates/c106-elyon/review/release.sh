set -eu
source ./env
J="$PWD/out/villagemind-0.15.6-vesper.1.jar"
python build.py "$DEV" "$B" "$J"
(cd music && python check_jar.py "$J")
