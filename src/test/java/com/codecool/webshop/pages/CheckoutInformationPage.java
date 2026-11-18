package com.codecool.webshop.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CheckoutInformationPage extends BasePage {
    private final By firstNameInput = By.id("first-name");
    private final By lastNameInput = By.id("last-name");
    private final By postalCodeInput = By.id("postal-code");
    private final By continueButton = By.id("continue");
    private final By cancelButton = By.id("cancel");
    private final By errorMessage = By.cssSelector("[data-test='error']");

    public CheckoutInformationPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return isPageDisplayed("/checkout-step-one.html", "Checkout: Your Information");
    }

    public void fillInformation(String firstName, String lastName, String postalCode) {
        fill(firstNameInput, firstName);
        fill(lastNameInput, lastName);
        fill(postalCodeInput, postalCode);
    }

    public String getFirstName() {
        return waitForVisible(firstNameInput).getDomProperty("value");
    }

    public String getLastName() {
        return waitForVisible(lastNameInput).getDomProperty("value");
    }

    public String getPostalCode() {
        return waitForVisible(postalCodeInput).getDomProperty("value");
    }

    public void continueCheckout() {
        click(continueButton);
    }

    public void cancel() {
        click(cancelButton);
    }

    public String getErrorMessage() {
        return text(errorMessage);
    }

    public boolean hasErrorMessage(String expected) {
        try {
            return wait.until(ExpectedConditions.textToBePresentInElementLocated(errorMessage, expected));
        } catch (TimeoutException exception) {
            return false;
        }
    }
}
