import shutil
import tempfile
import unittest
from pathlib import Path

from audit_evidence import audit, game_cases


class EvidenceAuditTests(unittest.TestCase):
    root = Path(__file__).resolve().parents[1] / "docs/evidencias/0.6.0"

    def test_archive(self):
        self.assertEqual(audit(self.root), (1726, 289))

    def test_skipped_case_does_not_pass(self):
        with tempfile.TemporaryDirectory() as path:
            report = Path(path) / "cases.xml"
            report.write_text('<testsuite><testcase name="case"><skipped/></testcase></testsuite>')
            with self.assertRaisesRegex(ValueError, "ignorado"):
                game_cases(report)

    def test_inflated_stock_does_not_pass(self):
        with tempfile.TemporaryDirectory() as path:
            directory = Path(path)
            for name in ("forest.csv", "soak-traffic.csv",
                         *(f"{p}-{n}.xml" for p in ("write", "read") for n in range(1, 4))):
                shutil.copy(self.root / name, directory / name)
            report = directory / "soak-traffic.csv"
            report.write_text(report.read_text().replace(",640,", ",641,", 1))
            with self.assertRaisesRegex(ValueError, "balanço inválido"):
                audit(directory)

    def test_current_archive(self):
        ticks, samples = audit(self.root.parent / "0.6.1", 68, legacy=False)
        self.assertGreater(ticks, 48)
        self.assertEqual(samples, 25 + 289)

    def test_missing_population(self):
        with tempfile.TemporaryDirectory() as path:
            directory = Path(path) / "reports"
            shutil.copytree(self.root.parent / "0.6.1", directory)
            report = directory / "withmod.csv"
            report.write_text("\n".join(report.read_text().splitlines()[:-1]))
            with self.assertRaisesRegex(ValueError, "Populações incompletas"):
                audit(directory, 68, legacy=False)
