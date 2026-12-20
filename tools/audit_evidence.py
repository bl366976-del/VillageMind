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

def audit(root):
    suites = [game_cases(root / f"write-{i}.xml") for i in range(1, 4)]
    require(all(suite == suites[0] and len(suite) == 60 for suite in suites),
            "Esperados os mesmos 60 casos nas três rodadas")
    require(all(len(game_cases(root / f"read-{i}.xml")) == 1 for i in range(1, 4)),
            "Esperado um teste de leitura por rodada")
    with (root / "forest.csv").open(newline="") as source:
        forest = list(csv.DictReader(source))
    require(len(forest) == 1726, "Trajetória incompleta")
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
    with (root / "soak-traffic.csv").open(newline="") as source:
        soak = list(csv.DictReader(source))
    require(bool(soak), "Nenhuma amostra de carga")
    for row in soak:
        s, r, n, f, a, total = map(int, (row[k] for k in
            ("sent", "returned", "successful", "aborted", "active", "inventory_total")))
        require(s == n + f + a and r == 64 * n and f == 0 and total == 640,
                f"Carga: balanço inválido no tick {row['tick']}")
    require(soak[-1]["tick"] == "72000" and soak[-1]["successful"] == "18779",
            "Estatísticas finais diferentes da entrega 0.6.0")
    return len(forest), len(soak)

if __name__ == "__main__":
    root = Path(__file__).resolve().parents[1] / "docs/evidencias/0.6.0"
    forest, soak = audit(root)
    print(f"Evidência arquivada: 180 casos de servidor e 3 leituras, {forest} ticks de obra,"
          f" {soak} amostras de carga coerentes. Nenhum jogo foi iniciado por esta auditoria.")
