<show-structure for="chapter,procedure" depth="3"/>

# Contributing to Exposed

We're delighted that you're considering contributing to Exposed!

There are multiple ways you can contribute:

* Issues and Feature Requests
* Documentation
* Code
* Community Support

This project and the corresponding community is governed by
the [JetBrains Open Source and Community Code of Conduct](https://confluence.jetbrains.com/display/ALL/JetBrains+Open+Source+and+Community+Code+of+Conduct).
Independently of how you'd like to contribute, please make sure you read and comply with it.

## Issues and Feature Requests

If you encounter a bug or have an idea for a new feature, please submit it to us through [YouTrack](https://youtrack.jetbrains.com/issues/EXPOSED),
our issue tracker. While issues are visible publicly, either creating a new issue or commenting on an existing one does require logging in to YouTrack.

Before submitting an issue or feature request, search YouTrack's [existing issues](https://youtrack.jetbrains.com/issues/EXPOSED) to avoid reporting duplicates.

When submitting an issue or feature request, provide as much detail as possible, including a clear and concise description of the problem or
desired functionality, steps to reproduce the issue, and any relevant code snippets or error messages.

## Documentation

The Exposed documentation is developed in this repository, [JetBrains/exposed-documentation](https://github.com/JetBrains/exposed-documentation):
the Writerside topics in `topics/` and the runnable sample projects in `snippets/` that the topics reference code from.

There are multiple ways in which you can contribute to the Exposed documentation:

- Create an issue in [YouTrack](https://youtrack.jetbrains.com/issues/EXPOSED).
- Submit a pull request with your proposed changes:
  1. Fork the [documentation repository](https://github.com/JetBrains/exposed-documentation) and create a new branch for your changes.
  2. Apply your changes to the topics in `topics/`, or to the sample projects in `snippets/`.
  3. If your change touches a sample project, build it locally to make sure the examples still compile and run, for example,
     `./gradlew :exposed-dao:build` from the `snippets` directory — see the
     [snippets README](https://github.com/JetBrains/exposed-documentation/blob/main/snippets/README.md) for details.
  4. [Create](https://github.com/JetBrains/exposed-documentation/compare) a pull request with a request to merge into the **main** branch.

All changes to `main` land through pull requests — the branch does not accept direct pushes.

## Code

The Exposed framework itself is developed in the main repository, [JetBrains/Exposed](https://github.com/JetBrains/Exposed).
The notes below describe code contributions there.

### Branches

The repository has two long-lived branches:

* **`main`** — the current release line (`1.6.x`). Bug fixes and security fixes go here. Everything merged to `main` ships in the next patch release.
* **`develop/1.7`** — the next minor version. New features and improvements go here. It is the base branch for feature PRs.

For each release, the release manager also cuts a short-lived `release/X.Y.Z` branch. Don't base your changes on these branches.

A sync bot cherry-picks every commit merged to `main` onto the develop branch (see [`sync-main-to-develop.yml`](https://github.com/JetBrains/Exposed/blob/main/.github/workflows/sync-main-to-develop.yml)). You don't need to apply your fix to the develop branch yourself. If a cherry-pick conflicts, the bot opens a PR assigned to the author of the fix. Resolve the conflict markers and merge that PR. Until then, the develop branch gets no new commits from `main`.

### Pull Requests

Contributions are made using GitHub [pull requests](https://help.github.com/en/articles/about-pull-requests):

1. Fork the [Exposed repository](https://github.com/JetBrains/Exposed), because imitation is the sincerest form of flattery.
2. Clone your fork to your local machine.
3. Create a new branch for your changes.
4. [Create](https://github.com/JetBrains/Exposed/compare) a new PR. Merge bug fixes into **`main`**. Merge new features and improvements into the develop branch (see [Branches](#branches)).
5. Ensure that the PR title is clear and refers to an [existing ticket/bug](https://youtrack.jetbrains.com/issues/EXPOSED) if applicable,
   prefixing the title with both a [conventional commit](https://www.conventionalcommits.org/en/v1.0.0/#summary)
   and EXPOSED-&lcub;NUM&rcub;, where &lcub;NUM&rcub; refers to the YouTrack issue code.
   For more details about the suggested format, see [commit messages](#commit-messages).
6. When contributing a new feature, provide motivation and use-cases describing why
   the feature not only provides value to Exposed, but also why it would make sense to be part of the Exposed framework itself.
   Complete as many sections of the PR template description as applicable.
7. If the contribution requires updates to documentation (be it updating existing content or creating new content), either propose them
   in the [documentation repository](https://github.com/JetBrains/exposed-documentation) or
   file a new ticket on [YouTrack](https://youtrack.jetbrains.com/issues/EXPOSED).
   Any new public API objects should be documented with a [KDoc](https://kotlinlang.org/docs/kotlin-doc.html) in the same PR.
8. If the contribution makes any breaking changes, ensure that this is properly denoted in 3 ways:
   - In the PR (and commit) title using the appropriate [conventional commit](https://www.conventionalcommits.org/en/v1.0.0/#commit-message-with--to-draw-attention-to-breaking-change)
   - By ticking the relevant checkbox in the PR template description
   - By adding relevant details to the [Breaking Changes](Breaking-Changes.md) page in the documentation repository
9. Make sure any code contributed is covered by tests and no existing tests are broken. We use Docker containers to run tests.
10. Execute the `detekt` task in Gradle to perform code style validation.
11. Finally, make sure to run the `apiCheck` Gradle task. If it's not successful, run the `apiDump` Gradle task. Further information can be
   found [here](https://github.com/Kotlin/binary-compatibility-validator).

### Style Guides

A few things to remember:

* Your code should conform to the official [Kotlin code style guide](https://kotlinlang.org/docs/reference/coding-conventions.html)
  except that star imports should always be enabled.
  (ensure Preferences | Editor | Code Style | Kotlin, tab **Imports**, both `Use import with '*'` should be checked).
* Every new source file should have a copyright header.
* Every public API (including functions, classes, objects and so on) should be documented,
  every parameter, property, return types, and exceptions should be described properly.

Test functions:

* Begin each test function name with the word `test`.
* Employ camelCase for test function names, such as `testInsertEmojisWithInvalidLength`.
* Refrain from using names enclosed in backticks for test functions, because `KDocs` cannot reference function names that contain spaces.
* In the definition of test functions, use a block body instead of an assignment operator.
  For example, do write `fun testMyTest() { withDb{} }`, and avoid writing `fun testMyTest() = withDb{}`.

### Commit messages

* Commit messages should be written in English.
* Their title should be prefixed according to [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/#summary).
* They should be written in present tense using imperative mood ("Fix" instead of "Fixes", "Improve" instead of "Improved").
  See [How to Write a Git Commit Message](https://chris.beams.io/posts/git-commit/).
* When applicable, prefix the commit message with EXPOSED-&lcub;NUM&rcub; where &lcub;NUM&rcub; refers to the
  [YouTrack issue](https://youtrack.jetbrains.com/issues/EXPOSED) code.
* An example could be: `fix: EXPOSED-123 Fix a specific bug`

### Setup

#### Testing on Apple Silicon
To run Oracle XE tests, you need to install [Colima](https://github.com/abiosoft/colima) container runtime. It will work in pair with your docker installation.
```shell
brew install colima
```

After installing, you need to start the colima daemon in arch x86_64 mode:
```Bash
colima start --arch x86_64 --memory 4 --network-address
```

The test task can automatically use colima context when needed, and it's better to use default context for other tasks.
To switch the context to default, run:
```shell
docker context use default
```

Make sure that default is used as default docker context:
```shell
docker context list
```

## Community Support

If you'd like to help others, please join our Exposed [channel](https://kotlinlang.slack.com/archives/C0CG7E0A1) on the Kotlin Slack workspace and
help out. It's also a great way to learn!

Thank you for your cooperation and for helping to improve Exposed.
