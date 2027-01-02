set -eu
bash release.sh >build.log 2>&1
J=$(ls out/*.jar)
bash qa/test.sh "$J" "$1" >"$1.log" 2>&1 &
job=$!
bash qa/capture/build.sh "$J" && VM_SCENES=BARD bash qa/capture/run.sh "$J" "$2" >"$2.log" 2>&1
wait "$job"
