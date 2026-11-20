package com.codecool.webshop.tests;

import com.codecool.webshop.support.ProductData;
import com.codecool.webshop.support.ScreenshotOnFailure;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;

public class ProductsTest extends BaseTest {
    @ParameterizedTest(name = "PRODUCTS-01 {0}: {1}")
    @CsvSource({"A, standard_user", "B, problem_user"})
    @ScreenshotOnFailure
    void displayProductInformation(String variation, String username) {
        loginAs(username);
        assertEquals(ProductData.names().stream().sorted().toList(),
                productsPage.getProductNames().stream().sorted().toList());
        for (ProductData.Product product : ProductData.PRODUCTS) {
            assertAll(product.name(),
                    () -> assertEquals(product.description(), productsPage.getDescription(product.name())),
                    () -> assertEquals(0, product.price().compareTo(productsPage.getPrice(product.name()))),
                    () -> assertTrue(productsPage.getImageSource(product.name()).contains(product.imagePrefix()),
                            "Image does not match the reference product asset"),
                    () -> assertTrue(productsPage.isImageLoaded(product.name()), "Image is not loaded"));
        }
    }

    @ParameterizedTest(name = "PRODUCTS-02 {0}: {1} / {2}")
    @CsvSource({
            "A, standard_user, Name (A to Z)", "B, standard_user, Name (Z to A)",
            "C, standard_user, Price (low to high)", "D, standard_user, Price (high to low)",
            "A, problem_user, Name (A to Z)", "B, problem_user, Name (Z to A)",
            "C, problem_user, Price (low to high)", "D, problem_user, Price (high to low)"
    })
    @ScreenshotOnFailure
    void sortProducts(String variation, String username, String option) {
        loginAs(username);
        var originalNames = productsPage.getProductNames();
        if (option.equals("Name (A to Z)")) {
            var descending = new ArrayList<>(originalNames);
            descending.sort(Comparator.reverseOrder());
            productsPage.sortBy("Name (Z to A)");
            requirePrecondition(productsPage.hasNameOrder(descending),
                    "Cannot assess A-to-Z sorting: the opposite starting order could not be established.");
        }
        productsPage.sortBy(option);
        if (option.startsWith("Name")) {
            var expected = new ArrayList<>(originalNames);
            expected.sort(option.equals("Name (A to Z)") ? Comparator.naturalOrder() : Comparator.reverseOrder());
            assertTrue(productsPage.hasNameOrder(expected), "Products are not sorted by the selected name order");
        } else {
            var expected = new ArrayList<BigDecimal>(ProductData.PRODUCTS.stream()
                    .map(ProductData.Product::price).toList());
            expected.sort(option.equals("Price (low to high)") ? Comparator.naturalOrder() : Comparator.reverseOrder());
            assertTrue(productsPage.hasPriceOrder(expected), "Products are not sorted by the selected price order");
        }
        assertEquals(originalNames.stream().sorted().toList(),
                productsPage.getProductNames().stream().sorted().toList(), "Sorting changed the product set");
    }
}
