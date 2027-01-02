# Contributing

The core is the Chakra transpiler: a Scala program that turns a page's XML into the static HTML served on iitr.ac.in, plus `app.py`, the small Flask service the backend calls to run it.
Every published page goes through it, so a change to one component can change thousands of pages.
Chakra is built and maintained by IMG, IIT Roorkee, and this repo is taking part in MergeFest 2026, IMG's contribution event. If you're here for MergeFest, start with [Taking part in MergeFest](#taking-part-in-mergefest).

Chakra is five repos: the [editor](https://github.com/IMGIITRoorkee/chakra-frontend) (Next.js), the [backend](https://github.com/IMGIITRoorkee/chakra-backend) (Django), the [transpiler](https://github.com/IMGIITRoorkee/chakra-core) (Scala) that builds pages from XML (this repo), the [component library](https://github.com/IMGIITRoorkee/chakra-library) (CSS and JavaScript every page loads), and the [Docker stack](https://github.com/IMGIITRoorkee/chakra-docker) that runs them together.

## Taking part in MergeFest

1. **Register** on <https://mergefest.channeli.in> with your GitHub username and your year. The bot only lets registered people claim issues, and it picks up new registrations within a few minutes.
2. **Pick an issue** labelled [easy](https://github.com/IMGIITRoorkee/chakra-core/labels/easy), [medium](https://github.com/IMGIITRoorkee/chakra-core/labels/medium) or [hard](https://github.com/IMGIITRoorkee/chakra-core/labels/hard) that has no assignee. An issue can be claimed only if it has exactly one of these labels.
3. **Comment `/claim`** on it. The bot assigns it to you if the rules below allow it, or replies with the reason it can't. Comment `/unclaim` to give it back.
4. **Open a pull request** that closes it before the claim runs out. A draft pull request counts, so open one early.

| | Easy | Medium | Hard |
| --- | --- | --- | --- |
| Who can claim | 1st years | 1st and 2nd years | 1st and 2nd years |
| Points on merge | 15 | 30 | 60 |
| Most per person in this repo | 3 | 5 | no limit |
| Claim released if no pull request within | 1 day | 2 days | 4 days |

- You can hold at most 2 open issues in this repo and 4 across all MergeFest repos at once. A slot frees up when your pull request is merged, when you `/unclaim`, or when the claim runs out.
- Issues labelled [newcomer](https://github.com/IMGIITRoorkee/chakra-core/labels/newcomer) are kept for first-timers: you can claim one only if you have no merged pull request in MergeFest yet and hold no other issue.
- Found a real problem? Open an issue. Once a maintainer labels it, you can claim it even at your limit, and it doesn't count toward the limits. The year rule still applies.
- Points go to the author of the merged pull request for each issue it closes that is assigned to them.

If an issue asks for a proposal, post your plan as a comment first and wait for a maintainer to agree.
The full rules are at <https://mergefest.channeli.in>.

## Setup

To see your change inside the editor, follow the [setup guide in chakra-docker](https://github.com/IMGIITRoorkee/chakra-docker#readme).

For transpiler work you only need a JDK and sbt. CI uses Temurin JDK 11 and sbt 1.5 (see `project/build.properties`), and Python 3.12 for `app.py`:

Fork [IMGIITRoorkee/chakra-core](https://github.com/IMGIITRoorkee/chakra-core) on GitHub, then clone your fork and add the original as `upstream`:

```sh
git clone https://github.com/<your-username>/chakra-core.git
cd chakra-core
git remote add upstream https://github.com/IMGIITRoorkee/chakra-core.git
```

Then:

```sh
sbt -batch test               # compiles and runs the Scala tests
./pack.sh                     # builds the transpiler into target/universal/
pip install -r requirements.txt
python -m unittest -v         # tests for app.py
```

The first `sbt` run downloads Scala and the dependencies, which takes a few minutes.

## Checks

CI runs these on every pull request ([`core-quality.yml`](.github/workflows/core-quality.yml)). Run them before you push:

```sh
sbt -batch test
python -m unittest -v
git ls-files -z '*.scala' '*.sbt' '*.py' '*.sh' | xargs -0 python3 .github/scripts/comment_lint.py
sbt -batch scalafmtCheckAll   # formatting of the Scala files you changed
```

`sbt scalafmtAll` formats the Scala files that differ from `upstream/staging` and leaves every other file alone, and `sbt scalafmtCheckAll` only reports them. Run `git fetch upstream` first. To compare with another branch, set `SCALAFMT_BASE`, for example `SCALAFMT_BASE=origin/staging sbt scalafmtAll`. The settings are in [`.scalafmt.conf`](.scalafmt.conf).

CI also checks:

- **Backend contract:** it packages the transpiler and sends `app.py` the same request chakra-backend sends when it publishes a page (`.github/scripts/backend_contract.py`).
- **Formatting:** every Scala file your pull request changes must be formatted with scalafmt. Files you did not change are not checked.
- **Copy-paste:** duplicated Scala must not grow (`jscpd`).
- **Comments:** no commented-out code, no comment blocks over two lines, no issue numbers, no notes saying which tool wrote the code.
- **Rendered output:** a bot comments on your pull request with how the HTML of sample pages changed. Check it, and explain any change you didn't intend.

## Pull requests

- Fork the repo, and start each issue on a new branch from an up-to-date `staging`:

  ```sh
  git fetch upstream
  git switch -c <short-branch-name> upstream/staging
  ```

- Open the pull request from that branch in your fork against `staging`. One issue per pull request.
- The description must close the issue (`Closes #12`), and you must be assigned to it. The `Linked issue` check fails without it.
- The description must have a `## Summary` and a `## Test plan` section with real content. The `description` check fails if either is missing or empty. The [pull request template](.github/PULL_REQUEST_TEMPLATE.md) has both.
- The title says what the pull request does, e.g. "Show the page title in the preview tab". Leave out issue numbers and prefixes like `feat:`.
- Commit messages are one line in the imperative, saying what the commit does. Maintainers merge with a merge commit, so every commit in your branch ends up in `staging`: squash "fix typo" commits into the one they fix before asking for review.
- If it isn't finished yet, open it as a draft.
- Add or update tests when you change behaviour.
- Fill in every section of the pull request template, including the **Merge Danger** (can a revert undo it, and what could break) and the AI tools you used.

## Review

Every pull request needs two things before it can be merged:

- **CI passes.** Every check on the pull request must be green.
- **One approving review** from a maintainer. Maintainers are the IMG CMS team in [`.github/CODEOWNERS`](.github/CODEOWNERS), and they are asked to review automatically when you open the pull request.

Reviewers may ask for changes. Push new commits to the same branch instead of opening a new pull request, reply to every comment, and resolve a conversation only once you've dealt with it. A new push dismisses earlier approvals, so ask for a re-review when you're done.

## Ground rules

- Follow the component guide in the [README](README.md#development-guidelines): every concrete component gets a companion object with `parseNode`, and every new or changed component gets a test in `src/test/scala/`.
- Format the Scala files you change with `sbt scalafmtAll` (see [Checks](#checks)), and don't reformat files you aren't changing.
- Component names and CSS classes come from [chakra-library](https://github.com/IMGIITRoorkee/chakra-library) and `components.json`. If you add a component here, say which library component it renders.
- Existing pages only pick up a change when they are published again. Say in **Merge Danger** which pages your change affects.

## Reporting bugs and security issues

Open an issue with the bug report template: what you did, what you expected, what happened, and the commit you tested.

Don't open a public issue or pull request for a security problem, such as a way to see or change data you shouldn't. Report it privately as described in [SECURITY.md](SECURITY.md).

## Code of conduct

Be kind, especially to people opening their first pull request. See [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md).

## AI tools

You can use AI tools, but say which ones in the pull request, and be ready to explain every line of your code.
