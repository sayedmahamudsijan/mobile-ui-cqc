package cqc.pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.testng.Assert;

import java.time.Duration;
import java.util.List;

public final class SwipePage extends BasePage {

    private static final By CAROUSEL = By.xpath(
            "//*[@resource-id='Carousel' or " +
                    "@resource-id='com.wdiodemoapp:id/Carousel']"
    );

    private static final By LOGO = By.xpath(
            "//*[@content-desc='WebdriverIO logo' or " +
                    "@resource-id='WebdriverIO logo' or " +
                    "@resource-id='com.wdiodemoapp:id/WebdriverIO logo']"
    );

    private static final By MESSAGE = By.xpath(
            "//*[@text='You found me!!!' or " +
                    "@content-desc='You found me!!!']"
    );

    private static final String[] TITLES = {
            "FULLY OPEN SOURCE",
            "GREAT COMMUNITY",
            "JS.FOUNDATION",
            "SUPPORT VIDEOS",
            "EXTENDABLE",
            "COMPATIBLE"
    };

    public SwipePage(AndroidDriver driver) {
        super(driver);
    }

    public void verifyCarousel() {
        assertCard(0);

        for (int i = 1; i < TITLES.length; i++) {
            swipeCarousel(true);
            assertCard(i);
        }

        swipeCarousel(true);
        assertCard(TITLES.length - 1);

        for (int i = TITLES.length - 2; i >= 0; i--) {
            swipeCarousel(false);
            assertCard(i);
        }

        swipeCarousel(false);
        assertCard(0);
    }

    private void swipeCarousel(boolean left) {
        Rectangle area = element(CAROUSEL).getRect();

        int startX = area.getX() + (int) (
                area.getWidth() * (left ? 0.90 : 0.10)
        );

        int endX = area.getX() + (int) (
                area.getWidth() * (left ? 0.10 : 0.90)
        );

        int y = area.getY() + area.getHeight() / 2;

        PointerInput finger = new PointerInput(
                PointerInput.Kind.TOUCH, "finger"
        );

        Sequence sequence = new Sequence(finger, 0);

        sequence.addAction(finger.createPointerMove(
                Duration.ZERO,
                PointerInput.Origin.viewport(),
                startX,
                y
        ));

        sequence.addAction(finger.createPointerDown(
                PointerInput.MouseButton.LEFT.asArg()
        ));

        sequence.addAction(finger.createPointerMove(
                Duration.ofMillis(600),
                PointerInput.Origin.viewport(),
                endX,
                y
        ));

        sequence.addAction(finger.createPointerUp(
                PointerInput.MouseButton.LEFT.asArg()
        ));

        driver.perform(List.of(sequence));
    }

    private void assertCard(int index) {
        By title = text(TITLES[index]);

        until(() -> {
            Rectangle area = element(CAROUSEL).getRect();

            for (WebElement item : driver.findElements(title)) {
                if (!item.isDisplayed()) {
                    continue;
                }

                Rectangle rect = item.getRect();

                int centerX = rect.getX() + rect.getWidth() / 2;

                double relativeX =
                        (double) (centerX - area.getX())
                                / area.getWidth();

                if (relativeX >= 0.20 && relativeX <= 0.65) {
                    return true;
                }
            }

            return false;
        }, "Carousel card not active: " + TITLES[index]);
    }

    public void findHiddenLogo() {
        shown(Navigation.SWIPE);

        Assert.assertFalse(
                visible(LOGO),
                "Logo should initially be outside the viewport"
        );

        for (int attempt = 0; attempt < 8; attempt++) {
            scrollVertically();

            if (observe(
                    () -> visible(LOGO) && visible(MESSAGE),
                    Duration.ofSeconds(2)
            )) {
                break;
            }
        }

        shown(LOGO);
        shown(MESSAGE);

        Assert.assertTrue(
                visible(LOGO),
                "WebdriverIO logo was not found after scrolling"
        );

        Assert.assertTrue(
                visible(MESSAGE),
                "You found me!!! was not displayed"
        );
    }

    private void scrollVertically() {
        Rectangle screen = element(Navigation.SWIPE).getRect();

        int x = screen.getX() + screen.getWidth() / 2;
        int top = screen.getY() + 100;
        int bottom = screen.getY() + screen.getHeight() - 80;

        int startY = bottom;
        int endY = top;

        if (visible(CAROUSEL)) {
            Rectangle carousel = element(CAROUSEL).getRect();

            int carouselTop = carousel.getY();

            int carouselBottom = carousel.getY()
                    + carousel.getHeight();

            int upperSpace = carouselTop - top;
            int lowerSpace = bottom - carouselBottom;

            if (upperSpace >= lowerSpace && upperSpace > 150) {
                startY = carouselTop - 90;
            } else if (lowerSpace > 150) {
                startY = bottom;
            }
        }

        PointerInput finger = new PointerInput(
                PointerInput.Kind.TOUCH, "finger"
        );

        Sequence sequence = new Sequence(finger, 0);

        sequence.addAction(finger.createPointerMove(
                Duration.ZERO,
                PointerInput.Origin.viewport(),
                x,
                startY
        ));

        sequence.addAction(finger.createPointerDown(
                PointerInput.MouseButton.LEFT.asArg()
        ));

        sequence.addAction(finger.createPointerMove(
                Duration.ofMillis(650),
                PointerInput.Origin.viewport(),
                x,
                endY
        ));

        sequence.addAction(finger.createPointerUp(
                PointerInput.MouseButton.LEFT.asArg()
        ));

        driver.perform(List.of(sequence));
    }
}