# Webshop in Beta

Browser tests for https://www.saucedemo.com using Java 17, Maven, Selenium and JUnit 5.

## Current scope

All 16 documented test cases are implemented as 55 independent JUnit executions. Data variations use parameterized tests. The suite includes standard_user baseline checks and targeted problem_user, error_user and locked_out_user checks. A manually triggered GitHub Actions workflow starts Selenium Standalone Chrome, checks readiness, compiles the code and runs all 55 test variations through RemoteWebDriver. Reports and available failure screenshots are uploaded as downloadable artifacts. Full-suite execution on GitHub is verified: 39 passed, 15 failed and 1 blocked execution reported as an error; all 55 historical outcomes match the local run. The November 20 sorting, Cancel and cart-check corrections need their own execution evidence; see [test results](docs/automated-test-results.md). See [the final assessment](docs/final-assessment.md).

## Prerequisites

- JDK 17 or newer.
- Maven, available as `mvn`, or IntelliJ IDEA's bundled Maven.
- Google Chrome installed.
- Network access to the webshop and dependency/driver downloads.
- `SAUCE_PASSWORD` environment variable containing the password supplied on the webshop login page.

Selenium Manager resolves the Chrome driver automatically. Each test opens a fresh browser profile and closes it afterwards.

## Run locally

Set the password in the same PowerShell session where you will run Maven. This prompt hides the value while typing:

```powershell
$demoCredential = Get-Credential -UserName standard_user -Message 'Enter the password shown on the SauceDemo login page'
$env:SAUCE_PASSWORD = $demoCredential.GetNetworkCredential().Password
mvn test
```

Do not commit passwords. In IntelliJ IDEA, set `SAUCE_PASSWORD` in the test run configuration's environment variables, reload the Maven project, then run `LoginTest`.

To run without a visible browser window:

```powershell
mvn test '-Dheadless=true'
```

Optional base URL override:

```powershell
mvn test '-Dbase.url=https://www.saucedemo.com'
```

Results are written to `target/surefire-reports/`. A missing password fails setup with an explanatory message; it does not silently skip the test.

## Structure

- `src/test/java/com/codecool/webshop/pages`: browser interactions and page checks.
- `src/test/java/com/codecool/webshop/tests`: shared BaseTest, scenarios and JUnit assertions.
- `src/test/java/com/codecool/webshop/support`: reference product data and opt-in failure screenshots.
- `docs`: exploratory results and planned test cases.

All page objects extend BasePage, which provides the shared driver, explicit wait, click, fill and data-reading helpers. The page objects use explicit waits. JUnit assertions are kept in the test class. Local execution uses ChromeDriver by default. Setting selenium.remote.url selects RemoteWebDriver instead. Cucumber is not used.

## Documentation

- [Exploratory testing report](docs/exploratory-testing.md)
- [Test cases](docs/test-cases.md)
- [Automated test results](docs/automated-test-results.md)
- [DEF-06 report clarification](docs/defect-report-clarifications.md)
- [Final release assessment](docs/final-assessment.md)
- [Assignment completion check](docs/assignment-completion-check.md)

## Page objects

| Class | Responsibility |
|---|---|
| BasePage | Shared browser, explicit waits, input, clicks and data-reading helpers. |
| LoginPage | Login form and error message. |
| ProductsPage | Product names, prices, descriptions, image sources, sorting and product actions. |
| ProductDetailsPage | Selected product information, add/remove and return navigation. |
| CartPage | Cart contents, product removal, continue shopping and checkout. |
| CheckoutInformationPage | Customer fields, retained values, validation message, Continue and Cancel. |
| CheckoutOverviewPage | Order products, subtotal, tax, total, Finish and Cancel. |
| CheckoutCompletePage | Confirmation message and Back Home. |
| Navigation | Shared cart link, badge count and logout menu. |

Page objects perform normal WebDriver interactions and expose data. They do not contain JUnit assertions or silently work around application failures. Money is read as BigDecimal. Tests must wait for and check the target page after navigation; action methods do not assume that navigation succeeded.

### Verification limits

The current HTML was inspected using local Selenium. Page objects compile, and product data getters and the empty-cart page were checked against the application. Direct navigation used for inspecting later pages is not evidence of a completed order.

Initial inspection showed lost clicks and input for standard_user. A focused comparison traced this behaviour to Chrome password-manager settings: disabling credential saving and leak detection in the temporary test profile restored the same interactions. BaseTest now applies those preferences. It does not change the user's normal browser profile. Full-suite outcomes are documented separately; implementation alone is not proof that all application behaviours pass.

## Screenshots on failure

Screenshots are opt-in per test method. `BaseTest` registers `ScreenshotExtension`; UI test methods opt in with `@ScreenshotOnFailure`. Each parameterized execution receives its own filename.

```java
@RegisterExtension
final ScreenshotExtension screenshots = new ScreenshotExtension(() -> driver);

@Test
@ScreenshotOnFailure
void exampleUiTest() {
    // Perform UI actions and assertions.
}
```

Only failures inside annotated test methods trigger capture. Unmarked tests, successful tests and BeforeEach/AfterEach failures do not create screenshots. Select tests where the visible browser state helps diagnose a failure; this is an explicit author decision, not automatic visual analysis. Parameterized tests can use the same method annotation for all their variations.

Images are saved before browser cleanup under `target/screenshots/`. Filenames include the class, test display name (including the data variation when provided) and a unique ID. The absolute path is printed in the run output. The original failure is rethrown unchanged; image-saving errors are logged without replacing it. No image is available if the browser session is unavailable.

The existing `target/` ignore rule keeps images out of Git. Screenshots show the current browser viewport, including visible form values. GitHub Actions uploads available reports and failure screenshots even when tests fail; see the artifact instructions below. No video recording is configured.

## Run selected tests

With SAUCE_PASSWORD set in the current environment:

```powershell
mvn test '-Dheadless=true'
mvn test '-Dtest=LoginTest' '-Dheadless=true'
mvn test '-Dtest=CartTest#addProducts' '-Dheadless=true'
```

In IntelliJ, run a test class or the `com.codecool.webshop.tests` package with the same environment variable. Each execution creates a new browser session, including parameterized variations. No test relies on another test's result.

## Test data and interpretation

All 55 variations remain in one suite. locked_out_user rejection is correct and must pass. problem_user/error_user checks deliberately expose seeded demo faults against normal shopping expectations; their failures are not unexpected baseline regressions. No known fault is converted into a passing assertion. See [account roles](docs/test-cases.md#account-roles-and-expected-results).

ProductData contains a reference baseline observed with standard_user on November 18, 2026. Product descriptions and prices are fixed expectations; intentional catalogue changes require review of this fixture. Image checks verify expected asset identity (without the build hash) and successful loading, not pixel-level visual equivalence.

Required cart and checkout state is prepared through the UI. If this preparation fails, the run records an error prefixed with `PRECONDITION FAILED`, rather than claiming that the downstream behaviour was tested. Other Selenium errors during preparation also indicate an investigation is needed. These are not silently skipped. In particular, CHECKOUT-03 for error_user requires valid customer information; if that cannot be entered, order completion is blocked rather than assessed using invalid data.

Expected application defects are not inverted into passing assertions. A full run may therefore fail; distinguish known defects, unexpected baseline failures, and preparation errors before making a release recommendation. Money comparisons use BigDecimal. The tax rate itself is not asserted.

## Recorded local result before the November 20 corrections

November 18, 2026: **55 executions: 39 passed, 15 failed, 1 blocked (reported as an error)**. Failures correspond to the targeted problem_user/error_user defects; the error is a failed valid-information precondition for error_user order completion. All standard_user variations passed in that historical run. See the detailed execution report before interpreting a red Maven result.

## GitHub Actions: full test suite on Grid

The manually triggered `Webshop CI` workflow uses a GitHub-hosted ubuntu-latest runner. Its `webshop-tests` job starts `selenium/standalone-chrome:4.52.0-20261101` with 2 GB of shared memory. The service runs entirely on GitHub and is removed at the end of the job.

The steps:

1. Check out the repository.
2. Set up Temurin Java 17 with actions/setup-java@v5 and cache Maven dependencies.
3. Check Grid readiness and the registered Chrome slot at `http://localhost:4444/status`.
4. Compile the test code.
5. Verify that SAUCE_PASSWORD is supplied, then run all test classes through RemoteWebDriver.
6. Upload test reports and any failure screenshots, including after a failed test run.

The workflow selects all 55 variations across login, logout, products, product details, cart and checkout. The job timeout is 20 minutes. Tests run sequentially with a fresh browser session for each variation. Errors retain a nonzero exit code; a missing secret is reported before browser tests start. No secret value is printed.

### Required repository secret

In the repository, open **Settings → Secrets and variables → Actions → Secrets → New repository secret**.

- **Name:** `SAUCE_PASSWORD`
- **Secret:** the password displayed on the SauceDemo login page.

Save it using **Add secret**. This is independent of IntelliJ's local environment configuration. Do not put its value in a workflow file or commit it to Git.

After pushing and merging the CI pull request, open **Actions → Webshop CI → Run workflow**, select `main` and start it. Expand `webshop-tests` and **Run all tests on Selenium Grid** to inspect the actual test results. workflow_dispatch remains the only trigger.

### Local versus remote browser

BaseTest uses the same Chrome options, waits and test code in both modes. With no remote URL, it creates a local ChromeDriver. With a nonblank remote URL, it connects to that Grid using RemoteWebDriver; a failed remote connection does not fall back to a local browser.

With SAUCE_PASSWORD set, a Grid that is already running can be used with:

```powershell
mvn test '-Dheadless=true' '-Dselenium.remote.url=http://localhost:4444'
```

For local Chrome, omit `selenium.remote.url`. The CI container's browser and the Maven process both run on GitHub; Docker is not needed locally for this workflow.

### Verification history

- [Webshop CI #1](https://github.com/CodecoolGlobal/test-automation-webshop-in-beta-general-mz-x-3003/actions/runs/44312280189): initial compilation succeeded with setup-java v4 warnings.
- [Webshop CI #2](https://github.com/CodecoolGlobal/test-automation-webshop-in-beta-general-mz-x-3003/actions/runs/44314873216): compilation succeeded after migration to setup-java v5.
- [Webshop CI #3](https://github.com/CodecoolGlobal/test-automation-webshop-in-beta-general-mz-x-3003/actions/runs/44316308397): Selenium container startup, Grid readiness and compilation succeeded. It did not run browser tests.
- The supplied GitHub Actions screenshot confirms that the login-tests job, including the remote login test step, succeeded in 1 minute 22 seconds. The exact run URL has not been recorded here.

The workflow logs show results. Reports and opt-in screenshots are generated in the job's target directory and uploaded using actions/upload-artifact@v7. The supplied screenshot of [run 44321443287](https://github.com/CodecoolGlobal/test-automation-webshop-in-beta-general-mz-x-3003/actions/runs/44321443287) confirms that the login job and report upload step succeeded; screenshot upload was skipped. Artifact contents have not yet been inspected. [Full-suite run 44322874013](https://github.com/CodecoolGlobal/test-automation-webshop-in-beta-general-mz-x-3003/actions/runs/44322874013) completed with 39 passed, 15 failed and 1 error. All 55 individual outcomes match the local reports. Both report and failure screenshot artifacts were published; cloud screenshot contents have not yet been reviewed.

### Download reports and screenshots

Open the completed workflow run under **Actions**, then select **Summary** and scroll to **Artifacts**.

- `test-reports-1`: Surefire XML and text reports from `target/surefire-reports/`.
- `failure-screenshots-1`: PNG images from `target/screenshots/`, present only when at least one image was created.

The suffix is the run attempt number, so reruns use names such as `test-reports-2`. Artifacts are retained for 14 days, subject to repository/organization retention limits. Download an artifact to inspect its files locally.

The report upload uses `always()` so a failed Maven test step does not prevent evidence upload. Screenshot upload also uses `always()` and checks that PNG files exist. A successful test run normally has no screenshot artifact; its upload step is skipped without an error. If compilation or missing configuration prevents reports from being generated, the report upload warns that no files were found.

Artifact upload does not change the test outcome: failed tests keep the job red. The workflow uploads only the report directory and PNG files, not the full workspace. No deliberately failing test has been added just to generate an image. Failure screenshot upload was verified during full-suite run 44322874013.

## Latest local verification – November 20, 2026

All 55 variations still run together: **38 passed, 15 assertion failures, 2 blocked prerequisites, 0 skipped**. Comparing all invocations with the previous local run found only one outcome change: problem_user A-to-Z sorting is now correctly blocked when opposite-order preparation fails. Locked-account rejection still passes. The revised Grid reports were also verified: all 55 individual outcomes match the local run. See [the execution report](docs/automated-test-results.md#revised-suite-local-execution--november-20-2026).
