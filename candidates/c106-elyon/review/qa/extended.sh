set -eu
source ./env
python qa/legacy.py
python qa/server.py "$DEV" "$1" "$2" c105/story-qa mind/gametest c102/qa c103/qa base/legacy/fontes-e-provas/c95/qa/regente-legacy/sword-src c100/defense-qa c100/combat-qa base/legacy/fontes-e-provas/lanes/wind_rescue/qa/wind-qa.jar
