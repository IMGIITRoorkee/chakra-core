# CMS Transpiler

This is the core transpiler of CMS, used to convert XMLs (based on our specification) into corresponding HTMLs.
The structure of the new CMS is also documented here.

## Contents

1. [Introduction to CMS structure](#cms-structure)
2. [How to build CMS Transpiler](#building-cms-transpiler)
3. [Development Guidelines](#development-guidelines)

## CMS Structure

This new CMS structure is built around the idea of the modular design of the [new IIT Roorkee website](www.iitr.ac.in). <br>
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

- To install scala and sbt, follow this [link](https://docs.scala-lang.org/getting-started/index.html)
- Run the following commands on your terminal from inside the project directory
```bash
sbt
sbt:cms-transpiler>dist
```

This packs the executable into a zip file present in `target/universal` directory.

# Development Guidelines

This project is written in Scala2, so follow Scala 2 syntax. Proper tests should be added for each of the component added to the transpiler.

- Every Parent Component (the one's which have multiple types e.g Card can be an ImageCard, ContactCard etc) should be made an `abstract class` only in order to follow proper OOP guidelines.

- The formmatting is done using [https://scalameta.org/scalafmt/docs/installation.html](scalafmt) version 3.0.5

# Transpiler Structure

- Standard scala XML library is used to get the initial XML Tree.

- This is parsed to our structure then.

- All the Components in the [https://github.com/IMGIITRoorkee/cms-component-library/blob/staging/structure.md](Component-Library) are represented by a base `Component` trait.

- Two base classes are extended from it. `ParentNodeComponent` for Components which can be in any level of Document Tree, and `LeafNodeComponent` which are leaf nodes in the tree i.e don't have any children

- Create new Spec by inheriting from the appropriate class and if this Spec can have different types (e.g Cards, Containers) keep this parent Spec as abstract. Then inherit its different types from this Spec.

- Every Component also has a rawType member. This will be used to add a layer for checking if a child is valid for a Component or not. Currently, rudimentarily done by Component Name (which makes the whole point of Object-Oriented Structure useless 

- Header and Footer not included as possible children because they would be inserted from their respective specfiles

- Using components.json instead of yaml because scala doesn't have a native yaml parser we need to use native java class for the same.