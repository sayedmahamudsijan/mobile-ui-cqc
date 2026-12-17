package cqc.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

/** Provides reusable Android interactions, waits, gestures and assertions. */
public class BasePage {

  private static final Duration ELEMENT_TIMEOUT = Duration.ofSeconds(15);
  private static final Duration POLLING_INTERVAL = Duration.ofMillis(100);
  private static final Duration ALERT_TIMEOUT = Duration.ofSeconds(2);

  private static final int MAX_SCROLL_ATTEMPTS = 6;
  private static final double SCROLL_PERCENT = 0.75;

  private static final By NATIVE_ALERT =
      By.xpath(
          "//*[substring-after(@resource-id, ':id/')='alertTitle' "
              + "or substring-after(@resource-id, ':id/')='message' "
              + "or substring-after(@resource-id, ':id/')='button1' "
              + "or substring-after(@resource-id, ':id/')='button2' "
              + "or substring-after(@resource-id, ':id/')='button3']");

  protected final AndroidDriver driver;

  public BasePage(AndroidDriver driver) {
    this.driver = driver;
  }

  private WebDriverWait waitFor() {
    return new WebDriverWait(driver, ELEMENT_TIMEOUT);
  }

  /** Creates an Android accessibility locator. */
  public static By id(String value) {
    return AppiumBy.accessibilityId(value);
  }

  /** Creates an exact native Android text locator. */
  public static By text(String value) {
    return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + value + "\")");
  }

  /** Waits for a visible element and returns it. */
  public WebElement element(By locator) {
    return waitFor()
        .withMessage("Element not visible: " + locator)
        .until(ExpectedConditions.visibilityOfElementLocated(locator));
  }

  public boolean visible(By locator) {
    return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
  }

  public void tap(By locator) {
    waitFor()
        .withMessage("Element not clickable: " + locator)
        .until(ExpectedConditions.elementToBeClickable(locator))
        .click();
  }

  /** Replaces the existing input value with the supplied text. */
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

  /** Waits for a custom condition and fails with the supplied diagnostic message. */
  public void until(BooleanSupplier condition, String message) {
    waitFor().withMessage(message).until(ignored -> condition.getAsBoolean());
  }

  /** Returns false instead of throwing a timeout exception for transient conditions. */
  public boolean observe(BooleanSupplier condition, Duration duration) {
    try {
      return new WebDriverWait(driver, duration)
          .pollingEvery(POLLING_INTERVAL)
          .until(ignored -> condition.getAsBoolean());
    } catch (TimeoutException e) {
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

    driver.executeScript(
        "mobile: swipeGesture",
        Map.of(
            "left", rect.getX(),
            "top", rect.getY(),
            "width", rect.getWidth(),
            "height", rect.getHeight(),
            "direction", direction,
            "percent", percent));
  }

  /** Scrolls within the specified area using a bounded number of attempts. */
  public void scrollTo(By area, By target) {
    for (int i = 0; i < MAX_SCROLL_ATTEMPTS && !visible(target); i++) {
      swipe(area, "up", SCROLL_PERCENT);
    }

    shown(target);
  }

  /** Performs a W3C touch gesture with optional pauses for drag-and-drop operations. */
  protected void performTouch(
      int startX,
      int startY,
      int endX,
      int endY,
      Duration movement,
      Duration holdBefore,
      Duration holdAfter) {

    PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
    Sequence gesture = new Sequence(finger, 0);

    gesture.addAction(
        finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));

    gesture.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));

    if (!holdBefore.isZero()) {
      gesture.addAction(new Pause(finger, holdBefore));
    }

    gesture.addAction(
        finger.createPointerMove(movement, PointerInput.Origin.viewport(), endX, endY));

    if (!holdAfter.isZero()) {
      gesture.addAction(new Pause(finger, holdAfter));
    }

    gesture.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

    driver.perform(List.of(gesture));
  }

  /** Observes the screen briefly to detect unexpected native alerts. */
  public void noAlert() {
    Assert.assertFalse(
        observe(() -> visible(NATIVE_ALERT), ALERT_TIMEOUT), "Unexpected native alert");
  }

  /** Matches native alert buttons regardless of Android text capitalization. */
  public static By alertButton(String label) {
    return By.xpath(
        "//*[(substring-after(@resource-id, ':id/')='button1' "
            + "or substring-after(@resource-id, ':id/')='button2' "
            + "or substring-after(@resource-id, ':id/')='button3' "
            + "or @class='android.widget.Button') "
            + "and translate(@text, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', "
            + "'abcdefghijklmnopqrstuvwxyz')='"
            + label.toLowerCase(Locale.ROOT)
            + "']");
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
