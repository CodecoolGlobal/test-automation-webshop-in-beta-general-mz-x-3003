# Webshop in Beta – Final Assessment

## Decision

**The selected standard_user workflows passed in the recorded execution. The special demo accounts exposed seeded business-function faults; those failures alone do not establish that normal shopper operation is unfit for release. The evidence supports the tested baseline workflows, but is insufficient for an unrestricted release decision beyond that scope.**

SauceDemo is a demonstration application with accounts that expose faulty behaviour. The reported defects describe deviations from the assignment's expected behaviour; they do not establish that these behaviours are unintended in the demonstration site. The exercise reports these seeded faults against normal webshop expectations. locked_out_user is different: access denial is the intended authorization outcome and its test passed.

## Basis for the recorded November 18 execution

- **Tester:** Zsófia Verbényi-Timár.
- **Date:** November 18, 2026.
- **Application:** https://www.saucedemo.com; deployed application version not identified.
- **Scope:** six assignment user stories covering login, logout, product listing and sorting, product details, cart operations and checkout.
- **Approach:** exploratory browser testing followed by Java, Selenium, JUnit 5 and Maven automation with Page Objects and BasePage.
- **Automated coverage:** 16 behaviour-based test cases with 55 independent data variations. This is selected functional coverage, not a percentage of the entire application.
- **Environments:** local Windows/Chrome and GitHub-hosted Ubuntu with Selenium Grid/Chrome.
- **CI evidence:** [full-suite run 44322874013](https://github.com/CodecoolGlobal/test-automation-webshop-in-beta-general-mz-x-3003/actions/runs/44322874013).

| Outcome | Local | Grid |
|---|---:|---:|
| Passed | 39 | 39 |
| Failed assertions | 15 | 15 |
| Errors | 1 | 1 |
| Skipped | 0 | 0 |
| Total | 55 | 55 |

All 55 individual outcomes matched between the two environments. This supports reproducibility across these executions; it does not establish long-term stability. Reports and failure screenshots were successfully published even though the CI job failed. Cloud screenshot contents have not yet been reviewed.

## Strengths in the recorded execution

All selected standard_user variations passed, including authentication, product information and navigation, sorting, cart operations, required checkout fields, total arithmetic and order completion. Login and logout tests passed for their selected account variations. Fresh browser sessions and independent test preconditions avoid dependence on execution order.

## Seeded demo faults and user impact

| Defect | Observation | User impact |
|---|---|---|
| DEF-01 | Incorrect product images for problem_user. | Customers cannot reliably identify products visually. |
| DEF-02 | Three sorting selections do not reorder products correctly for problem_user. | Customers cannot reliably browse by their selected order. |
| DEF-03 | Selected products open different product detail pages for problem_user. | Customers receive information about the wrong product. |
| DEF-04 | Three products cannot be added to the cart for problem_user. | Customers cannot purchase those products through the tested flow. |
| DEF-05 | Removing a product from the Products page fails for problem_user. | Cart contents differ from the customer's requested changes. |
| DEF-06 | For problem_user, Last Name entry changes First Name; for error_user, Last Name remains empty. | Customers cannot supply the required information reliably. |
| DEF-07 | Checkout accepts an empty Last Name for error_user. | Required customer information is not enforced. |
| DEF-08 | Finish showed no visible reaction for error_user after proceeding with incomplete information. | The observed purchase flow could not be completed. This remains exploratory evidence. |

DEF-01 through DEF-07 account for the 15 automated failures. A separate valid-data order completion variation for error_user was blocked by the customer-information precondition and reported as an error. It must not be counted as an automated verification of DEF-08.

The eight defect reports are available in the [project's GitHub Issues](https://github.com/CodecoolGlobal/test-automation-webshop-in-beta-general-mz-x-3003/issues). Availability in the repository does not establish that a developer has reviewed or accepted them.

## Limits

- Only the selected desktop Chrome scope was automated; cross-browser and mobile compatibility were not assessed.
- Detailed visual, performance, accessibility and security testing were not performed. Image checks verify asset identity and loading, not pixel-level appearance.
- Dynamic catalog interactions, PDF output and payment integration are outside the automated suite.
- Empty-order completion was observed during exploration; its expected business rule needs confirmation before classification as a defect.
- Previously observed session-loss behaviour could not be reproduced and is not a confirmed defect.
- The tax arithmetic was checked, but the required tax rate was not independently specified.
- The public deployment may change independently of the test repository.

## Recommended follow-up

1. Make the baseline account scope explicit and clarify unresolved business rules with the assignment reviewer where needed.
2. Retain the seeded demo-fault reports as exercise findings; do not treat them as unexpected standard-user regressions or invert assertions to make them pass.
3. Review the published failure screenshots and attach relevant evidence to the existing issues.
4. Rerun the complete suite after test corrections. For any later application fixes, rerun affected checks; valid-data error_user completion remains blocked until its input precondition is achievable.
5. Submit the assessment and run link to the assignment reviewer. The assignment scenario says the developers are unavailable; no separate notification has been sent.

## Supporting documents

- [Exploratory testing](exploratory-testing.md)
- [Test cases and implementation mapping](test-cases.md)
- [Automated test results and failure analysis](automated-test-results.md)

## Documentation review – November 20, 2026

The assignment criteria and existing evidence were reviewed again; see [the completion check](assignment-completion-check.md). The local and downloaded CI XML still contain identical results for all 55 executions. This was a documentation and evidence review, not a new test run. The release interpretation was subsequently corrected as recorded below. Live ticket-body reproducibility and publication of this documentation update still require confirmation.

## Account-expectation review – November 20, 2026

See [account roles](test-cases.md#account-roles-and-expected-results). All tests stay in a single suite. LOGIN-03 correctly verifies rejection; problem_user/error_user failures demonstrate seeded deviations from normal shopping behaviour.

The A-to-Z test now establishes the opposite order first, and Cancel checks its exact destination on each checkout page. CART-01 checks both actual cart contents and the badge before classifying an add failure. The old 55-outcome table remains historical evidence, not proof of the revised tests. The A-to-Z demo variation may now be blocked by failed sorting preparation rather than falsely pass. See the execution report for current validation status and [the DEF-06 clarification](defect-report-clarifications.md).

### Validation of the corrections

The full local suite was rerun on November 20: 55 executions, 38 passed, 15 assertion failures, 2 blocked prerequisites and no skips. Only the previously false-positive A-to-Z problem_user outcome changed compared with the earlier local run. The selected standard_user outcomes and correct locked-account rejection are unchanged. This supports the account interpretation above; the seeded faults do not establish an unexpected standard-user regression. The revised Grid reports were verified on November 20: all 55 invocation outcomes match the revised local results. See [the execution details](automated-test-results.md#revised-suite-local-execution--november-20-2026).
