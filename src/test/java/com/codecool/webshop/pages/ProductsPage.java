package com.codecool.webshop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.math.BigDecimal;
import java.util.List;

public class ProductsPage extends BasePage {
    private final By title = By.cssSelector("[data-test='title']");
    private final By products = By.cssSelector("[data-test='inventory-item']");
    private final By names = By.cssSelector("[data-test='inventory-item-name']");
    private final By prices = By.cssSelector("[data-test='inventory-item-price']");
    private final By description = By.cssSelector("[data-test='inventory-item-desc']");
    private final By sortDropdown = By.cssSelector("[data-test='product-sort-container']");
    private final By addButton = By.cssSelector("button[data-test^='add-to-cart-']");
    private final By removeButton = By.cssSelector("button[data-test^='remove-']");

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed(String baseUrl) {
        try {
            return wait.until(ExpectedConditions.and(
                    ExpectedConditions.urlToBe(baseUrl + "/inventory.html"),
                    ExpectedConditions.textToBe(title, "Products"),
                    ExpectedConditions.visibilityOfElementLocated(products)));
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public List<String> getProductNames() {
        waitForVisible(products);
        return texts(names);
    }

    public List<BigDecimal> getProductPrices() {
        waitForVisible(products);
        return texts(prices).stream().map(this::amount).toList();
    }

    public String getDescription(String productName) {
        return productItem(productName).findElement(description).getText();
    }

    public BigDecimal getPrice(String productName) {
        return amount(productItem(productName).findElement(prices).getText());
    }

    public String getImageSource(String productName) {
        return productItem(productName).findElement(By.tagName("img")).getDomProperty("src");
    }

    public void sortBy(String option) {
        new Select(waitForVisible(sortDropdown)).selectByVisibleText(option);
    }

    public void openProductByName(String productName) {
        productItem(productName).findElement(names).click();
    }

    public void openProductByImage(String productName) {
        productItem(productName).findElement(By.tagName("img")).click();
    }

    public void addToCart(String productName) {
        productItem(productName).findElement(addButton).click();
    }

    public void removeFromCart(String productName) {
        productItem(productName).findElement(removeButton).click();
    }

    public boolean hasNameOrder(List<String> expected) {
        try {
            return wait.until(browser -> getProductNames().equals(expected));
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public boolean hasPriceOrder(List<BigDecimal> expected) {
        try {
            return wait.until(browser -> getProductPrices().equals(expected));
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public boolean isImageLoaded(String productName) {
        try {
            return wait.until(browser -> {
                var image = productItem(productName).findElement(By.tagName("img"));
                return "true".equals(image.getDomProperty("complete"))
                        && Integer.parseInt(image.getDomProperty("naturalWidth")) > 0;
            });
        } catch (TimeoutException exception) {
            return false;
        }
    }
}
