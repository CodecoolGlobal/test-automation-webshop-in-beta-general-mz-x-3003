package com.codecool.webshop.tests;

import com.codecool.webshop.support.ProductData;
import com.codecool.webshop.support.ScreenshotOnFailure;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

public class LogoutTest extends BaseTest {
    @ParameterizedTest(name = "LOGOUT-01 {0}: {1}")
    @CsvSource({"A, standard_user", "B, problem_user"})
    @ScreenshotOnFailure
    void logout(String variation, String username) {
        loginAs(username);
        navigation.logout();
        assertTrue(loginPage.isDisplayed());
        assertFalse(driver.getCurrentUrl().contains("inventory.html"));
    }

    @ParameterizedTest(name = "LOGOUT-02 {0}: {1}")
    @CsvSource({"A, inventory", "B, product details"})
    @ScreenshotOnFailure
    void rejectProtectedPagesAfterLogout(String variation, String target) {
        loginAs("standard_user");
        driver.get(baseUrl + ProductData.BACKPACK_PATH);
        requirePrecondition(ProductData.BACKPACK.equals(detailsPage.getName()),
                "A valid product details page could not be established before logout.");
        String detailsUrl = driver.getCurrentUrl();
        navigation.logout();
        requirePrecondition(loginPage.isDisplayed(), "Logout did not reach the login form.");

        driver.get(target.equals("inventory") ? baseUrl + "/inventory.html" : detailsUrl);
        assertTrue(loginPage.getErrorMessage().contains("when you are logged in"));
        assertTrue(loginPage.isDisplayed());
        assertFalse(driver.getCurrentUrl().contains("inventory"));
    }
}
