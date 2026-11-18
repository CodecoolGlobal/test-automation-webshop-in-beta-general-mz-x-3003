# Webshop in Beta

Browser tests for https://www.saucedemo.com using Java 17, Maven, Selenium and JUnit 5.

## Current scope

All 16 documented test cases are implemented as 55 independent JUnit executions. Data variations use parameterized tests. The suite includes standard_user baseline checks and targeted problem_user, error_user and locked_out_user checks. A manually triggered GitHub Actions workflow starts a Selenium Standalone Chrome service, checks its readiness and compiles the test code. Connecting the tests to Grid and executing browser tests in CI will be added in a later step.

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

All page objects extend BasePage, which provides the shared driver, explicit wait, click, fill and data-reading helpers. The page objects use explicit waits. JUnit assertions are kept in the test class. No Cucumber or Grid is required for this initial local test.

## Documentation

- [Exploratory testing report](docs/exploratory-testing.md)
- [Test cases](docs/test-cases.md)
- [Automated test results](docs/automated-test-results.md)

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

The existing `target/` ignore rule keeps images out of Git. Screenshots show the current browser viewport, including visible form values. Uploading these files from GitHub Actions will be configured with the pipeline later. No video recording is configured.

## Run selected tests

With SAUCE_PASSWORD set in the current environment:

```powershell
mvn test '-Dheadless=true'
mvn test '-Dtest=LoginTest' '-Dheadless=true'
mvn test '-Dtest=CartTest#addProducts' '-Dheadless=true'
```

In IntelliJ, run a test class or the `com.codecool.webshop.tests` package with the same environment variable. Each execution creates a new browser session, including parameterized variations. No test relies on another test's result.

## Test data and interpretation

ProductData contains a reference baseline observed with standard_user on November 18, 2026. Product descriptions and prices are fixed expectations; intentional catalogue changes require review of this fixture. Image checks verify expected asset identity (without the build hash) and successful loading, not pixel-level visual equivalence.

Required cart and checkout state is prepared through the UI. If this preparation fails, the run records an error prefixed with `PRECONDITION FAILED`, rather than claiming that the downstream behaviour was tested. Other Selenium errors during preparation also indicate an investigation is needed. These are not silently skipped. In particular, CHECKOUT-03 for error_user requires valid customer information; if that cannot be entered, order completion is blocked rather than assessed using invalid data.

Expected application defects are not inverted into passing assertions. A full run may therefore fail; distinguish known defects, unexpected baseline failures, and preparation errors before making a release recommendation. Money comparisons use BigDecimal. The tax rate itself is not asserted.

## Latest local result

November 18, 2026: **55 executions: 39 passed, 15 failed, 1 blocked (reported as an error)**. Failures correspond to the targeted problem_user/error_user defects; the error is a failed valid-information precondition for error_user order completion. All standard_user variations passed. See the detailed execution report before interpreting a red Maven result.

## GitHub Actions: Grid readiness and compilation

The `Webshop CI` workflow in `.github/workflows/webshop-ci.yml` is manually triggered and runs on a GitHub-hosted ubuntu-latest runner.

The job starts `selenium/standalone-chrome:4.52.0-20261101` as a service container with 2 GB of shared memory. GitHub waits for the container health check before running the steps. The Grid is reachable from the runner at `http://localhost:4444`; it runs entirely on GitHub, not on the local computer. GitHub removes the service when the job finishes.

The steps:

1. Check out the repository.
2. Set up Temurin Java 17 with actions/setup-java@v5 and cache Maven dependencies.
3. Request `/status`, print its JSON response, require `.value.ready` to be true and confirm that a Chrome slot is registered.
4. Run `mvn --batch-mode --no-transfer-progress test-compile`.

A failed health check or readiness check fails the job. The job currently verifies Grid availability and Java compilation only. It does not create a WebDriver browser session, execute the webshop tests or require SAUCE_PASSWORD. A green result at this stage does not mean that the browser tests passed.

After publishing and merging the CI pull request, open **Actions → Webshop CI → Run workflow**, select `main` and start the workflow. Expand `compile-tests` and **Check Selenium Grid readiness** to inspect the status response. The workflow uses workflow_dispatch and does not automatically run on pushes or pull requests.

### Verification history

- [Webshop CI #1](https://github.com/CodecoolGlobal/test-automation-webshop-in-beta-general-mz-x-3003/actions/runs/44312280189): initial compilation succeeded; setup-java v4 deprecation warnings were reported.
- [Webshop CI #2](https://github.com/CodecoolGlobal/test-automation-webshop-in-beta-general-mz-x-3003/actions/runs/44314873216): compilation succeeded after migration to setup-java v5; only an informational notice remained. The runner remains ubuntu-latest and Java remains 17.
- The newly added Grid service and readiness checks have not yet been verified on GitHub. Docker was not started locally for this change.

Browser test execution with RemoteWebDriver, the password secret and downloadable reports/screenshots will be added separately.
