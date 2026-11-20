package com.codecool.webshop.tests;

import com.codecool.webshop.support.ProductData;
import com.codecool.webshop.support.ScreenshotOnFailure;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CheckoutTest extends BaseTest {
    @ParameterizedTest(name = "CHECKOUT-01 {0}: {1}")
    @CsvSource({
            "A, standard_user, '', '', '', First Name is required",
            "B, standard_user, '', Tester, 12345, First Name is required",
            "C, standard_user, Alex, '', 12345, Last Name is required",
            "D, standard_user, Alex, Tester, '', Postal Code is required",
            "E, error_user, Alex, '', 12345, Last Name is required",
            "F, problem_user, Alex, Tester, 12345, overview",
            "G, error_user, Alex, Tester, 12345, overview"
    })
    @ScreenshotOnFailure
    void handleRequiredInformation(String variation, String username, String firstName,
                                   String lastName, String postalCode, String expected) {
        prepareCheckout(username, ProductData.BACKPACK);
        informationPage.fillInformation(firstName, lastName, postalCode);
        assertAll("Each field retains its independent value",
                () -> assertEquals(firstName, informationPage.getFirstName(), "First Name"),
                () -> assertEquals(lastName, informationPage.getLastName(), "Last Name"),
                () -> assertEquals(postalCode, informationPage.getPostalCode(), "Postal Code"));
        informationPage.continueCheckout();
        if (expected.equals("overview")) {
            assertTrue(overviewPage.isDisplayed(), "Valid information did not lead to the overview");
        } else {
            assertTrue(informationPage.hasErrorMessage(expected), "Missing-field validation was not displayed");
            assertTrue(informationPage.isDisplayed());
        }
    }

    @ParameterizedTest(name = "CHECKOUT-02 {0}: {1}")
    @CsvSource({"A, Sauce Labs Backpack", "B, Sauce Labs Backpack;Sauce Labs Bike Light"})
    @ScreenshotOnFailure
    void displayCorrectOrderAmounts(String variation, String productNames) {
        List<String> selected = List.of(productNames.split(";"));
        prepareCart("standard_user", selected.toArray(String[]::new));
        var expectedPrices = selected.stream().map(cartPage::getPrice).toList();
        cartPage.checkout();
        requirePrecondition(informationPage.isDisplayed(), "Customer information page was not reached.");
        informationPage.fillInformation("Alex", "Tester", "12345");
        requirePrecondition("Alex".equals(informationPage.getFirstName())
                        && "Tester".equals(informationPage.getLastName())
                        && "12345".equals(informationPage.getPostalCode()),
                "Valid customer information could not be retained.");
        informationPage.continueCheckout();
        requirePrecondition(overviewPage.isDisplayed(), "Overview could not be reached.");
        assertEquals(selected.stream().sorted().toList(), overviewPage.getProductNames().stream().sorted().toList());
        for (int i = 0; i < selected.size(); i++) {
            assertEquals(0, expectedPrices.get(i).compareTo(overviewPage.getPrice(selected.get(i))));
        }
        BigDecimal expectedSubtotal = expectedPrices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, expectedSubtotal.compareTo(overviewPage.getSubtotal()), "Incorrect subtotal");
        assertTrue(overviewPage.getTax().signum() >= 0, "Tax cannot be negative");
        assertEquals(0, overviewPage.getSubtotal().add(overviewPage.getTax())
                .compareTo(overviewPage.getTotal()), "Total differs from subtotal plus displayed tax");
    }

    @ParameterizedTest(name = "CHECKOUT-03 {0}: {1}")
    @CsvSource({"A, standard_user", "B, error_user"})
    @ScreenshotOnFailure
    void completeOrderAndClearCart(String variation, String username) {
        prepareOverview(username, ProductData.BACKPACK);
        overviewPage.finish();
        assertTrue(completePage.isDisplayed(), "Finish did not open the completion page");
        assertEquals("Thank you for your order!", completePage.getConfirmationMessage());
        assertTrue(navigation.hasCartCount(0), "Cart badge was not cleared after Finish");
        completePage.backHome();
        assertTrue(productsPage.isDisplayed(baseUrl));
        navigation.openCart();
        assertTrue(cartPage.isDisplayed());
        assertTrue(cartPage.hasProducts(List.of()), "Cart is not empty after completing an order");
        assertTrue(navigation.hasCartCount(0));
    }

    @ParameterizedTest(name = "CHECKOUT-04 {0}: {1}")
    @CsvSource({"A, information", "B, overview"})
    @ScreenshotOnFailure
    void cancelWithoutLosingCart(String variation, String cancellationPoint) {
        if (cancellationPoint.equals("information")) {
            prepareCheckout("standard_user", ProductData.BACKPACK);
        } else {
            prepareOverview("standard_user", ProductData.BACKPACK);
        }
        if (cancellationPoint.equals("information")) {
            informationPage.cancel();
            assertTrue(cartPage.isDisplayed(), "Information-page Cancel must return to Cart");
        } else {
            overviewPage.cancel();
            assertTrue(productsPage.isDisplayed(baseUrl), "Overview-page Cancel must return to Products");
        }
        assertFalse(driver.getCurrentUrl().contains("checkout"));
        navigation.openCart();
        assertTrue(cartPage.isDisplayed());
        assertTrue(cartPage.hasProducts(List.of(ProductData.BACKPACK)));
        assertEquals(0, ProductData.product(ProductData.BACKPACK).price()
                .compareTo(cartPage.getPrice(ProductData.BACKPACK)));
        assertTrue(navigation.hasCartCount(1));
    }
}
