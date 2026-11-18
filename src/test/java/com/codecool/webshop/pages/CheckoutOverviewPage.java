package com.codecool.webshop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.math.BigDecimal;
import java.util.List;

public class CheckoutOverviewPage extends BasePage {
    private final By cartList = By.cssSelector("[data-test='cart-list']");
    private final By names = By.cssSelector("[data-test='inventory-item-name']");
    private final By price = By.cssSelector("[data-test='inventory-item-price']");
    private final By subtotal = By.cssSelector("[data-test='subtotal-label']");
    private final By tax = By.cssSelector("[data-test='tax-label']");
    private final By total = By.cssSelector("[data-test='total-label']");
    private final By finishButton = By.id("finish");
    private final By cancelButton = By.id("cancel");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return isPageDisplayed("/checkout-step-two.html", "Checkout: Overview");
    }

    public List<String> getProductNames() {
        waitForVisible(cartList);
        return texts(names);
    }

    public BigDecimal getPrice(String productName) {
        return amount(productItem(productName).findElement(price).getText());
    }

    public BigDecimal getSubtotal() {
        return amount(text(subtotal));
    }

    public BigDecimal getTax() {
        return amount(text(tax));
    }

    public BigDecimal getTotal() {
        return amount(text(total));
    }

    public void finish() {
        click(finishButton);
    }

    public void cancel() {
        click(cancelButton);
    }
}
