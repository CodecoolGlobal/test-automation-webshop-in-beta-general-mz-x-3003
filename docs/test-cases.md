# Webshop in Beta – Test Cases

## Scope and execution conventions

These test case specifications cover the six user stories defined in the assignment. Each case describes one behaviour. Every data variation runs independently and receives a separate result. This document does not record completed test executions.

- Start each variation in a fresh browser session.
- Read the password from the `SAUCE_PASSWORD` environment variable.
- Establish login and cart preconditions independently for each variation.
- Locked accounts must be rejected. Special fault-injection accounts are checked against normal shopping expectations to demonstrate seeded faults; interpret their failures separately in the report.
- Record actual results, status and evidence in the execution report.
- Known defects remain failures when expectations are not met.
- **High priority:** authentication, cart contents and purchase completion.
- **Medium priority:** product presentation, sorting and supporting navigation.

## Account roles and expected results

All 55 variations remain in one suite and run together locally and on Grid. No tag filter, disabled test or expected-failure inversion is introduced.

| Account | Role in this assignment | Interpretation |
|---|---|---|
| standard_user | Baseline shopper | Normal shopping workflows should meet the documented business expectations. |
| locked_out_user | Deliberately restricted account | Denying login is correct behaviour; LOGIN-03 passes when access is refused with the lockout message. |
| problem_user / error_user | Fault-injection demo accounts | The suite checks the same normal shopping expectations to expose seeded demo faults. A failure is a demonstrated business deviation, not proof of an unintended production regression. |
| performance_glitch_user / visual_user | Exploratory-only special profiles | Slowness and layout differences were observed; they are not part of the current automated suite. |

The assignment asks testers to choose account coverage and evaluate the six shopping stories. Deliberately injected faults can be reported for this exercise, but their origin and affected account must be explicit. They do not, by themselves, justify rejecting standard-user operation. A user name alone is not the specification; lockout has a distinct authorization expectation.

The current public upstream source corroborates the profile branches: [login](https://github.com/saucelabs/sample-app-web/blob/main/src/pages/Login.jsx), [inventory](https://github.com/saucelabs/sample-app-web/blob/main/src/pages/Inventory.jsx), [product actions](https://github.com/saucelabs/sample-app-web/blob/main/src/components/InventoryListItem.jsx), [checkout inputs](https://github.com/saucelabs/sample-app-web/blob/main/src/pages/CheckOutStepOne.jsx) and [Finish](https://github.com/saucelabs/sample-app-web/blob/main/src/pages/CheckOutStepTwo.jsx). These are current upstream files, not an identified commit of the November 18 public deployment.

## Test cases

| ID | User story | Title | Priority | Preconditions | Test data and variations | Steps | Expected result | Notes |
|---|---|---|---|---|---|---|---|---|
| **LOGIN-01** | US-01 – Log in | Log in with valid credentials | High | Login page open; user logged out. | **A:** `standard_user`<br>**B:** `problem_user`<br>**C:** `error_user`<br>All use `SAUCE_PASSWORD`. | 1. Enter the specified username and password.<br>2. Select Login. | Products page opens and the product list is visible. | Each account is a separate execution. |
| **LOGIN-02** | US-01 – Log in | Reject invalid or incomplete credentials | High | Login page open; user logged out. | **A:** `standard_user` + intentionally incorrect password.<br>**B:** Empty username + `SAUCE_PASSWORD`.<br>**C:** `standard_user` + empty password.<br>**D:** Nonexistent username + `SAUCE_PASSWORD`. | 1. Fill in credentials specified by the variation.<br>2. Select Login. | Login is rejected; login page remains displayed; a visible error identifies missing credentials or an invalid credential combination, as applicable. | Each credential combination is a separate execution. |
| **LOGIN-03** | US-01 – Log in | Reject a locked account | High | Login page open; user logged out. | Username: `locked_out_user`.<br>Password: `SAUCE_PASSWORD`. | 1. Enter the credentials.<br>2. Select Login. | User remains on login page.<br>Message: `Epic sadface: Sorry, this user has been locked out.` | — |
| **LOGOUT-01** | US-02 – Log out | Log out of an authenticated session | High | User logged in; Products page open. | **A:** `standard_user`.<br>**B:** `problem_user`. | 1. Open the application menu.<br>2. Select Logout. | Login page and login form are displayed. | Each account is a separate execution. |
| **LOGOUT-02** | US-02 – Log out | Reject direct access to protected pages after logout | High | User previously logged in as `standard_user`; a valid product details URL was recorded; user has logged out. | **A:** `/inventory.html`.<br>**B:** Recorded product details URL. | 1. Navigate directly to the specified URL. | Protected content is not displayed; user is redirected to login; a login-required error is visible. | Each target URL is a separate execution. |
| **PRODUCTS-01** | US-03 – View an ordered product list | Display complete and consistent product information | Medium | User logged in; Products page open. | **A:** `standard_user`.<br>**B:** `problem_user`.<br>Reference fixture: six expected products with names, descriptions, prices and corresponding images. | 1. Inspect all product cards.<br>2. Compare names, descriptions, prices and images with the reference fixture. | All six expected products appear without duplicates; every card has the expected name, description and price; each image loads and corresponds to its product. | Establish and review the reference fixture before automation. Checking only that an image element exists does not verify image correctness. |
| **PRODUCTS-02** | US-03 – View an ordered product list | Sort products by the selected criterion | Medium | User logged in; Products page open. | Run all four options with both `standard_user` and `problem_user`:<br>**A:** Name (A to Z).<br>**B:** Name (Z to A).<br>**C:** Price (low to high).<br>**D:** Price (high to low). | 1. For A-to-Z, first select Z-to-A and confirm that descending order was established.<br>2. Select the sorting option.<br>3. Read all displayed product names or numeric prices. | Complete sequence follows the selected ascending or descending order; all products remain present. Equal prices may appear in either relative order. | Eight executions: two accounts × four options. If Z-to-A preparation fails, the A-to-Z variation is blocked with PRECONDITION FAILED; an unchanged default A-to-Z list is not proof that sorting works. |
| **DETAILS-01** | US-04 – View individual product details | Open the selected product's details | Medium | User logged in; Products page open. | Account–product pairs:<br>**A:** `standard_user` / Sauce Labs Backpack.<br>**B:** `standard_user` / Sauce Labs Bike Light.<br>**C:** `problem_user` / Sauce Labs Backpack.<br>**D:** `problem_user` / Sauce Labs Bike Light.<br>Execute each pair using both entry points: **name** and **image**. | 1. Record the selected product's name, description and price from the list.<br>2. Open it through the specified entry point. | Selected product's details page opens; name, description and price match the selection; image corresponds to that product. | Eight executions: four account–product pairs × two entry points. |
| **DETAILS-02** | US-04 – View individual product details | Return from product details to the product list | Medium | User logged in as `standard_user`. | **A:** Sauce Labs Backpack.<br>**B:** Sauce Labs Bike Light. | 1. Open the specified product from the list.<br>2. Select Back to products. | Products page opens and the product list is visible. | Each product is a separate execution. |
| **CART-01** | US-05 – Add products to the cart | Add selected products and update the cart badge | High | User logged in; cart empty; Products page open. | **A:** `standard_user` / Sauce Labs Backpack.<br>**B:** `standard_user` / Sauce Labs Backpack + Sauce Labs Bike Light.<br>**C:** `problem_user` / Sauce Labs Bolt T-Shirt.<br>**D:** `problem_user` / Sauce Labs Fleece Jacket.<br>**E:** `problem_user` / Test.allTheThings() T-Shirt (Red). | 1. Record the listed price of each selected product.<br>2. Select Add to cart for each.<br>3. Check the cart badge.<br>4. Open the cart. | Each selected product appears exactly once with matching name and price; no unselected products appear; badge equals the number of added products. | Each row of test data is a separate execution. |
| **CART-02** | US-05 – Add products to the cart | Remove a selected product | High | User logged in; cart contains Sauce Labs Backpack and Sauce Labs Bike Light. | **A:** `standard_user` / Products page.<br>**B:** `standard_user` / Cart page.<br>**C:** `problem_user` / Products page.<br>**D:** `problem_user` / Cart page. | 1. Open the specified removal location.<br>2. Select Remove for Sauce Labs Backpack.<br>3. Open or remain on the cart page. | Backpack is absent; Bike Light remains with its original price; badge displays 1. | Confirm both setup products can be added for the account. Report setup failure separately from removal failure. |
| **CART-03** | US-05 – Add products to the cart | Preserve cart contents during navigation | High | Logged in as `standard_user`; cart contains Sauce Labs Backpack and Sauce Labs Bike Light. | The two precondition products. | 1. Open the cart.<br>2. Select Continue Shopping.<br>3. Open a product's details page.<br>4. Return to Products.<br>5. Open the cart again. | Both original products remain with unchanged prices; no additional product appears; badge displays 2. | — |
| **CHECKOUT-01** | US-06 – Complete checkout | Handle required customer information correctly | High | User logged in; cart contains Sauce Labs Backpack; checkout customer information page open. | Valid details: First Name `Alex`, Last Name `Tester`, Postal Code `12345`.<br>**A:** `standard_user` / all fields empty → stay on information page.<br>**B:** `standard_user` / First Name empty, others filled → stay.<br>**C:** `standard_user` / Last Name empty, others filled → stay.<br>**D:** `standard_user` / Postal Code empty, others filled → stay.<br>**E:** `error_user` / Last Name empty, others filled → stay.<br>**F:** `problem_user` / attempt valid details → overview.<br>**G:** `error_user` / attempt valid details → overview. | 1. Enter specified values in First Name, Last Name and Postal Code, in that order.<br>2. Check each field retains its intended value without modifying another field.<br>3. Select Continue. | Fields accept and retain input independently. Missing required information prevents progression and produces a relevant error. Complete valid information allows progression to the overview. | Each variation is independent. If a field cannot be populated correctly, record that failure. Subsequent progression does not prove acceptance of valid information. |
| **CHECKOUT-02** | US-06 – Complete checkout | Display correct products and order amounts | High | Logged in as `standard_user`; selected products added; valid customer information entered. | **A:** Sauce Labs Backpack.<br>**B:** Sauce Labs Backpack + Sauce Labs Bike Light. | 1. Continue to the overview.<br>2. Compare displayed products and prices with selections.<br>3. Calculate the sum of product prices.<br>4. Compare subtotal, displayed tax and total. | Overview contains exactly the selected products with matching prices; subtotal equals their price sum; total equals subtotal plus displayed tax. | Checks arithmetic consistency. The required tax rate is unspecified and is not independently validated. |
| **CHECKOUT-03** | US-06 – Complete checkout | Complete an order and clear the cart | High | User logged in; cart contains Sauce Labs Backpack; overview reached with valid required customer information. | **A:** `standard_user`.<br>**B:** `error_user`. | 1. Select Finish.<br>2. Check the completion page.<br>3. Select Back Home.<br>4. Open the cart. | Order completion confirmation appears; Back Home opens Products; cart is empty; cart badge is absent. | If valid information cannot be established, this case is blocked by the input defect. The observed Finish failure after incomplete information must retain that different precondition in its defect ticket. |
| **CHECKOUT-04** | US-06 – Complete checkout | Cancel checkout without losing cart contents | High | Logged in as `standard_user`; cart contains Sauce Labs Backpack. | **A:** Cancel on customer information page.<br>**B:** Cancel on order overview page. | 1. Start checkout.<br>2. Reach the specified point, entering valid information if required.<br>3. Select Cancel.<br>4. Open the cart. | Information-page Cancel returns to Cart; overview-page Cancel returns to Products. No completion confirmation appears; Backpack remains with its original price; badge displays 1. | Each cancellation point is a separate execution. |

## Execution and defect traceability

- Every execution result identifies the test case and its data variation.
- Failed results link to the applicable GitHub issue.
- Behaviour failures, setup errors and blocked cases are distinguished.
- Screenshots and useful diagnostics are preserved for failures.
- Planned cases are not marked executed based solely on exploratory notes.

## Deferred scope

- Dynamic catalog pages.
- Detailed visual testing.
- Measured performance testing.
- PDF content and layout verification.
- Payment integration.
- Multiple units of the same product.
- Empty-order acceptance, pending clarification of the business rule.

## Automated implementation

All 16 specifications have JUnit implementations. Implementation does not imply a passing result; execution outcomes are reported separately.

| Test case | Class and method | Independent executions |
|---|---|---|
| LOGIN-01 | LoginTest.loginWithValidCredentials | 3 |
| LOGIN-02 | LoginTest.rejectInvalidCredentials | 4 |
| LOGIN-03 | LoginTest.rejectLockedAccount | 1 |
| LOGOUT-01 | LogoutTest.logout | 2 |
| LOGOUT-02 | LogoutTest.rejectProtectedPagesAfterLogout | 2 |
| PRODUCTS-01 | ProductsTest.displayProductInformation | 2 |
| PRODUCTS-02 | ProductsTest.sortProducts | 8 |
| DETAILS-01 | ProductDetailsTest.openSelectedProduct | 8 |
| DETAILS-02 | ProductDetailsTest.returnToProducts | 2 |
| CART-01 | CartTest.addProducts | 5 |
| CART-02 | CartTest.removeProduct | 4 |
| CART-03 | CartTest.preserveCartDuringNavigation | 1 |
| CHECKOUT-01 | CheckoutTest.handleRequiredInformation | 7 |
| CHECKOUT-02 | CheckoutTest.displayCorrectOrderAmounts | 2 |
| CHECKOUT-03 | CheckoutTest.completeOrderAndClearCart | 2 |
| CHECKOUT-04 | CheckoutTest.cancelWithoutLosingCart | 2 |
| **Total** | **16 test methods** | **55** |

A checkout blocked by failed UI preparation is reported as an error with a precondition diagnostic, not a passed test or a silent skip. Reference product data is stored in ProductData. Image checks compare the expected asset prefix and loaded image dimensions, not full visual appearance.
