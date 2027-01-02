import sys,json
from pathlib import Path
sys.path.insert(0,'kit')
import bootstrap_core as kit
print(kit.setup_runtime(json.load(open('kit/runtime-lock.json')),Path('VillageMind-Dev/deps').resolve()))
