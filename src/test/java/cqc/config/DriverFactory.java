package cqc.config;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DriverFactory {
    public static final String APP_PACKAGE = "com.wdiodemoapp";
    private static final String APK = "apps/android.wdio.native.app.v2.2.0.apk";
    private static final String CHROMEDRIVER = "drivers/chromedriver.exe";

    private DriverFactory() {
    }

    public static AndroidDriver create() throws Exception {
        Path apk = Path.of(
                System.getProperty("app.path", APK)
        ).toAbsolutePath();

        Path chromedriver = Path.of(
                System.getProperty("chromedriver.path", CHROMEDRIVER)
        ).toAbsolutePath();

        if (!Files.isRegularFile(apk)) {
            throw new IllegalStateException("APK not found: " + apk);
        }

        if (!Files.isRegularFile(chromedriver)) {
            throw new IllegalStateException(
                    "ChromeDriver not found: " + chromedriver
            );
        }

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
        options.setCapability(
                "appium:chromedriverExecutable",
                chromedriver.toString()
        );

        String udid = System.getProperty("device.udid", "");

        if (!udid.isBlank()) {
            options.setUdid(udid);
        }

        return new AndroidDriver(
                URI.create(
                        System.getProperty(
                                "appium.url",
                                "http://127.0.0.1:4723"
                        )
                ).toURL(),
                options
        );
    }
}