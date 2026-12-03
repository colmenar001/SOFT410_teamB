# Preventive maintenance

This contribution extends the existing JUnit Jupiter 5.13.4 tests without changing production code. Tests protect checking/savings deposits and withdrawals, zero/negative amounts, exact-balance withdrawals, insufficient funds and unchanged rejected balances. Added tests cover transaction sequences and account independence, Account credential getters/setters, shared transaction prompts, menu routing and exits, retrying an invalid checking choice, and malformed login input.

Console tests use finite in-memory Scanners, US number formatting, and five-second JUnit timeouts. They restore System.out after each test and never replace or close System.in. Successful login and ATM.main are not exercised because the current login loop does not terminate after selecting Exit; no test asserts that bug as intended behavior.

## Run and reports

Use JDK 21 and the checked-in Gradle 9.1.0 wrapper:

```sh
./gradlew --no-daemon --console=plain clean build
```

`./gradlew test` also generates coverage; `./gradlew jacocoTestReport` can regenerate reports from existing execution data. The test finalizer generates coverage even after test failures when execution data is available.

- JUnit HTML: `build/reports/tests/test/index.html`
- JUnit XML: `build/test-results/test/TEST-*.xml`
- JaCoCo HTML: `build/reports/jacoco/test/html/index.html`
- JaCoCo XML: `build/reports/jacoco/test/jacocoTestReport.xml`

Clean build verified on Temurin 21.0.13: **43 tests, zero failures/errors/skips** (24 BankAccount, 2 Account, 17 OptionMenu). Original suite: 21 passing tests. Coverage below includes every application class; no exclusions or percentage gate are configured. Counts come directly from the JaCoCo XML, including the Result enum.

| Class | Instructions covered/total | Instruction coverage | Branches covered/total | Branch coverage |
| --- | --- | --- | --- | --- |
| BankAccount | 54/54 | 100% | 8/8 | 100% |
| BankAccount.Result | 21/21 | 100% | 0/0 | N/A |
| CheckingAccount | 5/5 | 100% | 0/0 | N/A |
| SavingAccount | 5/5 | 100% | 0/0 | N/A |
| Account | 17/17 | 100% | 0/0 | N/A |
| OptionMenu | 326/340 | 95.88% | 22/26 | 84.62% |
| ATM | 0/10 | 0% | 0/0 | N/A |
| **Total** | **428/452** | **94.69%** | **30/34** | **88.24%** |

JaCoCo 0.8.13 is the version shown in the [Gradle 9.1 JaCoCo documentation](https://docs.gradle.org/9.1.0/userguide/jacoco_plugin.html), which documents reporting and test finalizers. The report uses ordering rather than a dependency on the test task so a failing test cannot block report generation. [Gradle compatibility](https://docs.gradle.org/9.1.0/userguide/compatibility.html) supports running on Java 21 (since Gradle 8.5). [JaCoCo release history](https://www.jacoco.org/jacoco/trunk/doc/changes.html) records official Java 21 support since 0.8.11; 0.8.13 supports it as well. Java compilation retains the existing release 17 target.

## Jenkins

The root Jenkinsfile checks out the SCM-configured branch into a clean workspace, assembles the application, then runs `build` for tests and coverage. Pipeline-level post actions publish JUnit results and archive available test HTML plus coverage HTML/XML, including after failures. Missing reports after an earlier build failure are tolerated while the original failing stage stays failed. A clean workspace prevents old reports from being attributed to a new build. Concurrency is disabled and the pipeline has a ten-minute timeout. Generated reports remain ignored by Git.

The separate local job `SOFT410-ATM-Preventive` uses Pipeline from SCM, branch `*/preventive-tests-coverage`, script `Jenkinsfile`. The existing main job remains available.

## Functional bugs and remaining gaps

These are existing functional issues for team follow-up, separate from this preventive contribution:

- In `getSaving()`, an invalid selection calls `getChecking()` instead of retrying savings (script `2 9 4` at the account-type menu).
- `getLogin()` retains `x == 1` after a valid login and menu Exit, so it asks for credentials again instead of ending the session (script `952141 191904 3`). Successful login/session termination needs clarification and a functional fix before a regression test for intended exit behavior.
- `deposit(Double.NaN)` and `deposit(Double.POSITIVE_INFINITY)` return OK and make balances non-finite; transaction validation should reject non-finite amounts. Very large finite deposits can also overflow. No assertions endorse these behaviors.

Remaining coverage gaps include successful credential validation, the savings invalid-choice path, and ATM.main. Interactive malformed transaction input and deep recursive menu sessions also need future robustness work. Coverage measures execution, not proof of correctness.
