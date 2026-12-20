"""Run Gradle and Fabric GameTests against pinned binaries. Requires Python >=3.11 and JDK 25."""
import argparse
import hashlib
import json
import os
import re
from pathlib import Path
import shutil
import subprocess
import tempfile
import urllib.request
import xml.etree.ElementTree as ET
import zipfile

root = Path(__file__).resolve().parents[1]
version = json.loads((root / "src/main/resources/fabric.mod.json").read_text(encoding="utf-8"))["version"]
cache = root / ".verification" / version
deps = root / ".verification/deps"


def require_jdk25(env):
    """Use the same JDK for Gradle and the server, before fetching dependencies."""
    java_name, javac_name = ("java.exe", "javac.exe") if os.name == "nt" else ("java", "javac")
    java = str(Path(env["JAVA_HOME"]) / "bin" / java_name) if env.get("JAVA_HOME") else java_name
    try:
        result = subprocess.run([java, "-XshowSettings:properties", "-version"], env=env,
                                capture_output=True, text=True, errors="replace", check=True, timeout=10)
    except (OSError, subprocess.SubprocessError) as exc:
        raise RuntimeError("Não foi possível iniciar o Java. Aponte JAVA_HOME para um JDK 25.") from exc
    output = result.stdout + "\n" + result.stderr
    version = re.search(r"(?m)^\s*java\.specification\.version\s*=\s*([0-9]+)\s*$", output)
    home = re.search(r"(?m)^\s*java\.home\s*=\s*(.+?)\s*$", output)
    if not version or version.group(1) != "25":
        found = version.group(1) if version else "não identificado"
        raise RuntimeError(f"O VillageMind requer JDK 25; Java detectado: {found}. Ajuste JAVA_HOME.")
    if not home:
        raise RuntimeError("O Java não informou sua instalação. Aponte JAVA_HOME para um JDK 25.")
    jdk = Path(home.group(1))
    if not jdk.is_absolute() or not (jdk / "bin" / javac_name).is_file():
        raise RuntimeError("A instalação do Java não contém javac. Use um JDK 25, não apenas o JRE.")
    env["JAVA_HOME"] = str(jdk)
    return str(jdk / "bin" / java_name)


def sha(path):
    with path.open("rb") as src:
        return hashlib.file_digest(src, "sha256").hexdigest()


def fetch(entry):
    dest = deps / entry["file"]
    dest.parent.mkdir(parents=True, exist_ok=True)
    if dest.is_file() and sha(dest) == entry["sha256"]:
        return dest
    part = dest.with_suffix(".part")
    with urllib.request.urlopen(entry["url"], timeout=180) as stream, part.open("wb") as out:
        shutil.copyfileobj(stream, out)
    if sha(part) != entry["sha256"]:
        raise RuntimeError("Checksum incorreto em " + str(dest))
    part.replace(dest)
    return dest


def extract(archive, folders):
    files = []
    with zipfile.ZipFile(archive) as src:
        for name in src.namelist():
            if name.startswith(folders) and name.endswith(".jar"):
                dest = deps / "unpacked" / Path(name).name
                dest.parent.mkdir(exist_ok=True)
                # Never truncate a library in use by an active test server.
                with tempfile.NamedTemporaryFile(dir=dest.parent, delete=False) as tmp:
                    part = Path(tmp.name)
                try:
                    with src.open(name) as inp, part.open("wb") as out:
                        shutil.copyfileobj(inp, out)
                    if not dest.exists() or sha(part) != sha(dest):
                        part.replace(dest)
                finally:
                    part.unlink(missing_ok=True)
                files.append(dest)
    return sorted(files)


def verify_package(path):
    """Catch missing client resources that a headless GameTest cannot render."""
    base = "assets/villagemind"
    with zipfile.ZipFile(path) as jar:
        if jar.testzip() is not None:
            raise RuntimeError("JAR com entrada danificada")
        meta = json.loads(jar.read("fabric.mod.json"))
        if meta["id"] != "villagemind" or meta["version"] != version:
            raise RuntimeError("Metadados divergentes do projeto")
        translations = [json.loads(jar.read(f"{base}/lang/{lang}.json"))
                        for lang in ("pt_br", "en_us")]
        if translations[0].keys() != translations[1].keys():
            raise RuntimeError("As traduções têm chaves diferentes")
        for block in ("sawmill", "drafting_table"):
            key = "block.villagemind." + block
            if not all(lang.get(key) for lang in translations):
                raise RuntimeError(f"Bloco sem tradução: {block}")
            model = json.loads(jar.read(f"{base}/models/block/{block}.json"))
            for face in ("top", "bottom", "side"):
                texture = model["textures"][face].removeprefix("villagemind:")
                png = jar.read(f"{base}/textures/{texture}.png")
                if not png.startswith(b"\x89PNG\r\n\x1a\n") or png[16:24] != bytes.fromhex("0000001000000010"):
                    raise RuntimeError(f"Textura inválida: {texture}")
            for folder in (f"{base}/items", f"{base}/blockstates",
                           "data/villagemind/recipe", "data/villagemind/loot_table/blocks"):
                json.loads(jar.read(f"{folder}/{block}.json"))
        professions = ("none nitwit farmer fisherman fletcher shepherd mason leatherworker "
                       "butcher toolsmith weaponsmith armorer cartographer librarian cleric")
        for profession in professions.split():
            skin = jar.read(f"{base}/textures/entity/resident/{profession}.png")
            if not skin.startswith(b"\x89PNG\r\n\x1a\n") or skin[16:24] != bytes.fromhex("0000008000000080"):
                raise RuntimeError(f"Atlas inválido: {profession}")
        mixins = json.loads(jar.read("villagemind.mixins.json"))
        if "ResidentRenderMixin" not in mixins.get("client", []):
            raise RuntimeError("Renderizador não registrado no cliente")
    print("JAR, estações, texturas e idiomas OK", flush=True)


def launch(java, cp, folder, mods, selector, phase, benchmark=False):
    directory = cache / folder
    moddir = directory / "mods"
    moddir.mkdir(parents=True, exist_ok=True)
    if any(p.name not in {src.name for src in mods} for p in moddir.glob("*.jar")):
        raise RuntimeError("Pasta de ensaio contém JAR inesperado")
    for src in mods:
        shutil.copy2(src, moddir / src.name)
    report = directory / "reports" / (phase + ".xml")
    report.parent.mkdir(exist_ok=True)
    (directory / "server.properties").touch(exist_ok=True)
    report.unlink(missing_ok=True)
    params = [java, "-Xmx1300m", "-Dfabric-api.gametest", "-Dvm.phase=" + phase,
              "-Dfabric-api.gametest.report-file=" + str(report), "-Dfabric-api.gametest.filter=" + selector]
    if benchmark:
        params.extend(["-XX:ActiveProcessorCount=3", "-Xms768m",
                       "-XX:StartFlightRecording=filename=run.jfr,settings=profile,dumponexit=true"])
    params.extend(["-cp", cp, "net.fabricmc.loader.impl.launch.knot.KnotServer", "nogui"])
    with (directory / (phase + ".log")).open("wb") as log:
        subprocess.run(params, stdout=log, stderr=subprocess.STDOUT, cwd=directory, check=True)
    tests = list(ET.parse(report).iter("testcase"))
    if len(tests) != (72 if phase == "write" else 1) or any(len(t) for t in tests):
        raise RuntimeError("Relatório ausente ou incompleto: " + str(report))
    print(folder, phase, len(tests), "OK", flush=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repeat", type=int, default=1, choices=range(1,11),
                        help="Rodadas funcionais com escrita e leitura em JVMs distintas.")
    parser.add_argument("--benchmark", action="store_true")
    parser.add_argument("--soak", action="store_true", help="Repetir logística por 72.000 ticks.")
    parser.add_argument("--trace", action="store_true", help="Registrar o trajeto da obra em forest.csv.")
    parser.add_argument("--gradle", help="Gradle 9.8.0 local. O padrão usa o wrapper.")
    args = parser.parse_args()
    env = os.environ.copy()
    try:
        java = require_jdk25(env)
    except RuntimeError as exc:
        parser.error(str(exc))
    artifacts = [fetch(entry) for entry in json.loads((root / "tools/artifacts.json").read_text())]
    server, client, api, testapi, *loader = artifacts
    game = extract(server, ("META-INF/versions/", "META-INF/libraries/")) + loader
    modules = extract(api, ("META-INF/jars/",))
    env["ORG_GRADLE_PROJECT_vmServerClasspath"] = os.pathsep.join(map(str, [client] + game + modules + [testapi]))
    gradle = args.gradle or str(root / ("gradlew.bat" if os.name == "nt" else "gradlew"))
    subprocess.run([gradle, "--offline", "--max-workers", "3", "clean", "build", "gameTestJar", "benchJar"],
                   cwd=root, env=env, check=True)
    mod = root / f"build/libs/villagemind-{version}.jar"
    verify_package(mod)
    tests = [mod, api, testapi, root / f"build/verification/villagemind-gameTest-{version}.jar"]
    cp = os.pathsep.join(map(str, game))
    for number in range(args.repeat):
        folder = "live" if number == 0 else f"live-{number + 1}"
        launch(java, cp, folder, tests, "vmtests:real_tests_*", "write")
        launch(java, cp, folder, tests, "vmtests:real_tests_restart", "read")
    if args.benchmark:
        launch(java, cp, "traffic", tests, "vmtests:traffic_*", "traffic", True)
        bench = [api, testapi, root / f"build/verification/villagemind-bench-{version}.jar"]
        launch(java, cp, "baseline", bench, "vmbench:*", "bench", True)
        launch(java, cp, "withmod", bench + [mod], "vmbench:*", "bench", True)
    if args.soak:
        launch(java, cp, "soak", tests, "vmtests:traffic_*", "soak", True)
    if args.trace:
        launch(java, cp, "trace", tests, "vmtests:real_tests_forest_to_house", "trace")


if __name__ == "__main__":
    main()
