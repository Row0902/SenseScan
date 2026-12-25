[Docs index](README.md)

# Getting Started

Run Ariadna's deterministic contract checks and Android build from a clean checkout.

## Prerequisites

- Node 24+ for the contract guard suite (no package installs needed).
- JDK 17+ matching the toolchain configured in `CONTRACT.md` and `gradle.properties`.
- Android SDK with the platform version declared in `app/build.gradle.kts`.

## Verify contract guards

```bash
node tools/contract/check-contract.mjs
node --test tools/contract/check-contract.test.mjs
```

Expected result: all contract rules (`R01` to `R16`) report `[PASS]` and all guard self-tests pass.
Scope note: both commands are read-only and write nothing outside temporary test directories.

## Build and test Android

```bash
./gradlew checkContract
./gradlew :guidance-core:jvmTest
./gradlew :scanner-android:testDebugUnitTest :feedback-android:testDebugUnitTest :ui-android:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:assembleDebug :ui-android:lintDebug :app:lintDebug
```

Expected result: unit tests, lint checks, and debug APK assembly finish with `BUILD SUCCESSFUL`.
Scope note: Gradle downloads dependencies into `GRADLE_USER_HOME` and writes build outputs under each module's `build/` directory.

## Windows note

Set `GRADLE_USER_HOME` to a path without accents or non-ASCII characters so forked JVM test workers start cleanly.
