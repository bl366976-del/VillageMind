"""Run Gradle and Fabric GameTests against pinned binaries. Requires Python >=3.11 and JDK 25."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import urllib.request
import xml.etree.ElementTree as ET
import zipfile

root = Path(__file__).resolve().parents[1]
cache = root / ".verification"
deps = cache / "deps"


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
                with src.open(name) as inp, dest.open("wb") as out:
                    shutil.copyfileobj(inp, out)
                files.append(dest)
    return sorted(files)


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
    if len(tests) != (36 if phase == "write" else 1) or any(len(t) for t in tests):
        raise RuntimeError("Relatório ausente ou incompleto: " + str(report))
    print(folder, phase, len(tests), "OK", flush=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--benchmark", action="store_true")
    parser.add_argument("--soak", action="store_true", help="Repetir logística por 72.000 ticks.")
    parser.add_argument("--gradle", help="Gradle 9.8.0 local. O padrão usa o wrapper.")
    args = parser.parse_args()
    artifacts = [fetch(entry) for entry in json.loads((root / "tools/artifacts.json").read_text())]
    server, api, testapi, *loader = artifacts
    game = extract(server, ("META-INF/versions/", "META-INF/libraries/")) + loader
    modules = extract(api, ("META-INF/jars/",))
    env = os.environ.copy()
    env["ORG_GRADLE_PROJECT_vmServerClasspath"] = os.pathsep.join(map(str, game + modules + [testapi]))
    gradle = args.gradle or str(root / ("gradlew.bat" if os.name == "nt" else "gradlew"))
    subprocess.run([gradle, "--offline", "--max-workers", "3", "clean", "build", "gameTestJar", "benchJar"],
                   cwd=root, env=env, check=True)
    mod = root / "build/libs/villagemind-0.4.0.jar"
    tests = [mod, api, testapi, root / "build/verification/villagemind-gameTest-0.4.0.jar"]
    cp = os.pathsep.join(map(str, game))
    java = str(Path(env["JAVA_HOME"]) / "bin" / ("java.exe" if os.name == "nt" else "java")) if env.get("JAVA_HOME") else "java"
    launch(java, cp, "live", tests, "vmtests:real_tests_*", "write")
    launch(java, cp, "live", tests, "vmtests:real_tests_restart", "read")
    if args.benchmark:
        launch(java, cp, "traffic", tests, "vmtests:traffic_*", "traffic", True)
        bench = [api, testapi, root / "build/verification/villagemind-bench-0.4.0.jar"]
        launch(java, cp, "baseline", bench, "vmbench:*", "bench", True)
        launch(java, cp, "withmod", bench + [mod], "vmbench:*", "bench", True)
    if args.soak:
        launch(java, cp, "soak", tests, "vmtests:traffic_*", "soak", True)


if __name__ == "__main__":
    main()
