set -eu
source ./env
python qa/server.py "$DEV" "$1" "$2" c105/story-qa mind/gametest c102/qa c103/qa c100/defense-qa c100/combat-qa
