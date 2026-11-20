# Webshop in Beta – Defect Report Clarifications

## Status

Prepared November 20, 2026. This document is a correction draft for existing GitHub tickets; no live issue was edited. DEF-01–DEF-08 concern seeded demo behaviour on the named special accounts. They remain deviations from the exercise's normal shopping expectations, not claims of unexpected faults in the demo platform.

## DEF-06 – revised title

Checkout Last Name cannot be entered correctly for problem_user and error_user

## Environment

- Application: https://www.saucedemo.com
- Browser for the recorded exploratory check: Google Chrome 157.0.8103.79 (64-bit)
- Operating system: Windows

## Preconditions

Use a fresh session for each account. Log in with the account under test and the password provided on the login page. Add Sauce Labs Backpack, open Cart and select Checkout.

## Steps to reproduce

1. Enter Alex in First Name.
2. Enter Tester in Last Name.
3. Enter 12345 in Postal Code.
4. Inspect all three field values before selecting Continue.
5. Repeat independently with the other account.

## Expected business result

Each field retains its own entered value: Alex, Tester and 12345.

## Recorded actual results

- problem_user: the automated November 18 run left First Name as r and Last Name empty after typing Tester.
- error_user: Last Name remained empty. The recorded automation does not establish a First Name overwrite for this account.

Do not describe First Name overwrite as established for both accounts. The original exploratory notes conflated these symptoms; this correction preserves that distinction.

## Classification and evidence

Seeded demo fault against normal webshop field-entry expectations. The current [upstream checkout source](https://github.com/saucelabs/sample-app-web/blob/main/src/pages/CheckOutStepOne.jsx) explicitly uses different branches: problem_user changes First Name, while error_user attempts an invalid property access. Current source is contextual evidence, not identification of the deployed November 18 build.

Related cases: CHECKOUT-01 F and G. Historical execution details are in [automated test results](automated-test-results.md). This text does not claim a new browser reproduction.

## DEF-08 and general ticket notes

Keep DEF-08's original incomplete-information precondition. The valid-information CHECKOUT-03 B run stops before Finish and is not automation evidence for that ticket.

For DEF-01–DEF-08, add the special account and seeded-demo classification when updating the existing ticket; retain expected business behaviour, observed symptoms and evidence. Do not close these exercise findings merely because their injection is intentional, and do not report locked_out_user's correct login refusal as a defect.
