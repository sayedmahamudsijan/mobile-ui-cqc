package cqc.pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.testng.Assert;

import java.time.Duration;

public final class LoginPage extends BasePage {
    public static final By EMAIL = id("input-email");
    private static final By PASSWORD = id("input-password");
    private static final By CONFIRM = id("input-repeat-password");
    private static final By LOGIN = id("button-LOGIN");
    private static final By SIGN_UP = id("button-SIGN UP");
    private static final By EMAIL_ERROR = text("Please enter a valid email address");
    private static final By PASSWORD_ERROR = text("Please enter at least 8 characters");
    private static final By CONFIRM_ERROR = text("Please enter the same password");
    private static final By PROGRESS = By.className("android.widget.ProgressBar");

    public LoginPage(AndroidDriver driver) {
        super(driver);
    }

    public void enterCredentials(String email, String password) {
        for (int i = 0; i < 4 && !visible(EMAIL); i++) {
            swipe(Navigation.LOGIN, "down", 0.8);
        }
        type(EMAIL, email);
        type(PASSWORD, password);
        hideKeyboard();
    }

    public void verifyInvalidLogin() {
        shown(LOGIN);
        hidden(CONFIRM);
        submit(LOGIN);
        verifyLoginErrors();
        enterCredentials("test@", "123");
        submit(LOGIN);
        verifyLoginErrors();
    }

    private void verifyLoginErrors() {
        shown(EMAIL_ERROR);
        shown(PASSWORD_ERROR);
        noAlert();
    }

    public void verifySuccessfulLogin() {
        enterCredentials("test@webdriver.io", "Test1234!");
        submit(LOGIN);
        boolean loading = observe(() -> visible(PROGRESS), Duration.ofMillis(1300));
        alert("Success", "You are logged in!", "OK");
        hidden(EMAIL_ERROR);
        hidden(PASSWORD_ERROR);
        shown(Navigation.LOGIN);
        Assert.assertTrue(loading, "Login loading indicator was not observed");
    }

    public void verifyInvalidSignUp() {
        for (int i = 0; i < 4 && !visible(id("button-sign-up-container")); i++) {
            swipe(Navigation.LOGIN, "down", 0.8);
        }
        tap(id("button-sign-up-container"));
        shown(CONFIRM);
        enterCredentials("new@webdriver.io", "Test1234!");
        type(CONFIRM, "Test9999!");
        hideKeyboard();
        submit(SIGN_UP);
        shown(CONFIRM_ERROR);
        noAlert();
    }

    public void verifySuccessfulSignUp() {
        type(CONFIRM, "Test1234!");
        hideKeyboard();
        submit(SIGN_UP);
        alert("Signed Up!", "You successfully signed up!", "OK");
        hidden(CONFIRM_ERROR);
        shown(Navigation.LOGIN);
    }

    private void submit(By button) {
        hideKeyboard();
        scrollTo(Navigation.LOGIN, button);
        tap(button);
    }
}
