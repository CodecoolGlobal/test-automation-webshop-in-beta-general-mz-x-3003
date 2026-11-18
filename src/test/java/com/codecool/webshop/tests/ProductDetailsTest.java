package com.codecool.webshop.tests;

import com.codecool.webshop.support.ProductData;
import com.codecool.webshop.support.ScreenshotOnFailure;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

public class ProductDetailsTest extends BaseTest {
    @ParameterizedTest(name = "DETAILS-01 {0}: {1} / {2} / {3}")
    @CsvSource({
            "A, standard_user, Sauce Labs Backpack, name", "A, standard_user, Sauce Labs Backpack, image",
            "B, standard_user, Sauce Labs Bike Light, name", "B, standard_user, Sauce Labs Bike Light, image",
            "C, problem_user, Sauce Labs Backpack, name", "C, problem_user, Sauce Labs Backpack, image",
            "D, problem_user, Sauce Labs Bike Light, name", "D, problem_user, Sauce Labs Bike Light, image"
    })
    @ScreenshotOnFailure
    void openSelectedProduct(String variation, String username, String product, String entryPoint) {
        loginAs(username);
        String description = productsPage.getDescription(product);
        var price = productsPage.getPrice(product);
        if (entryPoint.equals("name")) {
            productsPage.openProductByName(product);
        } else {
            productsPage.openProductByImage(product);
        }
        assertEquals(product, detailsPage.getName());
        assertAll(
                () -> assertEquals(description, detailsPage.getDescription()),
                () -> assertEquals(0, price.compareTo(detailsPage.getPrice())),
                () -> assertTrue(detailsPage.getImageSource().contains(ProductData.product(product).imagePrefix())),
                () -> assertTrue(detailsPage.isImageLoaded()));
    }

    @ParameterizedTest(name = "DETAILS-02 {0}: {1}")
    @CsvSource({"A, Sauce Labs Backpack", "B, Sauce Labs Bike Light"})
    @ScreenshotOnFailure
    void returnToProducts(String variation, String product) {
        loginAs("standard_user");
        productsPage.openProductByName(product);
        requirePrecondition(product.equals(detailsPage.getName()), "Selected product page could not be opened.");
        detailsPage.backToProducts();
        assertTrue(productsPage.isDisplayed(baseUrl));
    }
}
