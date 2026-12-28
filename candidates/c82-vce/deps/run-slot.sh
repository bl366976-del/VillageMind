#!/bin/bash
set -euo pipefail
D="$(cd "$(dirname "$0")" && pwd)"
[[ $# -ge 2 ]] || { echo "usage: $0 server|client command [args...]" >&2; exit 2; }
kind="$1";shift
case "$kind" in
 server) slots=(1 2 3);;
 client) slots=(1);;
 *) exit 2;;
esac
while :;do
 for n in "${slots[@]}";do
  exec 9>"$D/slots/$kind-$n.lock"
  if flock -n 9;then
   echo "Acquired $kind slot $n" >&2
   exec "$@"
  fi
  exec 9>&-
 done
 sleep .5
done
