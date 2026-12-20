# Security

The core turns every page of iitr.ac.in into HTML, and its `app.py` service runs the transpiler for the backend.
If a page's content can make the transpiler emit markup or script it shouldn't, or make the service do something it shouldn't, please tell us privately.

## Reporting a problem

Use GitHub's private form: [report a vulnerability](https://github.com/IMGIITRoorkee/chakra-core/security/advisories/new) (or open the **Security** tab and click **Report a vulnerability**).
Only the maintainers can see it.
A maintainer will reply there, and credit you when the fix is out unless you'd rather not be named.

Please don't open a public issue, pull request or discussion about it, and don't post it in a MergeFest or other chat group, until it's fixed. Chakra runs iitr.ac.in, so a public report puts real visitors and editors at risk.

Include:

- what someone could do, and what access they'd need (signed out, any signed-in editor, an editor of one site)
- the steps or requests that show it, on your own local setup
- the commit you tested

## Scope

Everything in this repo: the transpiler and its components, `app.py`, `components.json`, and the GitHub Actions workflows.
Problems you find in another Chakra repo or another institute site go through the same form; the maintainers will pass them on.

## What to test against

Test only on your own laptop, with the [local setup](https://github.com/IMGIITRoorkee/chakra-docker#readme) and data you make up.
Never test against iitr.ac.in or any server IMG runs, don't run scanners or load tests against them, and never use real people's details.

Bugs that don't expose or change data, like a page that crashes, are normal issues: open them in public.
