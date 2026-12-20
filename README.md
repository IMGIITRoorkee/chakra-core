# Chakra core

[![Licence: Apache-2.0](https://img.shields.io/badge/licence-Apache--2.0-blue.svg)](LICENSE)

The transpiler of Chakra, the content management system that runs [iitr.ac.in](https://iitr.ac.in): a Scala program that turns a page's XML into static HTML, and `app.py`, the small Flask service the backend calls to run it.
Built and maintained by IMG, IIT Roorkee. This repo is taking part in MergeFest 2026, IMG's contribution event: see [how to take part](CONTRIBUTING.md#taking-part-in-mergefest).

Chakra is five repos:

| Repo | What it is |
| --- | --- |
| [chakra-frontend](https://github.com/IMGIITRoorkee/chakra-frontend) | The editor (Next.js) where departments build and publish their pages |
| [chakra-backend](https://github.com/IMGIITRoorkee/chakra-backend) | The API (Django): page data, publishing, file manager, sign-in |
| [chakra-core](https://github.com/IMGIITRoorkee/chakra-core) | This repo: the transpiler (Scala) that turns a page's XML into static HTML |
| [chakra-library](https://github.com/IMGIITRoorkee/chakra-library) | The styles, scripts and header/footer fragments every page loads |
| [chakra-docker](https://github.com/IMGIITRoorkee/chakra-docker) | The Docker stack, and the setup guide for running all of Chakra locally |

**Set up:** to run the whole of Chakra on your laptop, follow the [setup guide in chakra-docker](https://github.com/IMGIITRoorkee/chakra-docker#readme). To work on the transpiler alone, see [Setup in CONTRIBUTING.md](CONTRIBUTING.md#setup).

**Contributing:** [CONTRIBUTING.md](CONTRIBUTING.md) explains how to register for MergeFest, claim an issue with `/claim`, and open a pull request. Report security problems privately as described in [SECURITY.md](SECURITY.md).

This is the core transpiler of CMS, used to convert XMLs (based on our specification) into corresponding HTMLs.
The structure of the new CMS is also documented here.

## Contents

1. [Introduction to CMS structure](#cms-structure)
2. [How to build CMS Transpiler](#building-cms-transpiler)
3. [Development Guidelines](#development-guidelines)

## CMS Structure

This new CMS structure is built around the idea of the modular design of the [new IIT Roorkee website](https://www.iitr.ac.in). <br>
The new design contains a [UI kit](https://www.figma.com/file/unmea392Qh2oQch8ucnBRi/IITR-UI-Kit) which has different components, such as **Cards**, **Containers**, **Tabs** etc and every component of every webpage is one of the elements of this UI Kit.

Largely, a website can be thought of as a large m-way tree.
And since the UI components (or the nodes of this large tree) are of fixed types in this new design, we can store the entire structure of webpage in a tree-based format such as an XML, which is the central Idea of our CMS. This concept is called Component Content Management System (CCMS).

Thus the new CMS has 4 components:
- UI Interface - Used by end users in order to specify the components/data of their webpage.
- XML Generator Component - Generate an XML based on the clasification of the webpage.
- Transpiler - The transpiler is used to convert this XML specification into static HTML webpages are served.
- Component Library - This component library contains standalone elements (HTML, CSS and JS) of all the components defined in the UI Kit. It is used by the transpiler to convert XML into final HTML pages.


# Building CMS Transpiler

This is a standard scala projecct (version 2.13.6) based on sbt (version 1.5.4).

- To install scala and sbt, follow this [link](https://docs.scala-lang.org/getting-started/install-scala.html)
- Run the following commands on your terminal from inside the project directory
```bash
sbt
sbt:cms-transpiler>dist
```

This packs the executable into a zip file present in `target/universal` directory.

# Library asset URLs

Pages link the component library's CSS and JS at `css_host` and `js_host` from `components.json`. Every page links the same URL for a file, so browsers and CDNs keep one cached copy for the whole site.

Set `LibraryConfig.asset_version` (for example the chakra-library commit, `git rev-parse --short HEAD`) to add `?v=<asset_version>` to those URLs. Pages published after the change ask for the new files even when an old copy is still cached. Leave it empty for plain URLs. Pages carry the version they were published with, so a long `immutable` cache on the library is only safe if every page is republished when the version changes.

# Development Guidelines

This project is written in Scala2, so follow Scala 2 syntax. Proper tests should be added for each of the component added to the transpiler.

- Every Parent Component (the one's which have multiple types e.g Card can be an ImageCard, ContactCard etc) should be made an `abstract class` only in order to follow proper OOP guidelines.

- Extending `ParentNodeComponent` or `LeafNodeComponent`
    - Decide wheather your component is a LeafNodeComponent(No child component POSSIBLE) or ParentNodeComponent(child component POSSIBLE)
    - `Component` Class Members are
        - `innerText` - Every HTML tag can have some inner text so this member represents that. (Getter member is `getInnerText`)
        - `componentName` - Name of the component (as taken from the component library)
        - `rawType` - This is the underlying `RawType` class for this component
    - Implement a companion object for every **CONCRETE** component that you create. Implement a `parseNode` function in this object, whose signature for `ParentNodeComponent` is 
    ```Scala
    def parseNode(xmlNode: xml.Node, children: Seq[Component],innerText: String)
    ```
    for `ChildNodeComponent` is
    ```Scala
    def parseNode(xmlNode: xml.Node, innerText: String)
    ```
    - If your XML tag has attributes in it, these will be stored here in this component. See HTML component for example.

- Extending `RawType`

    - This abstract class represents and writes the underlying HTML that we have to write for each component.
    
    - Class Members are
        - `cssClasses` - A list of CSS Classes that the Raw Component has. This is parsed from the config json file.
        - `htmlTag` - This member is the tag that the header and footer of this Component uses. Can be div, img or such HTML tags. It's default value is div, override this in your `ComponentType` class if needed.

    - Class Methods are:
        - `writeHeader` - This method writes the main tag of the component including its CSS Classes. Override this when you need to add attributes other than `class` in your tag opening (like img tag etc).
        - `writeFooter` - This method closes the main tag of the component. It need not be overridden for most (if not all) cases.
        - `writeText` - This method writes the inner Text of the component. Need not be overriden in most cases.
        - `write` - This is the main method which is called by the transpiler on every component's type to write its HTML. Override this if required (as will for many components).

- The formmatting is done using [scalafmt](https://scalameta.org/scalafmt/docs/installation.html) version 3.0.5

# Transpiler Structure

- Standard scala XML library is used to get the initial XML Tree.

- This is parsed to our structure then.

- All the Components in the [Component-Library](https://github.com/IMGIITRoorkee/chakra-library/blob/staging/structure.md) are represented by a base `Component` trait.

- Two base classes are extended from it. `ParentNodeComponent` for Components which can be in any level of Document Tree, and `LeafNodeComponent` which are leaf nodes in the tree i.e don't have any children

- Create new Spec by inheriting from the appropriate class and if this Spec can have different types (e.g Cards, Containers) keep this parent Spec as abstract. Then inherit its different types from this Spec.

- Every Component also has a rawType member. This will be used to add a layer for checking if a child is valid for a Component or not. Currently, rudimentarily done by Component Name (which makes the whole point of Object-Oriented Structure useless 

- Header and Footer not included as possible children because they would be inserted from their respective specfiles

- Using components.json instead of yaml because scala doesn't have a native yaml parser we need to use native java class for the same.
# Student List

`<StudentList branch="..." year="..." program="..."/>` renders a table of the students Channel i returns from `student_list/`.

| Attribute | Required | Meaning |
| --- | --- | --- |
| `branch` | yes | Channel i branch name, sent as `branch_name`. It must match Channel i exactly, so it cannot be used to rename a department. |
| `year` | no | Year of study, sent as `year`. |
| `program` | no | Text shown in the PROGRAM column. Blank or missing shows `branch`. Set it when the Channel i branch name is out of date, for example after a department is renamed. |

# Faculty List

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
