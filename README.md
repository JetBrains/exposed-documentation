# Exposed documentation

Writerside project for the Exposed documentation site: https://www.jetbrains.com/help/exposed/

Extracted from [JetBrains/Exposed](https://github.com/JetBrains/Exposed), where this
lived under `documentation-website/Writerside/`, so the documentation can evolve and
deploy independently of the codebase.

## Layout

- `topics/` — documentation pages
- `snippets/` — runnable Gradle projects referenced from the docs; they compile
  against released Exposed artifacts, so this repository does not need the Exposed sources
- `images/`, `resources/`, `cfg/` — assets and Writerside configuration
- `writerside.cfg`, `hi.tree`, `v.list`, `c.list`, `labels.list`, `redirection-rules.xml` — instance files

## Publishing

Built and deployed through JetBrains' internal helpserver pipeline (the TeamCity
Documentation build configured against this repository), promoted to production
by the documentation team.

## After a release

Point the docs at the new version:

- `v.list` — `exposed_version` (used by topics and snippets)
- `writerside.cfg` — the instance `version`
- `snippets/gradle.properties`, `snippets/gradle/libs.versions.toml`, and the
  plugin/Maven snippet build files — dependency versions

The API reference is generated and published separately in
[exposed-api-docs](https://github.com/JetBrains/exposed-api-docs), which updates
itself after each release.
