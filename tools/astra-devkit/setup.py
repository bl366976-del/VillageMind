import json,sys
from pathlib import Path
from bootstrap_core import cli
P=Path(__file__).resolve().parent
def read(name):return json.loads((P/name).read_text(encoding="utf-8"))
sys.exit(cli(read('C99-manifest.json'),read('runtime-lock.json'),read('history-lock.json')))
