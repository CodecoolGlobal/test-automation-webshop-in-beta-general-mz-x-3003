package com.codecool.webshop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void fill(By locator, String value) {
        WebElement input = waitForVisible(locator);
        input.clear();
        input.sendKeys(value);
    }

    protected String text(By locator) {
        return waitForVisible(locator).getText();
    }

    protected List<String> texts(By locator) {
        return driver.findElements(locator).stream().map(WebElement::getText).toList();
    }

    protected BigDecimal amount(String text) {
        return new BigDecimal(text.substring(text.indexOf('$') + 1).trim());
    }

    protected boolean isPageDisplayed(String path, String expectedTitle) {
        try {
            return wait.until(ExpectedConditions.and(
                    ExpectedConditions.urlContains(path),
                    ExpectedConditions.textToBe(By.cssSelector("[data-test='title']"), expectedTitle)));
        } catch (TimeoutException exception) {
            return false;
        }
    }

    protected WebElement productItem(String productName) {
        return wait.until(browser -> browser.findElements(By.cssSelector("[data-test='inventory-item']"))
                .stream()
                .filter(item -> item.findElement(By.cssSelector("[data-test='inventory-item-name']"))
                        .getText().equals(productName))
                .findFirst().orElse(null));
    }
}
