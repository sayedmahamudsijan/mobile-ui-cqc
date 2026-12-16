package cqc.tests;

import cqc.config.DriverFactory;
import cqc.pages.DragPage;
import cqc.pages.FormsPage;
import cqc.pages.LoginPage;
import cqc.pages.Navigation;
import cqc.pages.SwipePage;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.appmanagement.ApplicationState;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.Set;

import static cqc.config.DriverFactory.APP_PACKAGE;
import static cqc.pages.BasePage.id;
import static cqc.pages.BasePage.text;

public final class MobileUiTest {

    private static final String NATIVE = "NATIVE_APP";
    private static final String WEBVIEW = "WEBVIEW_com.wdiodemoapp";
    private static final Path EVIDENCE = Path.of("target", "screenshots");

    private AndroidDriver driver;
    private Navigation navigation;
    private LoginPage login;
    private FormsPage forms;
    private SwipePage swipe;
    private DragPage drag;

    @BeforeClass
    public void setUp() throws Exception {
        driver = DriverFactory.create();
        navigation = new Navigation(driver);
        login = new LoginPage(driver);
        forms = new FormsPage(driver);
        swipe = new SwipePage(driver);
        drag = new DragPage(driver);
    }

    @Test(priority = 1, description = "01 - Launch app and verify Home")
    public void step01LaunchHome() {
        navigation.verifyHome();

        Assert.assertEquals(
                driver.queryAppState(APP_PACKAGE),
                ApplicationState.RUNNING_IN_FOREGROUND
        );
    }

    @Test(priority = 2, description = "02 - Empty and invalid login validation")
    public void step02InvalidLogin() {
        navigation.open("Login", Navigation.LOGIN);
        login.verifyInvalidLogin();
    }

    @Test(
            priority = 3,
            dependsOnMethods = "step02InvalidLogin",
            description = "03 - Successful login"
    )
    public void step03SuccessfulLogin() {
        login.verifySuccessfulLogin();
    }

    @Test(priority = 4, description = "04 - Sign-up password mismatch")
    public void step04InvalidSignUp() {
        navigation.open("Login", Navigation.LOGIN);
        login.verifyInvalidSignUp();
    }

    @Test(
            priority = 5,
            dependsOnMethods = "step04InvalidSignUp",
            description = "05 - Successful sign-up"
    )
    public void step05SuccessfulSignUp() {
        login.verifySuccessfulSignUp();
    }

    @Test(priority = 6, description = "06 - Software keyboard and tab bar")
    public void step06Keyboard() {
        navigation.open("Login", Navigation.LOGIN);

        for (int i = 0; i < 4 && !login.visible(LoginPage.EMAIL); i++) {
            login.swipe(Navigation.LOGIN, "down", 0.8);
        }

        login.tap(LoginPage.EMAIL);

        login.until(
                driver::isKeyboardShown,
                "Software keyboard did not open"
        );

        SoftAssert checks = new SoftAssert();

        try {
            checks.assertTrue(
                    driver.isKeyboardShown(),
                    "Keyboard must be shown"
            );

            checks.assertTrue(
                    login.observe(() -> {
                        for (String tab : Navigation.TABS) {
                            if (login.visible(id(tab))) {
                                return false;
                            }
                        }

                        return true;
                    }, Duration.ofSeconds(3)),
                    "Bottom tabs should be hidden with keyboard open"
            );
        } finally {
            login.hideKeyboard();
        }

        checks.assertFalse(
                driver.isKeyboardShown(),
                "Keyboard must be hidden"
        );

        navigation.verifyTabs();
        navigation.shown(Navigation.LOGIN);

        checks.assertAll();
    }

    @Test(priority = 7, description = "07 - Forms text input")
    public void step07FormsInput() {
        navigation.open("Forms", Navigation.FORMS);
        forms.enterText();
    }

    @Test(
            priority = 8,
            dependsOnMethods = "step07FormsInput",
            description = "08 - Toggle switch twice"
    )
    public void step08Switch() {
        forms.verifySwitch();
    }

    @Test(
            priority = 9,
            dependsOnMethods = "step08Switch",
            description = "09 - Dropdown options and selection"
    )
    public void step09Dropdown() {
        forms.selectDropdown();
    }

    @Test(
            priority = 10,
            dependsOnMethods = "step09Dropdown",
            description = "10 - Active and inactive buttons"
    )
    public void step10Buttons() {
        forms.verifyButtons();
    }

    @Test(
            priority = 11,
            dependsOnMethods = "step10Buttons",
            description = "11 - Background app and verify state"
    )
    public void step11Background() {
        driver.runAppInBackground(Duration.ofSeconds(5));

        forms.until(
                () -> driver.queryAppState(APP_PACKAGE)
                        == ApplicationState.RUNNING_IN_FOREGROUND,
                "App did not return to foreground"
        );

        forms.verifyPreservedState();
    }

    @Test(priority = 12, description = "12 - Side menu and Data management")
    public void step12DataMenu() {
        navigation.openData();
    }

    @Test(priority = 13, description = "13 - Six carousel cards and both boundaries")
    public void step13Carousel() {
        navigation.open("Swipe", Navigation.SWIPE);
        swipe.verifyCarousel();
    }

    @Test(
            priority = 14,
            dependsOnMethods = "step13Carousel",
            description = "14 - Vertical scroll to hidden logo"
    )
    public void step14VerticalScroll() {
        swipe.findHiddenLogo();
    }

    @Test(priority = 15, description = "15 - Complete nine-piece drag puzzle")
    public void step15DragPuzzle() {
        navigation.open("Drag", Navigation.DRAG);
        drag.solve();
    }

    @Test(
            priority = 16,
            dependsOnMethods = "step15DragPuzzle",
            description = "16 - Retry and reset puzzle"
    )
    public void step16Retry() {
        drag.retry();
    }

    @Test(
            priority = 17,
            description = "17 - Load WebdriverIO and switch to WebView"
    )
    public void step17WebView() {
        boolean loading;

        driver.configuratorSetWaitForIdleTimeout(Duration.ZERO);

        try {
            navigation.tap(id("Webview"));

            loading = navigation.observe(
                    () -> navigation.visible(text("LOADING..."))
                            || navigation.visible(text("Loading...")),
                    Duration.ofSeconds(10)
            );
        } finally {
            driver.configuratorSetWaitForIdleTimeout(
                    Duration.ofSeconds(10)
            );
        }

        WebDriverWait wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(60)
        );

        Set<String> contexts = wait.until(ignored -> {
            Set<String> available = driver.getContextHandles();

            return available.contains(WEBVIEW)
                    ? available
                    : null;
        });

        Assert.assertTrue(
                contexts.contains(NATIVE),
                "Native context missing"
        );

        Assert.assertTrue(
                contexts.contains(WEBVIEW),
                "WebView context missing"
        );

        driver.context(WEBVIEW);

        Assert.assertEquals(
                driver.getContext(),
                WEBVIEW
        );

        wait.until(ignored ->
                driver.getTitle().contains("WebdriverIO")
        );

        Assert.assertTrue(
                driver.getTitle().contains("WebdriverIO"),
                "Incorrect WebView page title"
        );

        Assert.assertTrue(
                loading,
                "Transient WebView loading label was not observed"
        );
    }

    @Test(priority = 18, description = "18 - Return to native Home")
    public void step18NativeContext() {
        driver.context(NATIVE);

        Assert.assertEquals(
                driver.getContext(),
                NATIVE
        );

        navigation.open("Home", Navigation.HOME);
        navigation.verifyHome();
    }

    @Test(priority = 19, description = "19 - Login and Swipe deep links")
    public void step19DeepLinks() {
        driver.context(NATIVE);

        deepLink("wdio://login");
        navigation.shown(Navigation.LOGIN);

        deepLink("wdio://swipe");
        navigation.shown(Navigation.SWIPE);
    }

    private void deepLink(String url) {
        driver.executeScript(
                "mobile: deepLink",
                Map.of(
                        "url", url,
                        "package", APP_PACKAGE
                )
        );
    }

    @Test(
            priority = 20,
            description = "20 - Terminate, relaunch and save Home screenshot"
    )
    public void step20Relaunch() throws Exception {
        driver.context(NATIVE);

        driver.terminateApp(APP_PACKAGE);

        navigation.until(
                () -> driver.queryAppState(APP_PACKAGE)
                        == ApplicationState.NOT_RUNNING,
                "App should not be running"
        );

        Assert.assertEquals(
                driver.queryAppState(APP_PACKAGE),
                ApplicationState.NOT_RUNNING
        );

        driver.activateApp(APP_PACKAGE);

        navigation.until(
                () -> driver.queryAppState(APP_PACKAGE)
                        == ApplicationState.RUNNING_IN_FOREGROUND,
                "App should run in foreground"
        );

        Assert.assertEquals(
                driver.queryAppState(APP_PACKAGE),
                ApplicationState.RUNNING_IN_FOREGROUND
        );

        navigation.verifyHome();

        saveScreenshot("home-after-relaunch.png");

        Assert.assertTrue(
                Files.size(EVIDENCE.resolve("home-after-relaunch.png")) > 0
        );
    }

    @AfterMethod(alwaysRun = true)
    public void captureFailure(ITestResult result) {
        if (driver != null && result.getStatus() == ITestResult.FAILURE) {
            try {
                saveScreenshot(
                        result.getMethod().getMethodName() + "-failure.png"
                );

                Files.writeString(
                        EVIDENCE.resolve(
                                result.getMethod().getMethodName() + "-source.xml"
                        ),
                        driver.getPageSource()
                );

            } catch (Exception e) {
                System.err.println(
                        "Unable to capture failure evidence: " + e.getMessage()
                );
            }
        }
    }

    private void saveScreenshot(String filename) throws Exception {
        Files.createDirectories(EVIDENCE);

        Files.write(
                EVIDENCE.resolve(filename),
                driver.getScreenshotAs(OutputType.BYTES)
        );
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}