
#!/usr/bin/env python3
"""Unit tests for the Nu HTML Checker integration."""

import json
import sys
import tempfile
import unittest
from collections import Counter
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from html_check import (
    EXPECTED_VERSION,
    collect_errors,
    fixture_from_url,
    new_errors,
    read_baseline,
    write_baseline,
)


class HtmlCheckTests(unittest.TestCase):
    def test_fixture_url_maps_to_relative_path(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory).resolve()
            fixture = root / "nested" / "page.html"
            fixture.parent.mkdir()
            fixture.touch()

            self.assertEqual(
                fixture_from_url(fixture.as_uri(), root),
                "nested/page.html",
            )

    def test_collect_errors_ignores_non_errors_and_counts_duplicates(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory).resolve()
            fixture = root / "page.html"
            fixture.touch()

            messages = [
                {
                    "type": "error",
                    "url": fixture.as_uri(),
                    "message": "Invalid HTML",
                },
                {
                    "type": "error",
                    "url": fixture.as_uri(),
                    "message": "Invalid HTML",
                },
                {
                    "type": "info",
                    "url": fixture.as_uri(),
                    "message": "Info",
                },
            ]

            self.assertEqual(
                collect_errors(messages, root),
                Counter({("page.html", "Invalid HTML"): 2}),
            )

    def test_existing_baseline_errors_pass(self):
        baseline = Counter({("page.html", "Invalid HTML"): 2})
        current = Counter({("page.html", "Invalid HTML"): 2})

        self.assertEqual(new_errors(current, baseline), [])

    def test_reduced_errors_pass(self):
        baseline = Counter({("page.html", "Invalid HTML"): 2})
        current = Counter({("page.html", "Invalid HTML"): 1})

        self.assertEqual(new_errors(current, baseline), [])

    def test_new_error_fails(self):
        baseline = Counter()
        current = Counter({("page.html", "New error"): 1})

        self.assertEqual(
            new_errors(current, baseline),
            [(("page.html", "New error"), 1)],
        )

    def test_increased_existing_error_count_fails(self):
        baseline = Counter({("page.html", "Invalid HTML"): 2})
        current = Counter({("page.html", "Invalid HTML"): 3})

        self.assertEqual(
            new_errors(current, baseline),
            [(("page.html", "Invalid HTML"), 1)],
        )

    def test_baseline_round_trip(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "baseline.json"
            counts = Counter(
                {
                    ("page.html", "Invalid HTML"): 2,
                    ("other.html", "Missing title"): 1,
                }
            )

            write_baseline(path, counts)

            self.assertEqual(read_baseline(path), counts)

    def test_wrong_checker_version_is_rejected(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "baseline.json"
            path.write_text(
                json.dumps(
                    {
                        "schema_version": 1,
                        "checker_version": "wrong",
                        "errors": [],
                    }
                ),
                encoding="utf-8",
            )

            with self.assertRaisesRegex(RuntimeError, "version"):
                read_baseline(path)

    def test_wrong_schema_version_is_rejected(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "baseline.json"
            path.write_text(
                json.dumps(
                    {
                        "schema_version": 2,
                        "checker_version": EXPECTED_VERSION,
                        "errors": [],
                    }
                ),
                encoding="utf-8",
            )

            with self.assertRaisesRegex(RuntimeError, "schema"):
                read_baseline(path)


if __name__ == "__main__":
    unittest.main()
