# Webshop in Beta – Assignment Completion Check

## Review basis

- **Review date:** November 20, 2026.
- **Requirements:** the user-supplied Webshop in Beta assignment, including its six user stories and criteria 1.1–5.2.
- **Reviewed evidence:** tracked documentation, all test/page/support classes, Maven configuration, GitHub Actions workflow, local Surefire XML and downloaded CI XML.
- **Existing execution date:** November 18, 2026. This review did not rerun the application or create new browser-test evidence.
- **Repository baseline:** `3fcf1f3`, on `codex/final-test-assessment`, before these documentation edits.

The Webshop in Beta assignment permits a technology choice. Cucumber, Gherkin and assertions restricted to Then steps belong to the earlier Testing Good Behavior assignment, not this one. Java, Selenium, JUnit 5 and Selenium Grid are suitable for the selected implementation.

## Acceptance criteria

| Criterion | Requirement from the assignment | Finding and evidence | Status |
|---|---|---|---|
| 1.1 | You have 1-5 test cases per user story. | [Test cases](test-cases.md): US-01: 3; US-02: 2; US-03: 2; US-04: 2; US-05: 3; US-06: 4. The 55 parameterized executions are data variations, not 55 separate case specifications. | Met |
| 2.1 | Test cases can be run without a human interacting with a browser. | BaseTest creates local ChromeDriver or RemoteWebDriver sessions. The workflow runs headless Maven tests. Manual workflow dispatch starts the job but requires no browser interaction during execution. | Met |
| 2.2 | Your code is clean, follows the OOP principles and testing-specific best practices. | Page Objects extend BasePage; shared setup/cleanup is in BaseTest; explicit waits and independent browser sessions are used. No JUnit imports appear in page classes. Assertions stay in tests; money uses BigDecimal; failed preconditions are distinguished from assertion failures. This is an implementation review, not formal grading. | Supported by reviewed code |
| 3.1 | There is a ticket for each bug you find. | Eight primary-scope defects DEF-01–DEF-08 are listed in the exploratory and final reports; the user confirmed publishing the tickets. Unconfirmed business rules and non-reproducible incidents remain observations. Dynamic-catalog behaviour is outside the selected scope and has no established expected navigation rule. | Documented and user-confirmed; live issue list not rechecked |
| 3.2 | Each issue is fully reproducible based on the information in its ticket alone. | Current ticket bodies were not available for inspection in this local review. DEF-08 must retain the incomplete-information precondition; the automated valid-data case did not exercise Finish. | Final manual verification needed |
| 4.1 | There is a pipeline connected to your GitHub repository that can run the automated tests. | `.github/workflows/webshop-ci.yml` uses workflow_dispatch, a GitHub-hosted runner, Selenium Standalone Chrome and RemoteWebDriver. [Full-suite run](https://github.com/CodecoolGlobal/test-automation-webshop-in-beta-general-mz-x-3003/actions/runs/44322874013) is recorded in the execution report. | Met by existing execution evidence |
| 4.2 | The results of a test run are available to read. | Tracked [execution report](automated-test-results.md) records totals, failures and limitations. Workflow uploads Surefire reports and available screenshots even after test failure; artifacts have 14-day configured retention. | Met |
| 5.1 | Your report is saved in your repo and pushed to GitHub. | [Final assessment](final-assessment.md) is tracked in baseline commit 3fcf1f3. The local remote-tracking branch points to that commit. This review did not refresh remote refs or verify the PR merge. The present documentation edits still need committing and pushing. | Existing report recorded as pushed; this update pending publication |
| 5.2 | The report answers the following question: is it safe to release this product? | The assessment supports the tested standard-user flows without claiming unrestricted readiness. Seeded special-account failures alone are not used to reject normal shopper operation. | Met |

## Execution evidence checked again

Both XML report sets contain **55 executions: 39 passed, 15 assertion failures, 1 error, 0 skipped**. Comparing class, parameterized invocation name and outcome found **zero differences**, with identical execution keys.

The error is a blocked valid-information precondition for error_user order completion. It is not proof that the Finish action failed in that automated execution. DEF-08 remains an exploratory finding. No known failure was changed into a passing expectation.

## Scope and handover

The required six stories are represented. Negative login cases, locked-account handling, required checkout fields and protected-page access are included. README documents prerequisites, local/remote execution, password configuration, project structure and artifact retrieval.

Deferred visual/performance/accessibility/security work, dynamic catalog, detailed PDF checks and payment integration are documented limitations, not additional mandatory tasks stated by this assignment. Empty-order acceptance and multiple quantities need business-rule clarification.

Branches and descriptive commits exist. Existing commit history cannot establish that commits were made on every working day; no history was changed to simulate that.

## Remaining actions before submission

1. Review GitHub issues DEF-01–DEF-08: each should include account, starting state, test data, numbered steps, expected/actual result and relevant evidence. Confirm that each can be followed independently.
2. Commit and push these documentation updates on `codex/test-expectation-review`; create or update its PR and verify the final documentation reaches the intended submission branch.
3. Confirm the repository link on the assignment submission/review screen points to the intended branch or merged main.

Further screenshot inspection or a later rerun can improve evidence, but neither should be represented as completed here. No notification to developers is required by this assignment's scenario, which explicitly says the company is no longer in touch with them. No external message was sent.

## Subsequent expectation correction – November 20, 2026

The account interpretation and test implementation were corrected after the initial documentation audit. All 55 variations remain together, but sorting and Cancel assertions changed, so the November 18 reports are historical evidence only. The fault-injection findings remain reportable in the exercise and must be labelled seeded demo behaviour. LOGIN-03 remains a valid passing negative test. The revised suite was executed locally: 55 executions, 38 passed, 15 assertion failures, 2 blocked prerequisites and no skips. The revised Grid reports were also compared: all 55 invocation outcomes match, including both blocked prerequisites. Publication of this verification update remains outstanding; refer to [automated results](automated-test-results.md).
