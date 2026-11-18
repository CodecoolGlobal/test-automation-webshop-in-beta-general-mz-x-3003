package com.codecool.webshop.tests;

import com.codecool.webshop.pages.*;
import com.codecool.webshop.support.ScreenshotExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URI;
import java.net.MalformedURLException;
import java.time.Duration;
import java.util.Map;

public abstract class BaseTest {
    protected WebDriver driver;
    protected LoginPage loginPage;
    protected ProductsPage productsPage;
    protected ProductDetailsPage detailsPage;
    protected Navigation navigation;
    protected CartPage cartPage;
    protected CheckoutInformationPage informationPage;
    protected CheckoutOverviewPage overviewPage;
    protected CheckoutCompletePage completePage;
    protected String password;
    protected final String baseUrl = System.getProperty("base.url", "https://www.saucedemo.com")
            .replaceAll("/+$", "");

    @RegisterExtension
    final ScreenshotExtension screenshots = new ScreenshotExtension(() -> driver);

    @BeforeEach
    void setUp() throws MalformedURLException {
        password = System.getenv("SAUCE_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("Set the SAUCE_PASSWORD environment variable before running tests.");
        }
        ChromeOptions options = new ChromeOptions();
        // Password-manager dialogs can intercept clicks when using the public demo credentials.
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1440,1000");
        String remoteUrl = System.getProperty("selenium.remote.url");
        if (remoteUrl == null || remoteUrl.isBlank()) {
            driver = new ChromeDriver(options);
        } else {
            driver = new RemoteWebDriver(URI.create(remoteUrl).toURL(), options);
        }
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        loginPage = new LoginPage(driver);
        productsPage = new ProductsPage(driver);
        detailsPage = new ProductDetailsPage(driver);
        navigation = new Navigation(driver);
        cartPage = new CartPage(driver);
        informationPage = new CheckoutInformationPage(driver);
        overviewPage = new CheckoutOverviewPage(driver);
        completePage = new CheckoutCompletePage(driver);
    }

    protected void loginAs(String username) {
        loginPage.open(baseUrl);
        loginPage.login(username, password);
        requirePrecondition(productsPage.isDisplayed(baseUrl), "Login did not open the Products page.");
    }

    protected void prepareCart(String username, String... products) {
        loginAs(username);
        for (String product : products) {
            productsPage.addToCart(product);
        }
        navigation.openCart();
        requirePrecondition(cartPage.isDisplayed(), "Cart page could not be opened.");
        requirePrecondition(cartPage.hasProducts(java.util.List.of(products)),
                "Required products could not be added to the cart.");
    }

    protected void prepareCheckout(String username, String... products) {
        prepareCart(username, products);
        cartPage.checkout();
        requirePrecondition(informationPage.isDisplayed(), "Customer information page could not be opened.");
    }

    protected void prepareOverview(String username, String... products) {
        prepareCheckout(username, products);
        informationPage.fillInformation("Alex", "Tester", "12345");
        requirePrecondition("Alex".equals(informationPage.getFirstName())
                        && "Tester".equals(informationPage.getLastName())
                        && "12345".equals(informationPage.getPostalCode()),
                "Valid customer information could not be entered; checkout test is blocked.");
        informationPage.continueCheckout();
        requirePrecondition(overviewPage.isDisplayed(), "Order overview could not be reached.");
    }

    protected void requirePrecondition(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("PRECONDITION FAILED: " + message);
        }
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
