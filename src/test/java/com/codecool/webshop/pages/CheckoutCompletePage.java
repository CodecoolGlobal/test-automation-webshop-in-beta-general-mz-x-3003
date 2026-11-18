package com.codecool.webshop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutCompletePage extends BasePage {
    private final By confirmation = By.cssSelector("[data-test='complete-header']");
    private final By backHomeButton = By.id("back-to-products");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return isPageDisplayed("/checkout-complete.html", "Checkout: Complete!");
    }

    public String getConfirmationMessage() {
        return text(confirmation);
    }

    public void backHome() {
        click(backHomeButton);
    }
}
