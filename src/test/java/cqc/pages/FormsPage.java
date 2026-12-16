package cqc.pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.testng.Assert;

public final class FormsPage extends BasePage {

    private static final By INPUT = id("text-input");
    private static final By RESULT = id("input-text-result");
    private static final By SWITCH = id("switch");
    private static final By SWITCH_TEXT = id("switch-text");
    private static final By DROPDOWN = id("Dropdown");

    private static final By DROPDOWN_VALUE = By.xpath(
            "//*[@content-desc='Dropdown']//android.widget.EditText"
    );

    private static final String CHOICE = "Appium is awesome";

    public FormsPage(AndroidDriver driver) {
        super(driver);
    }

    public void enterText() {
        type(INPUT, "Appium");
        hideKeyboard();
        shown(text("You have typed:"));
        equalText(RESULT, "Appium");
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
                () -> Boolean.toString(checked)
                        .equals(element(SWITCH).getAttribute("checked")),
                "Incorrect switch state"
        );

        equalText(
                SWITCH_TEXT,
                "Click to turn the switch " + (checked ? "OFF" : "ON")
        );
    }

    public void selectDropdown() {
        scrollTo(Navigation.FORMS, DROPDOWN);

        equalText(DROPDOWN_VALUE, "Select an item...");

        tap(DROPDOWN);

        for (String option : new String[]{
                "webdriver.io is awesome",
                CHOICE,
                "This app is awesome"
        }) {
            shown(text(option));
        }

        tap(text(CHOICE));

        equalText(DROPDOWN_VALUE, CHOICE);
    }

    public void verifyButtons() {
        By active = id("button-Active");
        By inactive = id("button-Inactive");

        scrollTo(Navigation.FORMS, active);

        tap(active);

        verifyAlert(
                "This button is",
                "This button is active"
        );

        shown(alertButton("Ask me later"));
        shown(alertButton("Cancel"));
        shown(alertButton("OK"));

        closeAlert(
                "This button is",
                "This button is active",
                "Cancel"
        );

        scrollTo(Navigation.FORMS, inactive);

        element(inactive).click();

        noAlert();

        shown(Navigation.FORMS);
    }

    public void verifyPreservedState() {
        shown(Navigation.FORMS);

        for (int i = 0; i < 4 && !visible(INPUT); i++) {
            swipe(Navigation.FORMS, "down", 0.8);
        }

        equalText(RESULT, "Appium");

        Assert.assertEquals(
                element(INPUT).getText(),
                "Appium"
        );

        scrollTo(Navigation.FORMS, SWITCH);

        assertSwitch(false);

        scrollTo(Navigation.FORMS, DROPDOWN);

        equalText(DROPDOWN_VALUE, CHOICE);
    }
}