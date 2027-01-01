
#!/usr/bin/env python3
"""Run Nu HTML Checker and compare fixture errors against a baseline."""

import argparse
import json
import re
import subprocess
import sys
from collections import Counter
from pathlib import Path
from urllib.parse import unquote, urlparse
from urllib.request import url2pathname

EXPECTED_VERSION = "26.12.22 (f695b15)"


def fixture_from_url(url, html_dir):
    """Convert a checker file URL into a fixture-relative path."""
    parsed = urlparse(url)
    raw_path = url2pathname(unquote(parsed.path))

    # Windows file URIs commonly start with /C:/...
    if re.match(r"^/[A-Za-z]:", raw_path):
        raw_path = raw_path[1:]

    path = Path(raw_path).resolve()
    return path.relative_to(html_dir).as_posix()


def collect_errors(messages, html_dir):
    """Count errors by fixture and message, ignoring line numbers."""
    counts = Counter()

    for message in messages:
        if message.get("type") != "error":
            continue

        fixture = fixture_from_url(message["url"], html_dir)
        counts[(fixture, message["message"])] += 1

    return counts


def run_checker(jar, html_dir):
    """Run the pinned Nu HTML Checker against all exported HTML files."""
    files = sorted(path.resolve() for path in html_dir.rglob("*.html"))

    if not files:
        raise RuntimeError(f"No HTML files found in {html_dir}")

    result = subprocess.run(
        [
            "java",
            "-jar",
            str(jar),
            "--format",
            "json",
            "--errors-only",
            *(str(path) for path in files),
        ],
        capture_output=True,
        check=False,
    )

    output = result.stdout if result.stdout.strip() else result.stderr

    try:
        report = json.loads(output.decode("utf-8"))
    except (UnicodeDecodeError, json.JSONDecodeError) as error:
        detail = result.stderr.decode("utf-8", "replace")[-2000:]
        raise RuntimeError(
            f"Could not parse Nu Checker output: {error}\n{detail}"
        ) from error

    version = report.get("version")

    if version != EXPECTED_VERSION:
        raise RuntimeError(
            f"Unexpected Nu Checker version: {version!r}; "
            f"expected {EXPECTED_VERSION!r}"
        )

    return collect_errors(report.get("messages", []), html_dir)


def write_baseline(path, counts):
    """Write the current validation errors as a JSON baseline."""
    entries = [
        {
            "fixture": fixture,
            "message": message,
            "count": count,
        }
        for (fixture, message), count in sorted(counts.items())
    ]

    data = {
        "schema_version": 1,
        "checker_version": EXPECTED_VERSION,
        "errors": entries,
    }

    path.parent.mkdir(parents=True, exist_ok=True)

    path.write_text(
        json.dumps(data, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8",
    )


def read_baseline(path):
    """Read and validate the committed baseline."""
    data = json.loads(path.read_text(encoding="utf-8"))

    if data.get("schema_version") != 1:
        raise RuntimeError("Unsupported baseline schema version")

    if data.get("checker_version") != EXPECTED_VERSION:
        raise RuntimeError(
            "Baseline checker version does not match pinned version"
        )

    return Counter(
        {
            (entry["fixture"], entry["message"]): entry["count"]
            for entry in data["errors"]
        }
    )


def new_errors(current, baseline):
    """Return only errors whose counts exceed the committed baseline."""
    return [
        (key, count - baseline[key])
        for key, count in current.items()
        if count > baseline[key]
    ]


def main():
    parser = argparse.ArgumentParser(
        description="Check rendered HTML against a committed error baseline."
    )
    parser.add_argument("--jar", required=True, type=Path)
    parser.add_argument("--html-dir", required=True, type=Path)
    parser.add_argument("--baseline", required=True, type=Path)
    parser.add_argument("--write-baseline", action="store_true")
    args = parser.parse_args()

    html_dir = args.html_dir.resolve()
    counts = run_checker(args.jar.resolve(), html_dir)

    total = sum(counts.values())
    fixture_count = len(list(html_dir.rglob("*.html")))

    print(f"Nu HTML Checker: {EXPECTED_VERSION}")
    print(f"Fixtures checked: {fixture_count}")
    print(f"Current errors: {total}")
    print(f"Distinct fixture/error pairs: {len(counts)}")

    if args.write_baseline:
        write_baseline(args.baseline, counts)
        print(f"Baseline written: {args.baseline}")
        return 0

    baseline = read_baseline(args.baseline)
    added_errors = new_errors(counts, baseline)

    if added_errors:
        print("\nNew HTML validation errors:")

        for (fixture, message), added in sorted(added_errors):
            print(f"\n{fixture} (+{added})")
            print(f"  {message}")

        return 1

    print(f"Baseline errors tolerated: {total}")
    print("No new HTML validation errors.")

    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except (OSError, ValueError, RuntimeError) as error:
        print(f"HTML check failed: {error}", file=sys.stderr)
        sys.exit(2)
