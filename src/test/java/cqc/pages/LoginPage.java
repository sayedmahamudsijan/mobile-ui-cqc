package cqc.pages;

import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.testng.Assert;

/** Automates login, registration and credential validation. */
public final class LoginPage extends BasePage {

  public static final By EMAIL = id("input-email");

  private static final By PASSWORD = id("input-password");
  private static final By CONFIRM = id("input-repeat-password");
  private static final By LOGIN = id("button-LOGIN");
  private static final By SIGN_UP = id("button-SIGN UP");
  private static final By SIGN_UP_TAB = id("button-sign-up-container");

  private static final By EMAIL_ERROR = text("Please enter a valid email address");
  private static final By PASSWORD_ERROR = text("Please enter at least 8 characters");
  private static final By CONFIRM_ERROR = text("Please enter the same password");
  private static final By PROGRESS = By.className("android.widget.ProgressBar");

  private static final String INVALID_EMAIL = "test@";
  private static final String INVALID_PASSWORD = "123";
  private static final String VALID_EMAIL = "test@webdriver.io";
  private static final String SIGN_UP_EMAIL = "new@webdriver.io";
  private static final String VALID_PASSWORD = "Test1234!";
  private static final String MISMATCHED_PASSWORD = "Test9999!";

  private static final int MAX_SCROLL_ATTEMPTS = 4;
  private static final double SCROLL_PERCENT = 0.8;
  private static final Duration LOADING_TIMEOUT = Duration.ofMillis(1300);

  public LoginPage(AndroidDriver driver) {
    super(driver);
  }

  public void enterCredentials(String email, String password) {
    revealUpperElement(EMAIL);

    type(EMAIL, email);
    type(PASSWORD, password);

    hideKeyboard();
  }

  /** Verifies validation for both empty fields and malformed credentials. */
  public void verifyInvalidLogin() {
    shown(LOGIN);
    hidden(CONFIRM);

    submit(LOGIN);
    verifyLoginErrors();

    enterCredentials(INVALID_EMAIL, INVALID_PASSWORD);

    submit(LOGIN);
    verifyLoginErrors();
  }

  private void verifyLoginErrors() {
    shown(EMAIL_ERROR);
    shown(PASSWORD_ERROR);
    noAlert();
  }

  public void verifySuccessfulLogin() {
    enterCredentials(VALID_EMAIL, VALID_PASSWORD);

    submit(LOGIN);

    // Observe the transient indicator during the simulated authentication delay.
    boolean loading = observe(() -> visible(PROGRESS), LOADING_TIMEOUT);

    alert("Success", "You are logged in!", "OK");

    hidden(EMAIL_ERROR);
    hidden(PASSWORD_ERROR);
    shown(Navigation.LOGIN);

    Assert.assertTrue(loading, "Login loading indicator was not observed");
  }

  public void verifyInvalidSignUp() {
    revealUpperElement(SIGN_UP_TAB);

    tap(SIGN_UP_TAB);
    shown(CONFIRM);

    enterCredentials(SIGN_UP_EMAIL, VALID_PASSWORD);
    type(CONFIRM, MISMATCHED_PASSWORD);

    hideKeyboard();
    submit(SIGN_UP);

    shown(CONFIRM_ERROR);
    noAlert();
  }

  public void verifySuccessfulSignUp() {
    type(CONFIRM, VALID_PASSWORD);

    hideKeyboard();
    submit(SIGN_UP);

    alert("Signed Up!", "You successfully signed up!", "OK");

    hidden(CONFIRM_ERROR);
    shown(Navigation.LOGIN);
  }

  private void revealUpperElement(By locator) {
    for (int i = 0; i < MAX_SCROLL_ATTEMPTS && !visible(locator); i++) {
      swipe(Navigation.LOGIN, "down", SCROLL_PERCENT);
    }
  }

  private void submit(By button) {
    hideKeyboard();
    scrollTo(Navigation.LOGIN, button);
    tap(button);
  }
}
