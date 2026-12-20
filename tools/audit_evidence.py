"""Valida dados de evidência já arquivados. Não executa o Minecraft."""
import csv
from pathlib import Path
from xml.etree import ElementTree

def require(condition, message):
    if not condition:
        raise ValueError(message)

def game_cases(report):
    root = ElementTree.parse(report).getroot()
    cases = root.findall(".//testcase")
    names = [case.get("name") for case in cases]
    require(all(names) and len(names) == len(set(names)), f"{report.name}: nomes ausentes ou repetidos")
    require(bool(names) and not any(case.find(tag) is not None for case in cases
                                    for tag in ("failure", "error", "skipped")),
            f"{report.name}: falha, erro, teste ignorado ou relatório vazio")
    return set(names)

def check_deliveries(path, duration):
    with path.open(newline="") as source:
        rows = list(csv.DictReader(source))
    require([int(row["tick"]) for row in rows] == list(range(0, duration + 1, 250)),
            f"Amostras incompletas de {path.name}")
    for row in rows:
        sent, returned, done, failed, active, total = (
            int(row[key]) for key in
            ("sent", "returned", "successful", "aborted", "active", "inventory_total")
        )
        require(sent == done + failed + active and returned == 64 * done
                and failed == 0 and total == 640,
                f"Carga: balanço inválido no tick {row['tick']}")
    return rows


def audit_suites(root, expected_tests):
    suites = [game_cases(root / f"write-{i}.xml") for i in range(1, 4)]
    require(all(suite == suites[0] and len(suite) == expected_tests for suite in suites),
            f"Esperados os mesmos {expected_tests} casos nas três rodadas")
    require(all(len(game_cases(root / f"read-{i}.xml")) == 1 for i in range(1, 4)),
            "Esperado um teste de leitura por rodada")


def audit(root, expected_tests=60, *, legacy=True):
    audit_suites(root, expected_tests)
    with (root / "forest.csv").open(newline="") as source:
        forest = list(csv.DictReader(source))
    require(bool(forest), "Trajetória vazia")
    for tick, row in enumerate(forest):
        trees = int(row["trees"], 16).bit_count()
        house = int(row["house"], 16).bit_count()
        logs, planks, damage = map(int, (row["logs"], row["planks"], row["axe_damage"]))
        require(int(row["tick"]) == tick and damage + trees == 12 and
                0 <= 4 * (trees + logs) + planks + house <= 48,
                f"Trajetória: inconsistência no tick {tick}")
    last = forest[-1]
    require(int(last["house"], 16).bit_count() == 48 and last["stage"] == "Fim"
            and not any(int(last[key]) for key in ("logs", "planks", "trees")),
            "Etapa final incompleta")
    if legacy:
        samples = check_deliveries(root / "soak-traffic.csv", 72000)
        require(samples[-1]["successful"] == "18779" and len(forest) == 1726,
                "Estatísticas finais diferentes da entrega 0.6.0")
    else:
        samples = check_deliveries(root / "traffic.csv", 6000)
        samples += check_deliveries(root / "soak-traffic.csv", 72000)
        for scenario in ("trace", "traffic", "baseline", "withmod", "soak"):
            require(len(game_cases(root / f"{scenario}.xml")) == 1, f"Relatório inválido de {scenario}")
        for scenario in ("baseline", "withmod"):
            with (root / f"{scenario}.csv").open(newline="") as source:
                rows = list(csv.DictReader(source))
            require([int(r["agents"]) for r in rows] == [10, 50, 100, 200] and
                    all(r["agents"] == r["alive"] and int(r["samples"]) == 1000 and
                        int(r["entity_ticks"]) >= 990 * int(r["agents"]) for r in rows),
                    f"Populações incompletas em {scenario}")
    return len(forest), len(samples)


if __name__ == "__main__":
    archive = Path(__file__).resolve().parents[1] / "docs/evidencias"
    for version, count in [("0.6.0", 60), ("0.6.1", 68)]:
        forest, samples = audit(archive / version, count, legacy=version == "0.6.0")
        print(f"{version} · {3 * count} casos em três rodadas e 3 leituras, {forest} ticks de obra,"
              f" {samples} amostras de carga coerentes.")
    audit_suites(archive / "0.7.0", 72)
    print("0.7.0 · 72 casos em três rodadas e 3 leituras.")
    print("A auditoria verifica registros arquivados sem iniciar o jogo.")
