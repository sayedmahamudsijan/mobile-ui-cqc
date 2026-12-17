package cqc.config;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;

/** Creates and configures Android automation sessions. */
public final class DriverFactory {

  public static final String APP_PACKAGE = "com.wdiodemoapp";

  private static final String APK = "apps/android.wdio.native.app.v2.2.0.apk";
  private static final String CHROMEDRIVER = "drivers/chromedriver.exe";
  private static final String DEFAULT_SERVER_URL = "http://127.0.0.1:4723";

  private DriverFactory() {}

  /** Creates a fresh Android session using the configured local dependencies. */
  public static AndroidDriver create() throws MalformedURLException {
    Path apk = Path.of(System.getProperty("app.path", APK)).toAbsolutePath();

    Path chromedriver =
        Path.of(System.getProperty("chromedriver.path", CHROMEDRIVER)).toAbsolutePath();

    validateFile(apk, "APK");
    validateFile(chromedriver, "ChromeDriver");

    UiAutomator2Options options = new UiAutomator2Options();

    options.setPlatformName("Android");
    options.setAutomationName("UiAutomator2");
    options.setDeviceName("Android");
    options.setApp(apk.toString());
    options.setAppPackage(APP_PACKAGE);
    options.setFullReset(true);
    options.setNoReset(false);

    options.setCapability("pageLoadStrategy", "eager");
    options.setCapability("appium:appWaitActivity", "*");
    options.setCapability("appium:chromedriverExecutable", chromedriver.toString());

    String udid = System.getProperty("device.udid", "");

    if (!udid.isBlank()) {
      options.setUdid(udid);
    }

    String serverUrl = System.getProperty("appium.url", DEFAULT_SERVER_URL);

    return new AndroidDriver(URI.create(serverUrl).toURL(), options);
  }

  private static void validateFile(Path path, String name) {
    if (!Files.isRegularFile(path)) {
      throw new IllegalStateException(name + " not found: " + path);
    }
  }
}
