# Webshop in Beta – Exploratory Testing Report

## Test information

| Item | Details                                                                                                    |
|---|------------------------------------------------------------------------------------------------------------|
| Tester | Verbényi-Timár Zsófia                                                                                      |
| Test dates | November 17, 2026                                                                                          |
| Duration | Approximately 2 hours (estimate; not timed)                                                                                                    |
| Application | https://www.saucedemo.com                                                                                  |
| Browser and version | Google Chrome 157.0.8103.79 (Official Build), 64-bit                                                       |
| Operating system | Windows                                                                                                    |
| Requirements source | Webshop in Beta assignment                                                                                 |
| Application version | Not identified; publicly hosted test instance                                                              |
| Tested accounts | `standard_user`, `locked_out_user`, `problem_user`, `performance_glitch_user`, `visual_user`, `error_user` |

## Objective and scope

The objective was to understand the webshop's main workflows, identify observable defects and collect information for designing automated tests.

The exploration focused on the six user stories specified in the assignment:

1. Log in.
2. Log out.
3. View an ordered product list.
4. View individual product details.
5. Add products to the cart.
6. Complete checkout.

Testing was performed manually through the browser. Results describe the cases explored and do not represent complete coverage. The main workflow was explored with `standard_user`; the other accounts received targeted checks of varying depth.

Passwords are intentionally excluded from this document.

## Result classifications

- **Passed:** the observed behaviour met the expectation in the explored case.
- **Defect observed:** an observable mismatch was identified.
- **Clarification needed:** expected behaviour is not sufficiently specified.
- **Not reproducible:** an issue was observed but could not be reproduced in subsequent attempts.
- **Blocked:** the check could not be completed because of another defect.
- **Observation:** a finding is recorded without a confirmed requirement violation.

## Results: standard_user

| ID | Area | Check | Observed result | Status |
|---|---|---|---|---|
| STD-01 | Login | Log in with valid credentials. | Login succeeds and the product list opens. | Passed |
| STD-02 | Login | Attempt login with incorrect or incomplete credentials. | Login is rejected and an appropriate error message is displayed. | Passed |
| STD-03 | Product list | Select each available sorting option. | Products are reordered correctly in the explored cases. | Passed |
| STD-04 | Product details | Open products by clicking their names and images. | Corresponding detail pages open with matching product information. | Passed |
| STD-05 | Cart | Add products to the cart. | Selected products can be added. | Passed |
| STD-06 | Cart | Remove selected products. | The intended products are removed. | Passed |
| STD-07 | Cart | Compare the cart badge with the cart contents. | The badge follows changes to the cart contents. | Passed |
| STD-08 | Cart | Navigate between pages after adding products. | Cart contents remain unchanged during navigation. | Passed |
| STD-09 | Cart | Check whether multiple units of the same product can be added. | Only one unit of each product can be added. No quantity control is available on the product list or cart page. | Clarification needed |
| STD-10 | Checkout | Start and complete checkout with an empty cart. | Checkout can be completed successfully without any products. | Clarification needed – potential defect |
| STD-11 | Checkout | Continue with required customer information missing. | Progress is prevented and the missing information is identified by an error message. | Passed |
| STD-12 | Checkout | Cancel checkout. | The application returns to the Products page and retains cart contents in the explored case. | Passed |
| STD-13 | Checkout | Check displayed order amounts. | The total cost is calculated correctly in the explored case. | Passed |
| STD-14 | Checkout | Complete an order. | The order can be completed without selecting a payment method or making a payment. | Clarification needed |
| STD-15 | Checkout | Inspect the cart after completing an order. | The cart is emptied. | Passed |
| STD-16 | Navigation | Select Back Home after completing an order. | The Products page opens and the cart remains empty. | Passed |
| STD-17 | Logout and access | Open the inventory page while logged out. | Access is rejected and a login-related error message is displayed. | Passed |
| STD-18 | Logout and access | Open a product detail page while logged out. | Access is rejected. | Passed |

### Checkout navigation incident

During one attempt, navigating to Products before finishing checkout redirected the user to the login page with this message:

> Epic sadface: You can only access '/inventory.html' when you are logged in.

Subsequent attempts did not reproduce the behaviour. The exact triggering sequence is unknown.

**Status:** Not reproducible; monitor during further testing.

## Results: locked_out_user

| ID | Area | Check | Expected result | Observed result | Status |
|---|---|---|---|---|---|
| LOCK-01 | Login | Attempt login using the locked account and its supplied password. | Login is rejected and the account restriction is explained. | The user remains on the login page and the message below is displayed. | Passed |

Displayed message:

> Epic sadface: Sorry, this user has been locked out.

## Results: problem_user

Checks compared this account's behaviour with the main workflows explored using `standard_user`.

| ID | Area | Check | Expected result | Observed result | Status |
|---|---|---|---|---|---|
| PROB-01 | Login | Log in using the account. | The product list opens. | Login succeeds and the product list is accessible. | Passed |
| PROB-02 | Product list | Inspect product images. | Each product displays its corresponding image. | Every product image in the list is replaced by the same dog image. | Defect observed |
| PROB-03 | Product list | Select all four sorting options. | Product order follows the selected name or price direction. | The dropdown can be used, but product order remains unchanged for every selection. | Defect observed |
| PROB-04 | Product details | Open Sauce Labs Backpack. | The Sauce Labs Backpack detail page opens. | The Sauce Labs Fleece Jacket detail page opens instead. | Defect observed |
| PROB-05 | Product details | Open Sauce Labs Bike Light. | The Sauce Labs Bike Light detail page opens. | The Sauce Labs Bolt T-Shirt detail page opens instead. | Defect observed |
| PROB-06 | Cart | Attempt to add each of the six products. | Each available product can be added to the cart. | Three products cannot be added; see the list below. | Defect observed |
| PROB-07 | Cart | Remove an added product from the Products page. | The product is removed from the cart. | Removal does not work from the Products page. | Defect observed |
| PROB-08 | Cart | Remove a product from the cart page. | The selected product is removed. | Removal works from the cart page. | Passed |
| PROB-09 | Checkout | Enter a first name, then type into Last Name. | Each field accepts input independently. | Last Name does not accept input. Typing a character into it replaces the First Name value with that character. | Defect observed |
| PROB-10 | Checkout | Continue after entering required customer information. | Valid required information allows progression. | Last Name cannot be completed, so checkout cannot continue. | Blocked by PROB-09 |
| PROB-11 | Checkout | Verify the overview and complete the purchase. | The order can be reviewed and completed. | These steps could not be reached because customer information could not be completed. | Blocked by PROB-09 |
| PROB-12 | Logout | Log out. | The user returns to the login page. | Logout works as observed with standard_user. | Passed |

### Products that could not be added to the cart

- Sauce Labs Bolt T-Shirt
- Sauce Labs Fleece Jacket
- Test.allTheThings() T-Shirt (Red)

### Sorting options checked

- Name (A to Z)
- Name (Z to A)
- Price (low to high)
- Price (high to low)

Unchanged order under Name (A to Z) alone would not demonstrate a defect if that was already the initial order. The other selections also failed to change the order.

### Checkout navigation incident

On `https://www.saucedemo.com/checkout-step-one.html`, selecting the cart once redirected the user to the login page with this message:

> Epic sadface: You can only access '/cart.html' when you are logged in.

Subsequent attempts did not reproduce the behaviour. The exact triggering sequence is unknown.

**Status:** Not reproducible; monitor during further testing.

## Results: performance_glitch_user

| ID | Area | Check | Observed result | Status |
|---|---|---|---|---|
| PERF-01 | Explored interactions | Use the application and observe navigation response. | Explored interactions worked, but a noticeable delay occurred between clicks and page loading. | Functional checks passed in explored cases; performance observation |

Response times were not measured, and the exact interactions were not individually recorded. No performance threshold is specified in the assignment. The delay is recorded as an observation rather than a confirmed performance requirement violation.

## Results: visual_user

| ID | Area | Check | Observed result | Status |
|---|---|---|---|---|
| VIS-01 | Interface layout | Observe the displayed interface. | Misaligned interface elements were observed. | Observation; functional impact unassessed |

Further visual testing was excluded from this iteration to prioritise the six functional user stories. Exact affected elements and their impact on completing workflows were not documented.

## Results: error_user

| ID | Area | Check | Expected result | Observed result | Status |
|---|---|---|---|---|---|
| ERR-01 | Checkout | Enter customer information. | First Name and Last Name accept input independently. | The original exploration grouped this with problem_user. Later automation confirmed an empty Last Name for error_user, but did not establish a First Name overwrite for that account; see the DEF-06 clarification. | Defect observed |
| ERR-02 | Checkout | Continue with incomplete customer information. | Missing required information prevents progression and an appropriate error message appears. | The application allows progression to the overview despite incomplete required information. | Defect observed |
| ERR-03 | Checkout | Select Finish on the order overview. | The order completes and a confirmation page appears. | Selecting Finish does not complete the order. | Defect observed |

Exact input values, field contents before selecting Continue, and the visible response to Finish should be recorded when preparing reproducible tickets.

The observed Finish failure occurred after reaching the overview with incomplete customer information. It has not been established whether Finish also fails after valid information or whether the failure is related to the preceding validation defect.

## Defect candidates for tickets

These identifiers are local references, not GitHub issue numbers.

| Reference | Summary | Evidence source |
|---|---|---|
| DEF-01 | Product images are replaced by a dog image for problem_user. | PROB-02 |
| DEF-02 | Product sorting does not change the order for problem_user. | PROB-03 |
| DEF-03 | Product links open incorrect detail pages for problem_user. | PROB-04, PROB-05 |
| DEF-04 | Three products cannot be added to the cart for problem_user. | PROB-06 |
| DEF-05 | Remove does not work on the Products page for problem_user. | PROB-07 |
| DEF-06 | Last Name input modifies First Name for problem_user. For error_user, the earlier exploratory note grouped the symptoms together; later automation observed Last Name remaining empty, so a First Name overwrite is not established for that account. | PROB-09, PROB-10, ERR-01 |
| DEF-07 | Checkout accepts incomplete required customer information for error_user. | ERR-02 |
| DEF-08 | Finish does not complete the order for error_user after progression with incomplete customer information. | ERR-03 |

Before publishing tickets, record missing reproduction details, including the exact clicked element, example product, entered values and screenshots where useful. Confirm repeatability for each issue. Group related examples in one ticket initially; split them if later investigation shows distinct problems.

The locked account is expected to be denied access. Differences on problem_user/error_user are recorded against normal shopping stories as seeded demo faults; they are not unexpected standard-user regressions.

## Requirement clarifications

### Empty orders

An empty cart can proceed through checkout and produce a successful order. Rejecting an empty order is a reasonable business expectation, but the assignment does not explicitly define it. Record it as a potential defect with that assumption stated.

### Product quantities

Only one unit of each product can be added. There is no quantity editor. The user stories do not explicitly require multiple units of the same product, so this is currently a limitation rather than a confirmed requirement violation.

### Payment

An order can be completed without payment selection or processing. The assignment does not explicitly require a payment integration. This behaviour alone does not establish a defect.

## Additional observations outside the primary scope

### Dynamic catalog

The following pages were explored:

- https://www.saucedemo.com/dynamic-catalog-lazy-load.html
- https://www.saucedemo.com/dynamic-catalog-spinner.html
- https://www.saucedemo.com/dynamic-catalog-slider.html

Clicks on explored product content did not open product detail pages. Similar behaviour was observed with standard_user and problem_user.

These pages are outside the current primary scope. Their intended navigation behaviour has not been established.

### PDF order generation

After completing an order with standard_user, Generate PDF order worked in the explored case. PDF content accuracy and layout were not separately assessed.

## Coverage limitations

- All six supplied account types were explored, with different depths of coverage.
- The main workflow was explored with standard_user; other accounts received targeted checks.
- Checkout completion was blocked for problem_user.
- With error_user, Finish failed after checkout allowed incomplete customer information.
- Response times for performance_glitch_user were not measured.
- Visual issues for visual_user were observed but not investigated further.
- The two unexpected login redirects could not be reproduced.
- No comprehensive browser, accessibility, security or performance testing was performed.
- No backend or direct API checks were performed.
- The duration of exploratory testing was not measured.
- Individual screenshot attachments and direct ticket links are not embedded in this exploratory report. The eight primary-scope tickets are recorded in the [final assessment](final-assessment.md); CI evidence is described in [automated test results](automated-test-results.md).

## Preliminary assessment

The main shopping workflow was usable with standard_user in the explored cases. Login validation, sorting, product navigation, cart operations, checkout calculations and order completion worked. The locked account was correctly prevented from logging in.

Account-dependent issues were observed with problem_user and error_user. These affect product presentation, sorting, navigation, cart operations, customer information handling and order completion. Slow responses were observed with performance_glitch_user, while layout issues were observed with visual_user.

The explored standard_user workflows were usable. Special demo-account faults alone do not establish that normal shopper operation is unfit for release; the limited exploration does not establish unrestricted release readiness either. The intended support scope, confirmed defects and remaining coverage limitations must be considered in the final release assessment. The completed [final assessment](final-assessment.md) uses the documented test cases and existing local/Grid results. See also the [assignment completion check](assignment-completion-check.md).
