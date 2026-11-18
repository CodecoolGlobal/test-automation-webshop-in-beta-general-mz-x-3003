package com.codecool.webshop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.TimeoutException;

import java.math.BigDecimal;
import java.util.List;

public class CartPage extends BasePage {
    private final By cartList = By.cssSelector("[data-test='cart-list']");
    private final By names = By.cssSelector("[data-test='inventory-item-name']");
    private final By price = By.cssSelector("[data-test='inventory-item-price']");
    private final By removeButton = By.cssSelector("button[data-test^='remove-']");
    private final By continueButton = By.id("continue-shopping");
    private final By checkoutButton = By.id("checkout");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return isPageDisplayed("/cart.html", "Your Cart");
    }

    public List<String> getProductNames() {
        waitForVisible(cartList);
        return texts(names);
    }

    public BigDecimal getPrice(String productName) {
        return amount(productItem(productName).findElement(price).getText());
    }

    public void removeProduct(String productName) {
        productItem(productName).findElement(removeButton).click();
    }

    public void continueShopping() {
        click(continueButton);
    }

    public void checkout() {
        click(checkoutButton);
    }

    public boolean hasProducts(List<String> expected) {
        waitForVisible(cartList);
        var sortedExpected = expected.stream().sorted().toList();
        try {
            return wait.until(browser -> getProductNames().stream().sorted().toList().equals(sortedExpected));
        } catch (TimeoutException exception) {
            return false;
        }
    }
}
