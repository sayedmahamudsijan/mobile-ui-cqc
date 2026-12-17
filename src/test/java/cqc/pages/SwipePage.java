package cqc.pages;

import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

/** Automates carousel navigation and vertical scrolling. */
public final class SwipePage extends BasePage {

  private static final By CAROUSEL =
      By.xpath("//*[@resource-id='Carousel' or " + "@resource-id='com.wdiodemoapp:id/Carousel']");

  private static final By LOGO =
      By.xpath(
          "//*[@content-desc='WebdriverIO logo' or "
              + "@resource-id='WebdriverIO logo' or "
              + "@resource-id='com.wdiodemoapp:id/WebdriverIO logo']");

  private static final By MESSAGE =
      By.xpath("//*[@text='You found me!!!' or @content-desc='You found me!!!']");

  private static final List<String> TITLES =
      List.of(
          "FULLY OPEN SOURCE",
          "GREAT COMMUNITY",
          "JS.FOUNDATION",
          "SUPPORT VIDEOS",
          "EXTENDABLE",
          "COMPATIBLE");

  private static final double LEFT_EDGE_RATIO = 0.10;
  private static final double RIGHT_EDGE_RATIO = 0.90;
  private static final double ACTIVE_CARD_MIN_X = 0.20;
  private static final double ACTIVE_CARD_MAX_X = 0.65;

  private static final int MAX_VERTICAL_ATTEMPTS = 8;
  private static final int TOP_MARGIN = 100;
  private static final int BOTTOM_MARGIN = 80;
  private static final int CAROUSEL_MARGIN = 90;
  private static final int MIN_SCROLL_SPACE = 150;

  private static final Duration HORIZONTAL_DURATION = Duration.ofMillis(600);
  private static final Duration VERTICAL_DURATION = Duration.ofMillis(650);
  private static final Duration LOGO_TIMEOUT = Duration.ofSeconds(2);

  public SwipePage(AndroidDriver driver) {
    super(driver);
  }

  /** Verifies all six cards and both non-looping carousel boundaries. */
  public void verifyCarousel() {
    assertCard(0);

    for (int i = 1; i < TITLES.size(); i++) {
      swipeCarousel(true);
      assertCard(i);
    }

    swipeCarousel(true);
    assertCard(TITLES.size() - 1);

    for (int i = TITLES.size() - 2; i >= 0; i--) {
      swipeCarousel(false);
      assertCard(i);
    }

    swipeCarousel(false);
    assertCard(0);
  }

  private void swipeCarousel(boolean left) {
    Rectangle area = element(CAROUSEL).getRect();

    double startRatio = left ? RIGHT_EDGE_RATIO : LEFT_EDGE_RATIO;
    double endRatio = left ? LEFT_EDGE_RATIO : RIGHT_EDGE_RATIO;

    int startX = area.getX() + (int) (area.getWidth() * startRatio);
    int endX = area.getX() + (int) (area.getWidth() * endRatio);
    int y = area.getY() + area.getHeight() / 2;

    performTouch(startX, y, endX, y, HORIZONTAL_DURATION, Duration.ZERO, Duration.ZERO);
  }

  private void assertCard(int index) {
    String expectedTitle = TITLES.get(index);

    until(() -> isCardActive(expectedTitle), "Carousel card not active: " + expectedTitle);
  }

  private boolean isCardActive(String title) {
    Rectangle area = element(CAROUSEL).getRect();

    for (WebElement item : driver.findElements(text(title))) {
      if (item.isDisplayed() && isWithinActiveArea(item.getRect(), area)) {
        return true;
      }
    }

    return false;
  }

  private boolean isWithinActiveArea(Rectangle item, Rectangle carousel) {
    int centerX = item.getX() + item.getWidth() / 2;

    double relativeX = (double) (centerX - carousel.getX()) / carousel.getWidth();

    return relativeX >= ACTIVE_CARD_MIN_X && relativeX <= ACTIVE_CARD_MAX_X;
  }

  public void findHiddenLogo() {
    shown(Navigation.SWIPE);

    Assert.assertFalse(visible(LOGO), "Logo should initially be outside the viewport");

    for (int attempt = 0; attempt < MAX_VERTICAL_ATTEMPTS; attempt++) {
      scrollVertically();

      if (observe(() -> visible(LOGO) && visible(MESSAGE), LOGO_TIMEOUT)) {
        break;
      }
    }

    shown(LOGO);
    shown(MESSAGE);

    Assert.assertTrue(visible(LOGO), "WebdriverIO logo was not found after scrolling");
    Assert.assertTrue(visible(MESSAGE), "You found me!!! was not displayed");
  }

  private void scrollVertically() {
    Rectangle screen = element(Navigation.SWIPE).getRect();

    int x = screen.getX() + screen.getWidth() / 2;
    int top = screen.getY() + TOP_MARGIN;
    int bottom = screen.getY() + screen.getHeight() - BOTTOM_MARGIN;

    int startY = calculateScrollStart(top, bottom);

    performTouch(x, startY, x, top, VERTICAL_DURATION, Duration.ZERO, Duration.ZERO);
  }

  private int calculateScrollStart(int top, int bottom) {
    if (!visible(CAROUSEL)) {
      return bottom;
    }

    Rectangle carousel = element(CAROUSEL).getRect();

    int carouselTop = carousel.getY();
    int carouselBottom = carousel.getY() + carousel.getHeight();

    int upperSpace = carouselTop - top;
    int lowerSpace = bottom - carouselBottom;

    // Start outside the carousel when possible to avoid gesture interception.
    if (upperSpace >= lowerSpace && upperSpace > MIN_SCROLL_SPACE) {
      return carouselTop - CAROUSEL_MARGIN;
    }

    return bottom;
  }
}
