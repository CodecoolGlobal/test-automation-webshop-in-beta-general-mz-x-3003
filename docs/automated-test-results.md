# Webshop in Beta – Automated Test Results

## Recorded execution before the November 20 test corrections

- **Date:** November 18, 2026.
- **Application:** https://www.saucedemo.com (public deployment, version not identified).
- **Environment:** Windows, local Chrome 157.0.8103.79, headless mode.
- **Runtime:** Java 21; test sources target Java 17.
- **Libraries:** Selenium 4.51.0 and JUnit 5.14.2.
- **Command:** `mvn -B test -Dheadless=true`, with SAUCE_PASSWORD supplied through the environment.
- **Scope:** 16 test case specifications, 55 independent executions.
- **Final run duration:** approximately 4 minutes 25 seconds.

## Summary

**39 passed, 15 failed assertions, 1 blocked execution reported as a JUnit error, 0 skipped.**

The Maven command correctly returned a failure exit code. Known application defects were not converted into passing tests or excluded from execution.

| Test class | Executions | Passed | Failed | Errors | Skipped |
|---|---|---|---|---|---|
| CartTest | 10 | 6 | 4 | 0 | 0 |
| CheckoutTest | 13 | 9 | 3 | 1 | 0 |
| LoginTest | 8 | 8 | 0 | 0 | 0 |
| LogoutTest | 4 | 4 | 0 | 0 | 0 |
| ProductDetailsTest | 10 | 6 | 4 | 0 | 0 |
| ProductsTest | 10 | 6 | 4 | 0 | 0 |
| **Total** | **55** | **39** | **15** | **1** | **0** |

## Failure analysis

| Related defect | Observed behaviour | Affected executions | Count |
|---|---|---|---|
| DEF-01 | The product image does not match the reference product asset for problem_user. | PRODUCTS-01 B | 1 |
| DEF-02 | Sorting does not follow the selected descending-name or price order for problem_user. | PRODUCTS-02 B, C, D with problem_user | 3 |
| DEF-03 | Backpack opens Fleece Jacket, and Bike Light opens Bolt T-Shirt for problem_user. Both name and image entry points are affected. | DETAILS-01 C and D, both entry points | 4 |
| DEF-04 | The cart badge does not update after attempting to add the three affected products for problem_user. | CART-01 C, D, E | 3 |
| DEF-05 | Backpack remains in the cart after removal from the Products page for problem_user. | CART-02 C | 1 |
| DEF-06 | Customer fields do not retain independent valid values for problem_user and error_user. | CHECKOUT-01 F, G | 2 |
| DEF-07 | Missing Last Name validation is not displayed for error_user. | CHECKOUT-01 E | 1 |
| **Total** | | | **15** |

For problem_user, entering Tester into Last Name left First Name as `r` and Last Name empty. For error_user, Last Name remained empty. These are the final automated observations; they do not replace the earlier manual notes.

The blocked execution is **CHECKOUT-03 B (error_user)**. Its precondition requires valid customer information. That information could not be entered, so the test stopped with:

`PRECONDITION FAILED: Valid customer information could not be entered; checkout test is blocked.`

This is not evidence that Finish was exercised in that execution. The previously reported DEF-08 path with incomplete information remains an exploratory observation rather than a completed valid-data automation check.

All standard_user variations passed in the final run. This statement applies only to the selected test scope and this execution.

## Evidence

- Detailed per-execution XML and text reports: `target/surefire-reports/`.
- Final run log: `target/full-suite-run-configured.log`.
- Failure screenshots: `target/screenshots/`.
- 16 screenshot files were created by the final run and verified to exist.

These generated files are ignored by Git. Screenshots include the test ID and data variation in their filenames. The directory may also contain images from earlier diagnostic runs; use the paths printed in the final run log to identify this run's evidence. The GitHub Actions run also published reports and failure screenshots; see the Grid verification below.

## Test environment correction

An initial diagnostic full run produced additional standard_user interaction failures. A focused comparison found that disabling Chrome password saving and password leak detection in the temporary test profile restored the same button and input interactions. BaseTest now applies those preferences without changing the user's regular browser profile.

The earlier diagnostic outcomes are excluded from the final totals above. No JavaScript clicks, application state injections or automatic retries were added to force failing business actions to pass.

## Limits and next steps

- This document records local results and their verification on Grid. See [final-assessment.md](final-assessment.md) for the final assessment.
- Selenium Grid and GitHub Actions were verified for the full suite on November 18, 2026.
- Image checks validate the expected asset identity and loading, not pixel-level visual correctness.
- Tax arithmetic is checked; the required tax rate is not independently specified.
- The public application can change without a repository commit available to the tester.
- Dynamic catalog, detailed visual/performance testing, payment integration, PDF verification and the unresolved empty-order business rule remain outside this suite.
- Test specifications and implementation mapping are in [test-cases.md](test-cases.md).

## GitHub Actions and Selenium Grid verification

- **Date:** November 18, 2026.
- **Run:** [44322874013](https://github.com/CodecoolGlobal/test-automation-webshop-in-beta-general-mz-x-3003/actions/runs/44322874013).
- **Environment:** GitHub-hosted Ubuntu runner (`ubuntu-latest`), Java 17, Selenium Standalone Chrome container `4.52.0-20261101`, RemoteWebDriver in headless mode.
- **Scope:** the same 16 test cases and 55 independent variations.
- **Duration:** job 4 minutes 45 seconds; browser-test step 3 minutes 11 seconds, as shown in the supplied screenshots.
- **Result:** 39 passed, 15 failed assertions, 1 error, 0 skipped.
- **Evidence:** downloaded Surefire XML/text reports in `target/ci-reports/`; published artifacts `test-reports-1` and `failure-screenshots-1`.

All 55 executions were compared against the local XML reports by test class, parameterized invocation and outcome. No outcome differed. The failure messages also match the behaviours described in the failure analysis above. All selected standard_user variations passed on Grid.

The error is still CHECKOUT-03 B: valid customer information could not be entered for error_user. The test stopped at its precondition; it did not assess Finish. The 15 assertion failures correspond to DEF-01 through DEF-07. DEF-08 remains supported by exploratory observations only.

The job correctly remained failed with exit code 1. Both artifact uploads succeeded after the failed test step. Screenshot publication is confirmed by the Actions artifact listing; the downloaded report contents were inspected, but the cloud screenshot contents have not yet been reviewed. Artifacts expire according to the configured 14-day retention and repository limits. The tracked report preserves the findings after artifact expiry.
## Evidence review – November 20, 2026

The existing local and downloaded CI Surefire XML were compared again by class, invocation name and outcome: both contain 55 executions, 15 failures, 1 error and no skips; there are no outcome differences or missing execution keys. These are the November 18 results, not a new execution. See [the assignment completion check](assignment-completion-check.md) for submission status.

## Account interpretation and test corrections – November 20, 2026

- All 55 data variations still run together; no default filtering or expected-failure inversion was added.
- LOGIN-03 passed by correctly rejecting locked_out_user. This is an authorization rule, not a defect.
- The recorded problem_user/error_user failures expose intentionally seeded demo faults against normal shopping expectations. They are not evidence of an unexpected regression affecting standard_user.
- PRODUCTS-02 A now requires successful Z-to-A preparation. If that prerequisite fails, A-to-Z is blocked rather than counted as passed merely because the list started sorted.
- CHECKOUT-04 now requires Cart after information-page Cancel and Products after overview-page Cancel.
- CART-01 now reads actual cart contents and the badge together; a stale badge alone is not treated as proof of absent products.
- DEF-06 distinguishes First Name overwrite on problem_user from an empty Last Name on error_user. See [the clarification](defect-report-clarifications.md).
- The historical 39/15/1 totals above must not be relabelled as results from these revised tests. Validation of the revision is recorded below.

## Revised-suite local execution – November 20, 2026

The complete suite ran together in local headless Chrome on Windows with JetBrains Java 25.0.3 (Java 17 compilation target). It finished at 11:34 CET in 21 minutes 26 seconds. Command: `mvn --batch-mode --no-transfer-progress -Dheadless=true test`, with SAUCE_PASSWORD supplied through the environment.

**55 executions: 38 passed, 15 assertion failures, 2 blocked prerequisites (reported as errors), 0 skipped.** Maven correctly returned a failed result.

| Class | Executions | Passed | Failures | Errors |
| --- | ---: | ---: | ---: | ---: |
| CartTest | 10 | 6 | 4 | 0 |
| CheckoutTest | 13 | 9 | 3 | 1 |
| LoginTest | 8 | 8 | 0 | 0 |
| LogoutTest | 4 | 4 | 0 | 0 |
| ProductDetailsTest | 10 | 6 | 4 | 0 |
| ProductsTest | 10 | 5 | 4 | 1 |

All 55 invocation outcomes were compared with the preserved previous local reports. Only PRODUCTS-02 A for problem_user changed: previously passed, now blocked because Z-to-A preparation cannot establish the opposite starting order. This prevents a false positive; it is not evidence of a newly introduced application regression. The other 54 outcomes are unchanged, including correct locked-account rejection and the selected standard_user checks.

The second blocked case remains CHECKOUT-03 B for error_user: valid customer information cannot be entered, so Finish is not assessed. The 15 assertion failures remain observations of the seeded problem_user/error_user behaviour. Both exact Cancel destination checks passed.

Evidence: `target/surefire-reports/` and `target/expectation-review-run.log`; previous local reports are preserved in `target/reports-before-expectation-review/`. These generated files are local evidence, not tracked submission documents. The revised suite was subsequently verified on Grid as recorded below; the November 18 cloud results above remain historical.

## Revised-suite Grid verification – November 20, 2026

The user supplied the completed GitHub Actions summary and downloaded report archive `test-reports-1 (1).zip`. The six Surefire XML files were inspected and copied to `target/ci-reports-reviewed/`. The exact Actions run URL has not been recorded for this verification.

**55 executions: 38 passed, 15 assertion failures, 2 blocked prerequisites (reported as errors), 0 skipped.** Each execution was compared with the revised local reports by class, invocation name and outcome. All 55 keys and outcomes match, with no missing or additional executions. The per-class totals match the revised local table above.

Both error messages confirm the same blocked prerequisites: error_user cannot supply valid customer information for order completion, and problem_user cannot establish the opposite sort order for the A-to-Z check. Neither error is evidence that Finish or A-to-Z itself was successfully exercised. Locked-account rejection and the selected standard_user checks retain their successful outcomes.

This verifies the revised suite on Grid without changing seeded fault assertions into passes or splitting the suite. This comparison covered XML reports; the cloud screenshot contents were not inspected in this verification.
