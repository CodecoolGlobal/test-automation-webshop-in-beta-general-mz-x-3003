# Webshop in Beta – Automated Test Results

## Execution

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
