package cqc.pages;

import io.appium.java_client.android.AndroidDriver;
import java.util.List;
import org.openqa.selenium.By;
import org.testng.Assert;

/** Automates Forms controls and application state preservation. */
public final class FormsPage extends BasePage {

  private static final By INPUT = id("text-input");
  private static final By RESULT = id("input-text-result");
  private static final By SWITCH = id("switch");
  private static final By SWITCH_TEXT = id("switch-text");
  private static final By DROPDOWN = id("Dropdown");
  private static final By ACTIVE_BUTTON = id("button-Active");
  private static final By INACTIVE_BUTTON = id("button-Inactive");

  private static final By DROPDOWN_VALUE =
      By.xpath("//*[@content-desc='Dropdown']//android.widget.EditText");

  private static final String INPUT_VALUE = "Appium";
  private static final String CHOICE = "Appium is awesome";
  private static final String DROPDOWN_PLACEHOLDER = "Select an item...";
  private static final String ALERT_TITLE = "This button is";
  private static final String ALERT_MESSAGE = "This button is active";

  private static final List<String> DROPDOWN_OPTIONS =
      List.of("webdriver.io is awesome", CHOICE, "This app is awesome");

  private static final List<String> ALERT_BUTTONS = List.of("Ask me later", "Cancel", "OK");

  private static final int MAX_SCROLL_ATTEMPTS = 4;
  private static final double SCROLL_PERCENT = 0.8;

  public FormsPage(AndroidDriver driver) {
    super(driver);
  }

  public void enterText() {
    shown(Navigation.FORMS);

    type(INPUT, INPUT_VALUE);
    hideKeyboard();

    shown(text("You have typed:"));
    equalText(RESULT, INPUT_VALUE);
  }

  public void verifySwitch() {
    scrollTo(Navigation.FORMS, SWITCH);

    assertSwitch(false);

    tap(SWITCH);
    assertSwitch(true);

    tap(SWITCH);
    assertSwitch(false);
  }

  private void assertSwitch(boolean checked) {
    until(
        () -> Boolean.toString(checked).equals(element(SWITCH).getAttribute("checked")),
        "Incorrect switch state");

    equalText(SWITCH_TEXT, "Click to turn the switch " + (checked ? "OFF" : "ON"));
  }

  public void selectDropdown() {
    scrollTo(Navigation.FORMS, DROPDOWN);

    equalText(DROPDOWN_VALUE, DROPDOWN_PLACEHOLDER);

    tap(DROPDOWN);

    for (String option : DROPDOWN_OPTIONS) {
      shown(text(option));
    }

    tap(text(CHOICE));

    equalText(DROPDOWN_VALUE, CHOICE);
  }

  public void verifyButtons() {
    scrollTo(Navigation.FORMS, ACTIVE_BUTTON);

    tap(ACTIVE_BUTTON);
    verifyAlert(ALERT_TITLE, ALERT_MESSAGE);

    for (String button : ALERT_BUTTONS) {
      shown(alertButton(button));
    }

    closeAlert(ALERT_TITLE, ALERT_MESSAGE, "Cancel");

    scrollTo(Navigation.FORMS, INACTIVE_BUTTON);

    element(INACTIVE_BUTTON).click();

    noAlert();
    shown(Navigation.FORMS);
  }

  /** Verifies that the input, switch and dropdown retain their previous states. */
  public void verifyPreservedState() {
    shown(Navigation.FORMS);

    for (int i = 0; i < MAX_SCROLL_ATTEMPTS && !visible(INPUT); i++) {
      swipe(Navigation.FORMS, "down", SCROLL_PERCENT);
    }

    equalText(RESULT, INPUT_VALUE);

    Assert.assertEquals(element(INPUT).getText(), INPUT_VALUE);

    scrollTo(Navigation.FORMS, SWITCH);
    assertSwitch(false);

    scrollTo(Navigation.FORMS, DROPDOWN);
    equalText(DROPDOWN_VALUE, CHOICE);
  }
}
