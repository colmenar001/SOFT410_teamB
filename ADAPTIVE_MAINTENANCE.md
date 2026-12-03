# Adaptive maintenance: Gradle and IDE verification

The presentation task is “Move to a Gradle build that compiles in the IDE.” The initial migration already existed: **mvcolmenaress** added the Gradle build, wrapper, standard source layout, ATM main class, stdin support, and ignore rules in [a9cce14](https://github.com/colmenar001/SOFT410_teamB/commit/a9cce149a6319757996402fffb850475de6fa5bd) on November 6, 2026. The same author added JUnit configuration in `1def72a`. Fatkhaziz previously added Jenkins integration (`a2d0e64`) and preventive tests/JaCoCo (PR #4). This branch completes integration and verification; it does not claim the original migration.

## Changes in this branch

- Select a portable Java 21 toolchain for Gradle compilation and tests. Retain `options.release = 17` and wrapper **9.1.0**.
- Use US formatting in the test JVM so existing currency-output assertions behave consistently across machines.
- Repair stale tests exposed by combining the perfective refactor and preventive PR: use `SavingsAccount`, injected `Bank`/`Scanner`, and renamed menu methods. Replace tests of removed mutable `Account` credentials with checks of current `Customer` identity and PIN isolation. No tests are disabled and no production code changes are needed.
- Preserve JUnit Jupiter **5.13.4**, JaCoCo **0.8.13**, report generation, and the existing Jenkinsfile.

The tracked wrapper scripts/JAR/properties, `settings.gradle`, `src/main/java`, `src/test/java`, `application.mainClass = 'ATM'`, and `run.standardInput = System.in` were checked. `gradlew` is executable. Its existing bootstrap JAR matches the official Gradle 8.14-series SHA-256 (`7d3a4ac4…`) and successfully launches the configured 9.1.0 distribution; it was retained. Existing ignore rules cover `.idea/`, `*.iml`, `.gradle/`, `build/`, and `out/`; no machine-specific IDE settings are committed.

## IntelliJ setup

1. Open the repository root containing `settings.gradle` and `build.gradle`; trust this team project and import it as Gradle.
2. In Settings → Build, Execution, Deployment → Build Tools → Gradle, choose **Wrapper**, **Gradle JVM: JDK 21**, and **Gradle** for both build/run and test execution. Add a locally installed JDK 21 if necessary. Set Project SDK to JDK 21 as well.
3. Reload all Gradle projects. In the Gradle tool window run `clean build`; expand verification tasks and run `test --rerun-tasks` to observe actual test execution.
4. Run the Gradle `run` task or launch `ATM.main`. Use the Run console for input. The existing login loop repeats after Exit; stop the process or enter a malformed login token after returning to login.

Use an IntelliJ version whose Gradle integration supports wrapper 9.1.0; do not downgrade the repository wrapper or check in local SDK paths to accommodate an older IDE. [JetBrains Gradle settings](https://www.jetbrains.com/help/idea/gradle-settings.html) describes the wrapper/JVM/delegation controls.

## Verification

Baseline main (`7e40077`) failed at `compileTestJava` with references to removed classes and menu APIs; its log is retained as evidence. A temporary clean clone of this branch (no local build or IDE files) was verified with Temurin **21.0.13**:

```sh
./gradlew --no-daemon --console=plain clean build
./gradlew --no-daemon --console=plain dependencies --configuration testRuntimeClasspath
./gradlew --no-daemon --console=plain run
```

**57 tests passed, zero failures/errors/skips**. JUnit dependencies resolved and JaCoCo HTML/XML were generated at `build/reports/jacoco/test/html/index.html` and `build/reports/jacoco/test/jacocoTestReport.xml`. Coverage: **96.64% instructions (489/506)** and **96.67% branches (29/30)**, without exclusions or a percentage gate. The ATM class-file major version is **61**, confirming Java 17 bytecode.

The bounded command-line run supplied `952141`, `191904`, `1`, `1`, `3`, `stop`: login prompts appeared, credentials were accepted, John Smith was greeted, checking balance `$0.00` appeared, and Exit printed its message. The final malformed token deliberately ended the known login loop; this is a smoke check, not a claim that session exit is fixed. The subprocess had a 45-second timeout.

IntelliJ IDEA **2023.2.8** was observed opening the root as a Gradle project. Wrapper distribution and Gradle build/test delegation were observed in Settings, but the selected Gradle JVM was the old Project SDK (20). The JDK selector did not respond to automation; manual selection of installed JDK 21 is pending. **IDE sync, build/tests, and ATM console execution are not yet verified.** After selecting JDK 21 and reloading, an older IDE may need updating if it rejects Gradle 9.1.0. Do not confuse the successful terminal results above with an IDE build. Local evidence is in `~/Downloads/SOFT410_Adaptive_Evidence`; generated build reports and machine-specific settings stay out of Git.
