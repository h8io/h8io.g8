# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

The Giter8 template every H8IO Scala project starts from, and the only one — a second, hand-maintained
skeleton (`h8io/.h8io`) was deleted once this template generated the full shape.

Two builds live here and they are easy to confuse:

- **`src/main/g8/`** is the template. Everything under it becomes a new repository, and none of it is
  compiled by the build in this repository. Its Scala files are not valid Scala until rendered, since the
  package name is a Giter8 field; they sit under `src/main/g8/src/main/scala/`, not `src/main/scala/`, so
  sbt never looks at them.
- **the root `build.sbt`** exists only to render and test the template. It compiles nothing and carries
  `sbt-giter8` plus `sbt-scalafmt`, which formats the two `.sbt` files here and stays away from the template
  because those live under `src/main/g8/` rather than in the root or in `project/`.

## Commands

```bash
sbt g8                # render the template into target/g8 using default.properties
sbt test              # g8Test: giter8's own harness, renders and runs `sbt test` in the result
./test.sh             # the full check, and what CI runs — see below
```

`./test.sh` renders the template and then runs the **generated** project's own `./test.sh`, which is the
same script every real repository runs: cross-build on 2.13 and 2.12, the coverage gate, `+doc`,
`+packagedArtifacts`, unidoc, and the Laika site. That is deliberately stronger than `g8Test`, which only
runs `sbt test` in the generated project and would miss the site, the API docs and the gate.

CI is `h8io/gha@v6` like every other repository, so the entry point is `./test.sh` in this root.
`publish-scoverage-summary` is off: the only coverage output in the tree belongs to the generated project,
and posting it on a pull request here would report on a throwaway.

## Giter8 syntax, which is the thing that bites

- Fields are `$name;format="norm,word"$`. The same syntax works in **file and directory names** — that is
  how the package directory gets the project's name.
- **Every literal `$` must be escaped as `\$`.** `build.sbt` is full of Scala interpolation, so almost every
  `$` in it is escaped; an unescaped one is read as a field.
- **An unknown field renders as itself rather than failing.** A typo therefore survives into the generated
  project, and everything downstream still builds around the literal text. `test.sh` greps the rendered
  output for `;format=` and `$name$` for exactly this reason.

## What the generated project must keep looking like

The template mirrors `h8io/stages`, with `h8io/cfg` as the second reference: cross-built 2.13/2.12, the
per-version `scalacOptions` split, a `pages` project on `ScalaUnidocPlugin` and `TypelevelSitePlugin` with
`docs/` as its source, and `test.sh` / `release.sh` / `snapshot.sh` matching theirs. When those repositories
change shape, this is where the change has to be mirrored — nothing propagates on its own.

Two constraints that are not obvious:

**`pages` must not aggregate `root`.** `cfg` and `stages` both aggregate their modules there, but their
`root` is an empty aggregator, while here `root` is the only module and sits at `file(".")`. With the
aggregation in place `+pages/unidoc` resolves through to `root/unidoc`, which does not exist, and the build
fails *after* the tests have passed.

**The build is held to 100% statement and branch coverage**, so `Stub` carries a branch and its test covers
both sides. Anything added to the template has to stay fully covered or the template's own CI goes red — an
empty project cannot satisfy the gate the template ships.

## Releasing

There is nothing to release. Consumers use the template from `main` (`sbt new h8io/h8io.g8`), so a merge is
the release, unlike `h8io/gha`, where consumers pin a tag.
