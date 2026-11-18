package com.codecool.webshop.tests;

import com.codecool.webshop.support.ScreenshotOnFailure;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

public class LoginTest extends BaseTest {
    @ParameterizedTest(name = "LOGIN-01 {0}: {1}")
    @CsvSource({"A, standard_user", "B, problem_user", "C, error_user"})
    @ScreenshotOnFailure
    void loginWithValidCredentials(String variation, String username) {
        loginPage.open(baseUrl);
        loginPage.login(username, password);
        assertTrue(productsPage.isDisplayed(baseUrl),
                () -> "Expected Products page and a visible product; URL: " + driver.getCurrentUrl());
    }

    @ParameterizedTest(name = "LOGIN-02 {0}: {1}")
    @CsvSource({
            "A, incorrect password, standard_user, wrong, Username and password do not match",
            "B, missing username, '', valid, Username is required",
            "C, missing password, standard_user, empty, Password is required",
            "D, nonexistent account, nonexistent_webshop_test_user_73, valid, Username and password do not match"
    })
    @ScreenshotOnFailure
    void rejectInvalidCredentials(String variation, String description, String username,
                                  String passwordType, String expectedMessage) {
        String enteredPassword = switch (passwordType) {
            case "valid" -> password;
            case "empty" -> "";
            default -> password + "-incorrect";
        };
        loginPage.open(baseUrl);
        loginPage.login(username, enteredPassword);
        assertTrue(loginPage.getErrorMessage().contains(expectedMessage));
        assertTrue(loginPage.isDisplayed());
        assertFalse(driver.getCurrentUrl().contains("inventory.html"));
    }

    @Test
    @DisplayName("LOGIN-03: Locked account cannot log in")
    @ScreenshotOnFailure
    void rejectLockedAccount() {
        loginPage.open(baseUrl);
        loginPage.login("locked_out_user", password);
        assertEquals("Epic sadface: Sorry, this user has been locked out.", loginPage.getErrorMessage());
        assertTrue(loginPage.isDisplayed());
        assertFalse(driver.getCurrentUrl().contains("inventory.html"));
    }
}
