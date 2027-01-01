#!/usr/bin/env python3
"""Render fixtures with two builds, report differences, and optionally export head HTML.

Exit status is 1 only when a page that rendered with the base build fails with the head build.
"""

import argparse
import base64
import difflib
import os
import re
import shutil
import subprocess
import sys
import tempfile

MENU = base64.b64encode(
    b'[{"Institute": {"link": "#", "hidden": "False", "sub_menu": [{"Newsroom": {"link": "/newsroom.html"}}]}},'
    b' {"Academics": {"link": "/academics.html", "hidden": "False"}}]'
).decode()
DIFF_LINES_PER_PAGE = 40
SUMMARY_LIMIT = 55000


def xml_safe(text):
    """Escape rich text before placing it in an XML Content element."""
    for raw, escaped in (
        ("&", "&amp;"),
        ("<", "&lt;"),
        (">", "&gt;"),
        ('"', "&quot;"),
        ("'", "&apos;"),
    ):
        text = text.replace(raw, escaped)
    return text


def collect(corpus_dirs, scratch):
    """Return uniquely labelled fixture pages."""
    pages = []

    for corpus in corpus_dirs:
        corpus_name = os.path.basename(os.path.normpath(corpus))

        for folder, _, files in sorted(os.walk(corpus)):
            if os.path.basename(folder) == "expected":
                continue

            for name in sorted(files):
                source = os.path.join(folder, name)
                relative = os.path.relpath(source, corpus)
                label = os.path.join(corpus_name, relative).replace("\\", "/")

                if name.endswith(".xml"):
                    pages.append((label, os.path.abspath(source)))

                elif name.endswith(".richtext.html"):
                    with open(source, encoding="utf-8") as handle:
                        encoded = base64.b64encode(
                            xml_safe(handle.read()).encode("utf-8")
                        ).decode()

                    page = os.path.join(
                        scratch, label.replace("/", "__") + ".xml"
                    )
                    with open(page, "w", encoding="utf-8") as handle:
                        handle.write(
                            f'<FlexBox><Content isBase64="true">'
                            f'{encoded}</Content></FlexBox>'
                        )

                    pages.append((label, page))

    return pages


def render(binary, components, page, java_classpath=None, main_class="transpiler.Main"):
    """Render a fixture using either the packaged launcher or Java directly."""
    if java_classpath:
        command = [
            "java",
            "-cp",
            java_classpath,
            main_class,
        ]
        working_directory = None
    else:
        command = [binary]
        working_directory = os.path.dirname(binary)

    command += [
        "--write-stdout",
        "-i", page,
        "-c", components,
        "-m", MENU,
    ]

    try:
        done = subprocess.run(
            command,
            capture_output=True,
            timeout=120,
            cwd=working_directory,
        )
    except subprocess.TimeoutExpired:
        return None, "timed out after 120 s"

    if done.returncode != 0:
        lines = done.stderr.decode("utf-8", "replace").strip().splitlines()
        reason = next(
            (
                line for line in lines
                if "Exception" in line or "Error" in line
            ),
            lines[-1] if lines else "",
        )
        return None, f"exit {done.returncode}: {reason[:300]}"

    return done.stdout.decode("utf-8", "replace"), None


def full_html_document(fragment):
    """Wrap rendered fragments in a minimal HTML document for validation."""
    if re.search(r"<!doctype\s+html|<html(?:\s|>)", fragment, re.IGNORECASE):
        return fragment

    return (
        '<!doctype html>\n'
        '<html lang="en">\n'
        '<head>\n'
        '  <meta charset="utf-8">\n'
        '  <title>Fixture validation</title>\n'
        '</head>\n'
        '<body>\n'
        f'{fragment}\n'
        '</body>\n'
        '</html>\n'
    )


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--base-bin")
    parser.add_argument("--base-java-classpath")
    parser.add_argument("--head-bin")
    parser.add_argument("--head-java-classpath")
    parser.add_argument("--head-main-class", default="transpiler.Main")
    parser.add_argument("--base-components", required=True)
    parser.add_argument("--head-components", required=True)
    parser.add_argument("--corpus", action="append", required=True)
    parser.add_argument("--summary", required=True)
    parser.add_argument("--head-html-dir")
    args = parser.parse_args()

    if not args.base_bin and not args.base_java_classpath:
        parser.error("provide either --base-bin or --base-java-classpath")

    if args.base_bin and args.base_java_classpath:
        parser.error("use only one of --base-bin and --base-java-classpath")

    if not args.head_bin and not args.head_java_classpath:
        parser.error("provide either --head-bin or --head-java-classpath")

    if args.head_bin and args.head_java_classpath:
        parser.error("use only one of --head-bin and --head-java-classpath")

    same, changed, broken, fixed, failing = [], [], [], [], []

    if args.head_html_dir:
        if os.path.isdir(args.head_html_dir):
            shutil.rmtree(args.head_html_dir)
        os.makedirs(args.head_html_dir, exist_ok=True)

    with tempfile.TemporaryDirectory() as scratch:
        pages = collect(args.corpus, scratch)

        for label, page in pages:
            before, before_error = render(
                os.path.abspath(args.base_bin) if args.base_bin else None,
                os.path.abspath(args.base_components),
                page,
                java_classpath=(
                    args.base_java_classpath
                    if args.base_java_classpath else None
                ),
            )

            after, after_error = render(
                os.path.abspath(args.head_bin) if args.head_bin else None,
                os.path.abspath(args.head_components),
                page,
                java_classpath=(
                    args.head_java_classpath
                    if args.head_java_classpath else None
                ),
                main_class=args.head_main_class,
            )

            if after is not None and args.head_html_dir:
                output = os.path.join(
                    args.head_html_dir, *label.split("/")
                ) + ".html"
                os.makedirs(os.path.dirname(output), exist_ok=True)

                with open(output, "w", encoding="utf-8", newline="\n") as handle:
                    handle.write(full_html_document(after))

            if before is None and after is None:
                failing.append((label, after_error))
            elif after is None:
                broken.append((label, after_error))
            elif before is None:
                fixed.append((label, before_error))
            elif before == after:
                same.append(label)
            else:
                diff = list(difflib.unified_diff(
                    before.splitlines(),
                    after.splitlines(),
                    "before",
                    "after",
                    lineterm="",
                    n=1,
                ))
                changed.append((label, diff))

    out = ["## Render diff", ""]

    if not pages:
        out.append("No pages were found to render.")
    elif not (changed or broken or fixed):
        out.append(
            f"All {len(same)} pages render the same HTML as on the base branch."
        )
    else:
        out.append(
            f"Rendered {len(pages)} pages with the base branch and with this PR: "
            f"**{len(changed)} changed**, {len(same)} unchanged, "
            f"{len(broken)} newly failing, {len(fixed)} newly rendering."
        )
        out += [
            "",
            "Check that every change below is intended. "
            "Editors see these changes on their next publish.",
        ]

    for label, reason in broken:
        out += [
            "",
            f"### Fails with this PR: `{label}`",
            "",
            "```",
            reason,
            "```",
        ]

    for label, reason in fixed:
        out += [
            "",
            f"### Renders with this PR, failed before: `{label}`",
            "",
            "```",
            reason,
            "```",
        ]

    for label, diff in changed:
        added = sum(
            1 for line in diff
            if line.startswith("+") and not line.startswith("+++")
        )
        removed = sum(
            1 for line in diff
            if line.startswith("-") and not line.startswith("---")
        )

        out += [
            "",
            f"<details><summary><code>{label}</code>: "
            f"{added} lines added, {removed} removed</summary>",
            "",
            "```diff",
        ]
        out += [
            line[:400].replace("```", "` ` `")
            for line in diff[:DIFF_LINES_PER_PAGE]
        ]

        if len(diff) > DIFF_LINES_PER_PAGE:
            out.append(f"... {len(diff) - DIFF_LINES_PER_PAGE} more lines")

        out += ["```", "", "</details>"]

    if failing:
        out += [
            "",
            f"{len(failing)} pages fail on both builds: "
            + ", ".join(f"`{label}`" for label, _ in failing)
            + ".",
        ]

    text = "\n".join(out)

    if len(text) > SUMMARY_LIMIT:
        text = (
            text[:SUMMARY_LIMIT]
            + "\n\n... cut short; see the workflow run for the rest.\n"
        )

    os.makedirs(os.path.dirname(os.path.abspath(args.summary)), exist_ok=True)

    with open(args.summary, "w", encoding="utf-8") as handle:
        handle.write(text + "\n")

    print(text)
    return 1 if broken else 0


if __name__ == "__main__":
    sys.exit(main())
