#!/usr/bin/env python3
"""Render a fixed set of pages with two builds of the transpiler and report what changed.

Exit status is 1 only when a page that rendered with the base build fails with the head build.
"""
import argparse
import base64
import difflib
import os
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
    """What getXMLSafeString does to rich text before the faculty profile base64-encodes it."""
    for raw, escaped in (("&", "&amp;"), ("<", "&lt;"), (">", "&gt;"), ('"', "&quot;"), ("'", "&apos;")):
        text = text.replace(raw, escaped)
    return text


def collect(corpus_dirs, scratch):
    """Return (name, path) pairs; a .richtext.html file becomes a page holding it as base64 Content."""
    pages = []
    for corpus in corpus_dirs:
        for folder, _, files in sorted(os.walk(corpus)):
            if os.path.basename(folder) == "expected":
                continue
            for name in sorted(files):
                source = os.path.join(folder, name)
                label = os.path.relpath(source, corpus)
                if name.endswith(".xml"):
                    pages.append((label, os.path.abspath(source)))
                elif name.endswith(".richtext.html"):
                    with open(source, encoding="utf-8") as handle:
                        encoded = base64.b64encode(xml_safe(handle.read()).encode("utf-8")).decode()
                    page = os.path.join(scratch, name + ".xml")
                    with open(page, "w", encoding="utf-8") as handle:
                        handle.write(f'<FlexBox><Content isBase64="true">{encoded}</Content></FlexBox>')
                    pages.append((label, page))
    return pages


def render(binary, components, page):
    try:
        done = subprocess.run(
            [binary, "--write-stdout", "-i", page, "-c", components, "-m", MENU],
            capture_output=True, timeout=120, cwd=os.path.dirname(binary))
    except subprocess.TimeoutExpired:
        return None, "timed out after 120 s"
    if done.returncode != 0:
        lines = done.stderr.decode("utf-8", "replace").strip().splitlines()
        reason = next((line for line in lines if "Exception" in line or "Error" in line), lines[-1] if lines else "")
        return None, f"exit {done.returncode}: {reason[:300]}"
    return done.stdout.decode("utf-8", "replace"), None


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--base-bin", required=True)
    parser.add_argument("--head-bin", required=True)
    parser.add_argument("--base-components", required=True)
    parser.add_argument("--head-components", required=True)
    parser.add_argument("--corpus", action="append", required=True)
    parser.add_argument("--summary", required=True)
    args = parser.parse_args()

    same, changed, broken, fixed, failing = [], [], [], [], []
    with tempfile.TemporaryDirectory() as scratch:
        pages = collect(args.corpus, scratch)
        for label, page in pages:
            before, before_error = render(os.path.abspath(args.base_bin), os.path.abspath(args.base_components), page)
            after, after_error = render(os.path.abspath(args.head_bin), os.path.abspath(args.head_components), page)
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
                    before.splitlines(), after.splitlines(), "before", "after", lineterm="", n=1))
                changed.append((label, diff))

    out = ["## Render diff", ""]
    if not pages:
        out.append("No pages were found to render.")
    elif not (changed or broken or fixed):
        out.append(f"All {len(same)} pages render the same HTML as on the base branch.")
    else:
        out.append(f"Rendered {len(pages)} pages with the base branch and with this PR: "
                   f"**{len(changed)} changed**, {len(same)} unchanged, {len(broken)} newly failing, {len(fixed)} newly rendering.")
        out.append("")
        out.append("Check that every change below is intended. Editors see these changes on their next publish.")
    for label, reason in broken:
        out += ["", f"### Fails with this PR: `{label}`", "", "```", reason, "```"]
    for label, reason in fixed:
        out += ["", f"### Renders with this PR, failed before: `{label}`", "", "```", reason, "```"]
    for label, diff in changed:
        added = sum(1 for line in diff if line.startswith("+") and not line.startswith("+++"))
        removed = sum(1 for line in diff if line.startswith("-") and not line.startswith("---"))
        out += ["", f"<details><summary><code>{label}</code>: {added} lines added, {removed} removed</summary>", "", "```diff"]
        out += [line[:400].replace("```", "` ` `") for line in diff[:DIFF_LINES_PER_PAGE]]
        if len(diff) > DIFF_LINES_PER_PAGE:
            out.append(f"... {len(diff) - DIFF_LINES_PER_PAGE} more lines")
        out += ["```", "", "</details>"]
    if failing:
        out += ["", f"{len(failing)} pages fail on both builds: " + ", ".join(f"`{label}`" for label, _ in failing) + "."]

    text = "\n".join(out)
    if len(text) > SUMMARY_LIMIT:
        text = text[:SUMMARY_LIMIT] + "\n\n... cut short; see the workflow run for the rest.\n"
    with open(args.summary, "w", encoding="utf-8") as handle:
        handle.write(text + "\n")
    print(text)
    return 1 if broken else 0


if __name__ == "__main__":
    sys.exit(main())
