package com.codecool.webshop.support;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.function.Supplier;

public class ScreenshotExtension implements TestExecutionExceptionHandler {
    private final Supplier<WebDriver> driverSupplier;

    public ScreenshotExtension(Supplier<WebDriver> driverSupplier) {
        this.driverSupplier = driverSupplier;
    }

    @Override
    public void handleTestExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
        if (context.getRequiredTestMethod().isAnnotationPresent(ScreenshotOnFailure.class)) {
            saveScreenshot(context);
        }
        throw throwable;
    }

    private void saveScreenshot(ExtensionContext context) {
        try {
            WebDriver driver = driverSupplier.get();
            if (!(driver instanceof TakesScreenshot screenshot)) {
                System.err.println("Screenshot unavailable: no browser session was created.");
                return;
            }

            String testName = context.getRequiredTestClass().getSimpleName() + "-" + context.getDisplayName();
            testName = testName.replaceAll("[^a-zA-Z0-9._-]", "_");
            if (testName.length() > 100) {
                testName = testName.substring(0, 100);
            }
            Path directory = Path.of("target", "screenshots");
            Files.createDirectories(directory);
            Path file = directory.resolve(testName + "-" + UUID.randomUUID() + ".png");
            Files.write(file, screenshot.getScreenshotAs(OutputType.BYTES));
            System.out.println("Failure screenshot: " + file.toAbsolutePath());
        } catch (IOException | RuntimeException exception) {
            System.err.println("Could not save failure screenshot: " + exception.getMessage());
        }
    }
}
