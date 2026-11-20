# Webshop in Beta – Final Assessment

## Decision

**The tested standard_user workflows passed, but the application does not satisfy the selected acceptance expectations across all tested accounts. An unrestricted release recommendation is not supported by this evidence.**

SauceDemo is a demonstration application with accounts that expose faulty behaviour. The reported defects describe deviations from the assignment's expected behaviour; they do not establish that these behaviours are unintended in the demonstration site. The product owner should confirm which account profiles belong to the release scope.

## Basis for the assessment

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

## Strengths

All selected standard_user variations passed, including authentication, product information and navigation, sorting, cart operations, required checkout fields, total arithmetic and order completion. Login and logout tests passed for their selected account variations. Fresh browser sessions and independent test preconditions avoid dependence on execution order.

## Defects and user impact

| Defect | Observation | User impact |
|---|---|---|
| DEF-01 | Incorrect product images for problem_user. | Customers cannot reliably identify products visually. |
| DEF-02 | Three sorting selections do not reorder products correctly for problem_user. | Customers cannot reliably browse by their selected order. |
| DEF-03 | Selected products open different product detail pages for problem_user. | Customers receive information about the wrong product. |
| DEF-04 | Three products cannot be added to the cart for problem_user. | Customers cannot purchase those products through the tested flow. |
| DEF-05 | Removing a product from the Products page fails for problem_user. | Cart contents differ from the customer's requested changes. |
| DEF-06 | Checkout fields do not retain independent valid values for problem_user and error_user. | Customers cannot supply the required information reliably. |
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

1. Confirm the release account scope and unresolved business rules with the product owner.
2. Prioritize cart, incorrect product navigation and checkout defects for any affected accounts included in that scope.
3. Review the published failure screenshots and attach relevant evidence to the existing issues.
4. After fixes, rerun the affected tests and the complete suite. Reassess the blocked order-completion variation once valid checkout information can be entered.
5. Share this assessment and the run link with the project authors or reviewer. No separate notification has been sent as part of this documentation change.

## Supporting documents

- [Exploratory testing](exploratory-testing.md)
- [Test cases and implementation mapping](test-cases.md)
- [Automated test results and failure analysis](automated-test-results.md)

## Documentation review – November 20, 2026

The assignment criteria and existing evidence were reviewed again; see [the completion check](assignment-completion-check.md). The local and downloaded CI XML still contain identical results for all 55 executions. This was a documentation and evidence review, not a new test run. The release decision above remains unchanged. Live ticket-body reproducibility and publication of this documentation update still require confirmation.
