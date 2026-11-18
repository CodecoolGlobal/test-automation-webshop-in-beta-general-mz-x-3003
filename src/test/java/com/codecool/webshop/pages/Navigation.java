package com.codecool.webshop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.TimeoutException;

public class Navigation extends BasePage {
    private final By cartLink = By.cssSelector("[data-test='shopping-cart-link']");
    private final By cartBadge = By.cssSelector("[data-test='shopping-cart-badge']");
    private final By menuButton = By.id("react-burger-menu-btn");
    private final By logoutLink = By.id("logout_sidebar_link");

    public Navigation(WebDriver driver) {
        super(driver);
    }

    public void openCart() {
        click(cartLink);
    }

    public int getCartCount() {
        waitForVisible(cartLink);
        var badges = driver.findElements(cartBadge);
        return badges.isEmpty() ? 0 : Integer.parseInt(badges.get(0).getText());
    }

    public void logout() {
        click(menuButton);
        click(logoutLink);
    }

    public boolean hasCartCount(int expected) {
        try {
            return wait.until(browser -> getCartCount() == expected);
        } catch (TimeoutException exception) {
            return false;
        }
    }
}
