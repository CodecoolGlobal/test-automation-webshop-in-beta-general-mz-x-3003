package com.codecool.webshop.tests;

import com.codecool.webshop.support.ProductData;
import com.codecool.webshop.support.ScreenshotOnFailure;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CartTest extends BaseTest {
    @ParameterizedTest(name = "CART-01 {0}: {1} / {2}")
    @CsvSource({
            "A, standard_user, Sauce Labs Backpack",
            "B, standard_user, Sauce Labs Backpack;Sauce Labs Bike Light",
            "C, problem_user, Sauce Labs Bolt T-Shirt",
            "D, problem_user, Sauce Labs Fleece Jacket",
            "E, problem_user, Test.allTheThings() T-Shirt (Red)"
    })
    @ScreenshotOnFailure
    void addProducts(String variation, String username, String productNames) {
        loginAs(username);
        requirePrecondition(navigation.getCartCount() == 0, "Fresh-session cart is not empty.");
        List<String> selected = List.of(productNames.split(";"));
        var prices = new LinkedHashMap<String, BigDecimal>();
        for (String product : selected) {
            prices.put(product, productsPage.getPrice(product));
            productsPage.addToCart(product);
        }
        navigation.openCart();
        assertTrue(cartPage.isDisplayed());
        assertAll("Selected products were added",
                () -> assertTrue(cartPage.hasProducts(selected), "Cart contents do not match the selected products"),
                () -> assertTrue(navigation.hasCartCount(selected.size()),
                        "Cart badge did not reflect the selected products"));
        prices.forEach((product, price) -> assertEquals(0, price.compareTo(cartPage.getPrice(product)), product));
    }

    @ParameterizedTest(name = "CART-02 {0}: {1} / {2}")
    @CsvSource({"A, standard_user, products", "B, standard_user, cart",
            "C, problem_user, products", "D, problem_user, cart"})
    @ScreenshotOnFailure
    void removeProduct(String variation, String username, String location) {
        prepareCart(username, ProductData.BACKPACK, ProductData.BIKE_LIGHT);
        BigDecimal remainingPrice = cartPage.getPrice(ProductData.BIKE_LIGHT);
        if (location.equals("products")) {
            cartPage.continueShopping();
            requirePrecondition(productsPage.isDisplayed(baseUrl), "Could not return to Products before removal.");
            productsPage.removeFromCart(ProductData.BACKPACK);
            navigation.openCart();
        } else {
            cartPage.removeProduct(ProductData.BACKPACK);
        }
        assertTrue(cartPage.isDisplayed());
        assertTrue(cartPage.hasProducts(List.of(ProductData.BIKE_LIGHT)), "Removal changed the wrong cart contents");
        assertEquals(0, remainingPrice.compareTo(cartPage.getPrice(ProductData.BIKE_LIGHT)));
        assertTrue(navigation.hasCartCount(1));
    }

    @Test
    @DisplayName("CART-03: Preserve cart contents during navigation")
    @ScreenshotOnFailure
    void preserveCartDuringNavigation() {
        prepareCart("standard_user", ProductData.BACKPACK, ProductData.BIKE_LIGHT);
        BigDecimal backpackPrice = cartPage.getPrice(ProductData.BACKPACK);
        BigDecimal lightPrice = cartPage.getPrice(ProductData.BIKE_LIGHT);
        cartPage.continueShopping();
        requirePrecondition(productsPage.isDisplayed(baseUrl), "Could not continue shopping.");
        productsPage.openProductByName(ProductData.BACKPACK);
        requirePrecondition(ProductData.BACKPACK.equals(detailsPage.getName()), "Could not open product details.");
        detailsPage.backToProducts();
        requirePrecondition(productsPage.isDisplayed(baseUrl), "Could not return from product details.");
        navigation.openCart();
        assertTrue(cartPage.isDisplayed());
        assertTrue(cartPage.hasProducts(List.of(ProductData.BACKPACK, ProductData.BIKE_LIGHT)));
        assertEquals(0, backpackPrice.compareTo(cartPage.getPrice(ProductData.BACKPACK)));
        assertEquals(0, lightPrice.compareTo(cartPage.getPrice(ProductData.BIKE_LIGHT)));
        assertTrue(navigation.hasCartCount(2));
    }
}
