<div align="center">

# Chakra Core

The Scala transpiler that turns Chakra page XML into the static HTML of [iitr.ac.in](https://www.iitr.ac.in).

[![Licence: Apache-2.0](https://img.shields.io/badge/licence-Apache--2.0-blue)](LICENSE)
[![core-quality](https://github.com/IMGIITRoorkee/chakra-core/actions/workflows/core-quality.yml/badge.svg?branch=staging)](https://github.com/IMGIITRoorkee/chakra-core/actions/workflows/core-quality.yml?query=branch%3Astaging)
[![MergeFest 2026: taking part](https://img.shields.io/badge/MergeFest%202026-taking%20part-orange)](CONTRIBUTING.md)

</div>

## What this is

Chakra is the content management system behind the IIT Roorkee website. Editors build a page out of fixed UI components, the backend stores that page as an XML tree, and this repo turns the XML into the static HTML that is published.
It has two parts: the transpiler, a Scala program with one class per component, and `app.py`, a small Flask service the backend calls to run it for previews and publishing.
Pages link the CSS and JavaScript of the component library, so the transpiler only writes markup.

```mermaid
flowchart LR
    frontend["chakra-frontend<br/>Next.js editor"] -->|page tree| backend["chakra-backend<br/>Django API"]
    backend -->|page XML| core["chakra-core<br/>Scala transpiler"]
    core -->|static HTML| site["iitr.ac.in<br/>published pages"]
    library["chakra-library<br/>CSS, JS, header, footer"] -.->|loaded by| site
    docker["chakra-docker<br/>runs the stack"] -.-> frontend & backend & core

    classDef current fill:#f59e0b,stroke:#b45309,stroke-width:3px,color:#1f2937
    class core current
```

## Features

The transpiler reads one XML page and writes one HTML page. Every tag below is handled in [`XMLTree.scala`](src/main/scala/transpiler/format/XMLTree.scala); any other tag stops the transpile with an error.

| Group | Components |
| --- | --- |
| Page | `HTML`, `Head`, `Meta`, `Body`, `Header`, `Footer`, `Menu`, `MenuItem`, `Breadcrumb`, `TitleBox`, `TitleBar` |
| Layout | `FullWidthContainer`, `HalfWidthContainer`, `FirstContainer`, `SecondContainer`, `SixtyFortyContainer`, `FortySixtyContainer`, `EightyTwentyContainer`, `TwentyEightyContainer`, `FlexBox`, `TabContainer`, `Tab`, `Content` |
| Cards | `Info`, `StatsCard`, `ImageCard`, `DescriptionCard`, `DescriptionCardContainer`, `SpotlightCard`, `CompleteInfoCard`, `FacultyCard`, `FacultyProfCard`, `QuoteCard`, `ContactCard`, `IconCard`, `TextCard`, `ImageDescCard`, `NumberedCard`, `NumberedCardContainer` |
| Text | `TypographyText`, `TypographyLink`, `IconTypography`, `Description` |
| Links | `Button`, `TextLink`, `ArrowLink`, `MultiButton`, `FloatingButton` |
| Lists | `BasicList`, `BlueBasicList`, `BulletedList`, `NumberedList`, `PublicationList`, `ListItem`, `PublicationListItem`, `NoticeItem`, `EventItem` |
| Tables | `Table`, `TableRow`, `TableHeadCell`, `TableValueCell` |
| Media | `Image`, `FluidImage`, `Icon`, `SocialIcon`, `SocialIconContainer`, `Carousel`, `Gallery`, `Slider`, `Iframe`, `NormalAccordion`, `ImageAccordion`, `Item`, `ProfilePlaceholder` |
| Live data | `FacultyList`, `FacultyProfile`, `StudentList`, `AlumniList`, `NoticeList` |

Other behaviour:

- **Live data at publish time.** The live data components fetch from Channel i (Omniport) while the page is transpiled, so a republish picks up current faculty, student, alumni and notice data.
- **Rich text.** A `Content` with `isBase64="true"` carries pasted rich text. It is decoded and cleaned with the OWASP HTML sanitizer, keeping formatting, tables, images and links.
- **Headings.** `TypographyText` with a `section-heading` style is written as `h2`, and a `sub-heading` style as `h3`.
- **Page language.** `<HTML lang="...">` wins; otherwise pages under an `XML/Hindi/` folder get `lang="hi"` and all others `lang="en"`.
- **PDF embeds.** An `Iframe` whose `src` ends in `.pdf` also gets an "Open PDF" link, which the library shows on small screens.
- **Fails loudly.** A page that renders nothing, a component with too few children, or an unknown tag ends the transpile with an error, so a publish never writes a blank file. The error is one line that says where in the page it is, for example `HTML > Body > FlexBox[2] > TypographyText[2] ("Admissions 2027"): Invalid typography type found - intro`.

### Library asset URLs

Pages link the component library's CSS and JS at `css_host` and `js_host` from `components.json`. Every page links the same URL for a file, so browsers and CDNs keep one cached copy for the whole site.

Set `LibraryConfig.asset_version` (for example the chakra-library commit, `git rev-parse --short HEAD`) to add `?v=<asset_version>` to those URLs. Pages published after the change ask for the new files even when an old copy is still cached. Leave it empty for plain URLs. Pages carry the version they were published with, so a long `immutable` cache on the library is only safe if every page is republished when the version changes.

### Student List

`<StudentList branch="..." year="..." program="..."/>` renders a table of the students Channel i returns from `student_list/`.

| Attribute | Required | Meaning |
| --- | --- | --- |
| `branch` | yes | Channel i branch name, sent as `branch_name`. It must match Channel i exactly, so it cannot be used to rename a department. |
| `year` | no | Year of study, sent as `year`. |
| `program` | no | Text shown in the PROGRAM column. Blank or missing shows `branch`. Set it when the Channel i branch name is out of date, for example after a department is renamed. |

### Faculty List

`<FacultyList department_code="..."/>` renders the faculty cards Channel i returns from `faculty_list/`, one section per group, in the order below.

| Attribute | Default | Section |
| --- | --- | --- |
| `show_active_faculty` | `true` | Current faculty, without a heading |
| `show_retired_faculty` | `true` | Retired Faculty |
| `show_ex_faculty` | `false` | Ex Faculty |
| `show_adjunct_faculty` | `false` | Adjunct Faculty |
| `show_visiting_faculty` | `false` | Visiting Faculty |
| `show_professor_of_practice` | `false` | Professor Of Practice |

To place other content between two sections, use two lists around it: the first with only the current faculty, the second with `show_active_faculty="false"`.

Set `show_description="false"` to leave the research-interest description off every card in the list. The READ MORE link stays. It defaults to `true`.

In the location row, `IIT Roorkee` is joined with a non-breaking space so the card never wraps between the two words.

## Quick start

To run the whole CMS (editor, backend, transpiler and library) on your machine, follow the [chakra-docker setup guide](https://github.com/IMGIITRoorkee/chakra-docker#readme).

For work on this repo alone you need JDK 11 and sbt (CI uses Temurin 11 and the sbt version in [`project/build.properties`](project/build.properties)), plus Python 3.12 for `app.py`.

```sh
git clone https://github.com/IMGIITRoorkee/chakra-core.git
cd chakra-core

sbt -batch test        # compile and run the Scala tests
./pack.sh              # build the transpiler into target/universal/chakra-core-0.2.0-SNAPSHOT/
```

Transpile one page to stdout with the packaged build:

```sh
MENU=$(printf '[{"Home": {"link": "/", "hidden": "False"}}]' | base64)
target/universal/chakra-core-0.2.0-SNAPSHOT/bin/chakra-core --write-stdout \
  -i src/test/resources/render-diff/XML/page.xml -c components.json -m "$MENU"
```

Run the Flask service the backend calls:

```sh
python3 -m venv .venv && . .venv/bin/activate
pip install -r requirements.txt
cp stencil.env .env    # then fill in SECRET_FLASK and CODEBASE_PATH
flask run --port 5000
```

The first `sbt` run downloads Scala and the dependencies, which takes a few minutes.

### Transpiler startup

The launcher reads the JVM options in [application.ini](src/universal/conf/application.ini) on each run.
`./pack.sh` renders a sample page to build a JDK 11 AppCDS class archive in the unpacked distribution's
`lib/chakra-core.jsa`. It checks that the JVM loads `transpiler.Main` from the archive and that the HTML
matches a render with sharing disabled. Run `./pack.sh` in the deployment location after changing the
JDK, jars or install path. The launcher can still run without the archive, including from a plain `sbt dist` zip.

To compare two checkouts, run `./pack.sh` in each with the same JDK. From the new checkout, run the
following with the base checkout at `../chakra-base`. It reports median wall time over ten fresh JVMs
per build for each English and Hindi fixture and checks every output byte.

```sh
bin=target/universal/chakra-core-0.2.0-SNAPSHOT/bin/chakra-core
python3 scripts/benchmark_startup.py "../chakra-base/$bin" "$bin"
```

## Project structure

| Path | What it holds |
| --- | --- |
| [`src/main/scala/transpiler/Main.scala`](src/main/scala/transpiler/Main.scala) | Command line entry point: parses the options, transpiles one page, writes the HTML |
| [`src/main/scala/transpiler/format/XMLTree.scala`](src/main/scala/transpiler/format/XMLTree.scala) | Reads the XML and maps every tag to its component class |
| [`src/main/scala/transpiler/format/specs/`](src/main/scala/transpiler/format/specs) | Component classes: attributes, children and the `parseNode` of each tag |
| [`src/main/scala/transpiler/format/specs/dynamicComponents/`](src/main/scala/transpiler/format/specs/dynamicComponents) | Components that fetch live data: faculty, students, alumni, notices, menu |
| [`src/main/scala/transpiler/format/types/`](src/main/scala/transpiler/format/types) | Renderers that write the HTML of each component |
| [`src/main/scala/transpiler/format/utils/`](src/main/scala/transpiler/format/utils) | Output writer, `components.json` reader, HTML escaping and API helpers |
| [`src/test/scala/transpiler/`](src/test/scala/transpiler) | ScalaTest suites |
| [`src/test/resources/`](src/test/resources) | Fixture pages and the expected HTML for the golden tests and the render diff |
| [`components.json`](components.json) | CSS classes, JS files and library URLs for every component |
| [`app.py`](app.py), [`test_app.py`](test_app.py) | Flask service that runs the packaged transpiler, and its tests |
| [`build.sbt`](build.sbt), [`project/`](project) | sbt build and dependencies |
| [`pack.sh`](pack.sh) | Builds and unzips the runnable transpiler into `target/universal/` |
| [`.github/workflows/`](.github/workflows), [`.github/scripts/`](.github/scripts) | CI jobs and the scripts they run |

## Development

CI runs these on every pull request ([`core-quality.yml`](.github/workflows/core-quality.yml)). Run them before you push:

```sh
sbt -batch test
pip install -r requirements.txt
python -m unittest -v
git ls-files -z '*.scala' '*.sbt' '*.py' '*.sh' | xargs -0 python3 .github/scripts/comment_lint.py
```

The same workflow also runs:

- **Backend contract:** `./pack.sh`, then `python .github/scripts/backend_contract.py` serves `app.py` and sends it the request chakra-backend sends when it publishes a page.
- **Duplication:** `npx --yes jscpd@4 . --pattern "**/*.scala" --ignore "**/target/**,**/project/target/**" --min-lines 10 --min-tokens 70 --threshold 1 --reporters console`. Duplicated Scala must not grow.

Other checks on pull requests:

- **Render diff** ([`render-diff.yml`](.github/workflows/render-diff.yml)): when `src/`, the build or `components.json` changes, CI builds the base branch and your branch, renders every page in `src/test/resources/component-tests` and `src/test/resources/render-diff` with both, and comments on the pull request with what changed. A page that rendered before and fails after fails the check.
- **HTML validation** (part of [`render-diff.yml`](.github/workflows/render-diff.yml)): rendered fixtures are checked with the Nu HTML Checker. Existing errors are recorded in [`.github/html-check-baseline.json`](.github/html-check-baseline.json); CI fails when a fixture introduces additional errors.
- **Description** ([`pr-description.yml`](.github/workflows/pr-description.yml)): the description needs a `## Summary` and a `## Test plan` section.
- **Workflow lint** ([`workflow-lint.yml`](.github/workflows/workflow-lint.yml)): actionlint and zizmor on changes under `.github/`.

### Run HTML validation locally

The HTML validation check requires Java 17 or newer and Python 3.12.

Build and render the fixtures using the existing render-diff script:

```sh
sbt -batch dist
unzip -q -o target/universal/chakra-core-0.2.0-SNAPSHOT.zip -d target/universal/

mkdir -p target/html-check/html

python3 .github/scripts/render_diff.py \
  --base-bin target/universal/chakra-core-0.2.0-SNAPSHOT/bin/chakra-core \
  --head-bin target/universal/chakra-core-0.2.0-SNAPSHOT/bin/chakra-core \
  --base-components components.json \
  --head-components components.json \
  --corpus src/test/resources/component-tests \
  --corpus src/test/resources/render-diff \
  --summary target/html-check/summary.md \
  --head-html-dir target/html-check/html
```

Download and verify the pinned Nu HTML Checker (`26.12.22 (f695b15)`). The SHA-256 check below verifies the exact downloaded artifact; do not use it if verification fails.

```sh
curl --fail --location --silent --show-error \
  https://github.com/validator/validator/releases/download/latest/vnu.jar \
  --output target/html-check/vnu.jar

echo "c1ff73b3d2c7977738f303e4d532d7ce8e10aa8bcbee21b5ea2324fbb6ee6b42  target/html-check/vnu.jar" \
  | sha256sum --check
```

Run the validation:

```sh
python3 .github/scripts/html_check.py \
  --jar target/html-check/vnu.jar \
  --html-dir target/html-check/html \
  --baseline .github/html-check-baseline.json
```

To regenerate the baseline after reviewing intentional changes:

```sh
python3 .github/scripts/html_check.py \
  --jar target/html-check/vnu.jar \
  --html-dir target/html-check/html \
  --baseline .github/html-check-baseline.json \
  --write-baseline
```

Review baseline changes before committing them.

### Development guidelines

This project is written in Scala 2 (2.13), so follow Scala 2 syntax. Add a test for every component you add or change.

- Every parent component with several kinds (a card can be an `ImageCard`, a `ContactCard` and so on) is an `abstract class`, and each kind extends it.
- A component extends `ParentNodeComponent` if it can have children, or `LeafNodeComponent` if it cannot. Its members are:
  - `innerText`, the text inside the tag (read with `getInnerText`)
  - `componentName`, the name of the component in the library and in `components.json`
  - `rawType`, the `RawType` that writes its HTML
- Every concrete component has a companion object with a `parseNode` function. Attributes of the XML tag are read there and stored on the component.

  ```scala
  def parseNode(xmlNode: xml.Node, children: Seq[Component], innerText: String) // ParentNodeComponent
  def parseNode(xmlNode: xml.Node, innerText: String)                           // LeafNodeComponent
  ```

- A `RawType` writes the HTML of a component:
  - `cssClasses` come from `components.json`, and `htmlTag` (default `div`) is the tag it writes
  - `writeHeader` writes the opening tag; override it to add attributes other than `class`
  - `writeFooter` writes the closing tag and rarely needs overriding
  - `writeText` writes the inner text
  - `write` is what the transpiler calls for each component; override it when the component needs a different structure
- Every value from the page XML, the menu or footer config, or Channel i goes through `HtmlSafe` before it is written.
- Component names and CSS classes come from [chakra-library](https://github.com/IMGIITRoorkee/chakra-library) and `components.json`. If you add a component, say which library component it renders.
- Format Scala with [scalafmt](https://scalameta.org/scalafmt/docs/installation.html), and don't reformat code you aren't changing.
- Header and footer are not children of other components: they come from the header URL and the footer config passed on the command line.

## Contributing

Read [CONTRIBUTING.md](CONTRIBUTING.md) before you start. To work on an issue during MergeFest 2026, comment `/claim` on it and the bot assigns it to you if you are eligible.

## Related repos

| Repo | What it is |
| --- | --- |
| [chakra-frontend](https://github.com/IMGIITRoorkee/chakra-frontend) | Next.js editor where pages are built |
| [chakra-backend](https://github.com/IMGIITRoorkee/chakra-backend) | Django API: page data, publishing, file manager and auth |
| [chakra-core](https://github.com/IMGIITRoorkee/chakra-core) | This repo: the Scala transpiler from page XML to static HTML |
| [chakra-library](https://github.com/IMGIITRoorkee/chakra-library) | CSS, JavaScript and header/footer fragments every published page loads |
| [chakra-docker](https://github.com/IMGIITRoorkee/chakra-docker) | Docker stack and local setup guide for the whole CMS |

## Licence

Licensed under the [Apache License, Version 2.0](LICENSE). Copyright 2021 Information Management Group, IIT Roorkee. See [NOTICE](NOTICE) for the IIT Roorkee name and logos, which the licence does not cover.
