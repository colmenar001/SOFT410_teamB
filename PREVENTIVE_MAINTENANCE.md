# Preventive maintenance: final ATM verification

## Starting point and credit

Branch `final-tests-jenkins` starts at main **348e89a64232463e5327576dbdc1c57b227a1b95**, including merged adaptive PR #5 and corrective PR #6. The checkout was clean, there were no open PRs, and all adaptive fixes were already in main; the adaptive branch and its work were preserved without cherry-picking or resetting it.

**mvcolmenaress** contributed the original Gradle/JUnit setup, BankAccount hierarchy, Customer/Bank facade and menu strategy refactors, scripted behavior tests, and the Exit correction (`328fc35`, PR #6). **Fatkhaziz Mukhamedov** contributed the existing Jenkins integration, preventive PR #4, adaptive test/API repairs and Java 21 toolchain in PR #5, and this final verification work. The old 43/57-test results are historical; current results below are newly measured.

## What this branch changes

- Update console regressions for the corrected Exit behavior: no malformed sentinel is needed, no second login is consumed, and no input error is printed after Exit from checking, savings, or the account-type menu.
- Strengthen wrong-PIN retry and unknown-customer retry tests, both customer account balances and login persistence, and the actual `ATM.main` login/exit path. Preserve existing amount boundaries, transaction sequences, facade, identity, and invalid-navigation tests.
- Bound console tests with finite scanners and five-second JUnit timeouts; use explicit UTF-8/US formatting, close test resources, and restore System.out and System.in when changed. Console tests share JUnit resource locks.
- Record the checked-out SHA in `tested-commit.txt`, print Gradle/JDK versions, check required report files exist, and archive JUnit XML alongside test HTML and coverage HTML/XML. Keep fresh-workspace checkout, failure reporting, test finalizer, ten-minute pipeline timeout, and post-failure report collection.

### Separate functional fix

Focused regressions on the unmodified BankAccount exposed 10 failures out of 14 non-finite/overflow cases: deposits could set balances to NaN/infinity, overflowing deposits returned OK, and invalid non-finite withdrawals could be misclassified. A small validation change rejects non-finite amounts and deposits that would overflow with `INVALID_AMOUNT`, leaving the previous balance unchanged. Valid finite transactions and public APIs are preserved. The failing reproduction log is retained separately from the final passing results; these bug fixes are distinct from preventive test/configuration work.

## Run and reports

Use JDK 21 and the checked-in Gradle **9.1.0** wrapper:

```sh
./gradlew --no-daemon --console=plain clean build
```

The existing Java **17** compilation target, JUnit Jupiter **5.13.4**, JaCoCo **0.8.13**, ATM main-class setting, stdin support, and ignore rules are preserved. `test` finalizes with `jacocoTestReport`, including after assertion failures when execution data is available. No classes are excluded and there is no coverage percentage gate.

- JUnit HTML: `build/reports/tests/test/index.html`
- JUnit XML: `build/test-results/test/TEST-*.xml`
- JaCoCo HTML: `build/reports/jacoco/test/html/index.html`
- JaCoCo XML: `build/reports/jacoco/test/jacocoTestReport.xml`

Clean JDK 21 build: **75 tests passed, zero failures/errors/skips** (38 BankAccount, 5 Bank, 4 Customer, 2 CustomerIdentity, 8 MenuBehavior, 17 OptionMenu, 1 ATM). Baseline main passed 59 tests. Actual final instruction coverage is **534/537 = 99.44%**; branch coverage is **37/38 = 97.37%**.

| Class | Instructions | Branches |
| --- | --- | --- |
| MenuAction | N/A | N/A |
| SavingsAccount | 5/5 (100.00%) | N/A |
| Bank | 50/50 (100.00%) | 4/4 (100.00%) |
| Customer | 42/42 (100.00%) | 2/2 (100.00%) |
| BankAccount.Result | 21/21 (100.00%) | N/A |
| OptionMenu | 329/329 (100.00%) | 17/18 (94.44%) |
| BankAccount | 68/68 (100.00%) | 14/14 (100.00%) |
| ATM | 14/17 (82.35%) | N/A |
| CheckingAccount | 5/5 (100.00%) | N/A |

The remaining three missed instructions belong to ATM's unused default constructor. The remaining OptionMenu branch is the compiler's implicit default in the Result enum switch at `promptWithdraw`; every declared Result outcome is tested. MenuAction is an interface with no executable instructions, so its coverage is N/A. No artificial tests or exclusions were added to hide these gaps.

## Jenkins and evidence

Use the separate SCM job [SOFT410-ATM-Final-Verification](http://localhost:8080/job/SOFT410-ATM-Final-Verification/) on branch `*/final-tests-jenkins`, root `Jenkinsfile`. Existing main/preventive jobs remain available. After pushing, verify the actual archived `tested-commit.txt` equals the branch SHA; the PR and evidence summary record the successful build number and exact tested commit. Jenkins URLs are local to this Mac.

Evidence destination: `~/Downloads/SOFT410_Final_Testing_Evidence`. Save the clean-build log, successful Jenkins console, JUnit HTML/XML, complete JaCoCo HTML folder/XML, screenshots, and a summary tied to the same successful build. Generated reports stay out of Git. The committed document contains measured local results; the final Jenkins result and exact SHA are recorded in the PR and evidence to avoid changing code after that verification.

## Remaining limitations

The current teammate code fixes savings retry routing and normal Exit. Malformed numeric transaction/menu input can still throw Scanner exceptions, and double-based money retains floating-point precision limitations; this branch does not redesign input handling or monetary representation. Coverage shows exercised code, not proof of all possible behavior.
