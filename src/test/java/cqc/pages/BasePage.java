package cqc.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;
import java.util.Map;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public class BasePage {
    protected final AndroidDriver driver;

    public BasePage(AndroidDriver driver) {
        this.driver = driver;
    }

    private WebDriverWait waitFor() {
        return new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public static By id(String value) {
        return AppiumBy.accessibilityId(value);
    }

    public static By text(String value) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().text(\"" + value + "\")"
        );
    }

    public WebElement element(By locator) {
        return waitFor()
                .withMessage("Element not visible: " + locator)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public boolean visible(By locator) {
        return driver.findElements(locator)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public void tap(By locator) {
        waitFor()
                .withMessage("Element not clickable: " + locator)
                .until(ExpectedConditions.elementToBeClickable(locator))
                .click();
    }

    public void type(By locator, String value) {
        WebElement input = element(locator);
        input.click();
        input.clear();
        input.sendKeys(value);
    }

    public void shown(By locator) {
        element(locator);
    }

    public void hidden(By locator) {
        waitFor()
                .withMessage("Element still visible: " + locator)
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public void equalText(By locator, String expected) {
        waitFor()
                .withMessage("Expected text: " + expected + " at " + locator)
                .until(ExpectedConditions.textToBe(locator, expected));

        Assert.assertEquals(element(locator).getText(), expected);
    }

    public void until(BooleanSupplier condition, String message) {
        waitFor()
                .withMessage(message)
                .until(ignored -> condition.getAsBoolean());
    }

    public boolean observe(BooleanSupplier condition, Duration duration) {
        try {
            return new WebDriverWait(driver, duration)
                    .pollingEvery(Duration.ofMillis(100))
                    .until(ignored -> condition.getAsBoolean());
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public void hideKeyboard() {
        if (driver.isKeyboardShown()) {
            driver.hideKeyboard();
        }

        until(() -> !driver.isKeyboardShown(), "Keyboard remains open");
    }

    public void swipe(By area, String direction, double percent) {
        Rectangle rect = element(area).getRect();

        driver.executeScript("mobile: swipeGesture", Map.of(
                "left", rect.getX(),
                "top", rect.getY(),
                "width", rect.getWidth(),
                "height", rect.getHeight(),
                "direction", direction,
                "percent", percent
        ));
    }

    public void scrollTo(By area, By target) {
        for (int i = 0; i < 6 && !visible(target); i++) {
            swipe(area, "up", 0.75);
        }

        shown(target);
    }

    private static final By NATIVE_ALERT = By.xpath(
            "//*[substring-after(@resource-id, ':id/')='alertTitle' " +
                    "or substring-after(@resource-id, ':id/')='message' " +
                    "or substring-after(@resource-id, ':id/')='button1' " +
                    "or substring-after(@resource-id, ':id/')='button2' " +
                    "or substring-after(@resource-id, ':id/')='button3']"
    );

    public void noAlert() {
        Assert.assertFalse(
                observe(() -> visible(NATIVE_ALERT), Duration.ofSeconds(2)),
                "Unexpected native alert"
        );
    }

    public static By alertButton(String label) {
        return By.xpath(
                "//*[(substring-after(@resource-id, ':id/')='button1' " +
                        "or substring-after(@resource-id, ':id/')='button2' " +
                        "or substring-after(@resource-id, ':id/')='button3' " +
                        "or @class='android.widget.Button') " +
                        "and translate(@text, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', " +
                        "'abcdefghijklmnopqrstuvwxyz')='" +
                        label.toLowerCase(Locale.ROOT) + "']"
        );
    }

    public void verifyAlert(String title, String message) {
        equalText(text(title), title);
        equalText(text(message), message);
    }

    public void closeAlert(String title, String message, String button) {
        tap(alertButton(button));
        hidden(text(title));
        hidden(text(message));
        hidden(alertButton(button));
    }

    public void alert(String title, String message, String button) {
        verifyAlert(title, message);
        closeAlert(title, message, button);
    }
}