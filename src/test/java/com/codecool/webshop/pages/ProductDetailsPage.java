package com.codecool.webshop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.TimeoutException;

import java.math.BigDecimal;

public class ProductDetailsPage extends BasePage {
    private final By name = By.cssSelector("[data-test='inventory-item-name']");
    private final By description = By.cssSelector("[data-test='inventory-item-desc']");
    private final By price = By.cssSelector("[data-test='inventory-item-price']");
    private final By image = By.cssSelector(".inventory_details_img");
    private final By backButton = By.id("back-to-products");
    private final By addButton = By.id("add-to-cart");
    private final By removeButton = By.id("remove");

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
    }

    public String getName() {
        waitForVisible(backButton);
        return text(name);
    }

    public String getDescription() {
        return text(description);
    }

    public BigDecimal getPrice() {
        return amount(text(price));
    }

    public String getImageSource() {
        return waitForVisible(image).getDomProperty("src");
    }

    public void backToProducts() {
        click(backButton);
    }

    public void addToCart() {
        click(addButton);
    }

    public void removeFromCart() {
        click(removeButton);
    }

    public boolean isImageLoaded() {
        try {
            return wait.until(browser -> "true".equals(driver.findElement(image).getDomProperty("complete"))
                    && Integer.parseInt(driver.findElement(image).getDomProperty("naturalWidth")) > 0);
        } catch (TimeoutException exception) {
            return false;
        }
    }
}
