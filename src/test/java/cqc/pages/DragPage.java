package cqc.pages;

import io.appium.java_client.android.AndroidDriver;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Rectangle;
import org.testng.Assert;

/** Automates the nine-piece puzzle and verifies its visual state. */
public final class DragPage extends BasePage {

  private static final List<String> PIECES =
      List.of("l1", "c1", "r1", "l2", "c2", "r2", "l3", "c3", "r3");

  private static final By SUCCESS = text("Congratulations");

  private static final By SUCCESS_MESSAGE =
      text("You made it, click retry if you want to try it again.");

  private static final By RETRY_BUTTON = id("button-Retry");

  private static final double PIECE_CHANGE_THRESHOLD = 0.025;
  private static final double DROP_CHANGE_THRESHOLD = 0.015;

  private static final int PIXEL_MARGIN = 2;
  private static final int SAMPLE_INTERVAL = 2;
  private static final int CHANNEL_MASK = 255;
  private static final double MAX_RGB_DIFFERENCE = 765.0;

  private static final Duration DRAG_DURATION = Duration.ofMillis(900);
  private static final Duration HOLD_BEFORE_DRAG = Duration.ofMillis(250);
  private static final Duration HOLD_AFTER_DRAG = Duration.ofMillis(200);

  private final Map<String, Rectangle> originalPieces = new LinkedHashMap<>();

  private BufferedImage initialImage;

  public DragPage(AndroidDriver driver) {
    super(driver);
  }

  /** Solves the puzzle using visual comparisons and completion-state verification. */
  public void solve() {
    rememberInitialState();

    for (int i = 0; i < PIECES.size(); i++) {
      String piece = PIECES.get(i);

      Rectangle source = element(id("drag-" + piece)).getRect();
      Rectangle target = element(id("drop-" + piece)).getRect();

      BufferedImage before = capture();

      drag(source, target);

      // The completion overlay obscures the final piece and its drop zone.
      if (i < PIECES.size() - 1) {
        verifyPlacement(piece, before, source, target);
      }
    }

    shown(SUCCESS);
    shown(SUCCESS_MESSAGE);
    shown(RETRY_BUTTON);
  }

  private void rememberInitialState() {
    originalPieces.clear();
    initialImage = capture();

    for (String piece : PIECES) {
      originalPieces.put(piece, element(id("drag-" + piece)).getRect());
    }
  }

  private void verifyPlacement(
      String piece, BufferedImage before, Rectangle source, Rectangle target) {

    until(
        () -> {
          BufferedImage after = capture();

          boolean pieceChanged = difference(before, after, source) > PIECE_CHANGE_THRESHOLD;

          boolean dropChanged = difference(before, after, target) > DROP_CHANGE_THRESHOLD;

          return pieceChanged && dropChanged;
        },
        "Piece or drop zone did not visually change: " + piece);
  }

  public void retry() {
    tap(RETRY_BUTTON);

    hidden(SUCCESS);
    hidden(SUCCESS_MESSAGE);

    for (String piece : PIECES) {
      shown(id("drag-" + piece));
    }

    until(this::isPuzzleReset, "Puzzle pieces did not return to their initial visual state");
  }

  private boolean isPuzzleReset() {
    BufferedImage reset = capture();

    return originalPieces.values().stream()
        .allMatch(rect -> difference(initialImage, reset, rect) < PIECE_CHANGE_THRESHOLD);
  }

  private void drag(Rectangle from, Rectangle to) {
    int startX = from.getX() + from.getWidth() / 2;
    int startY = from.getY() + from.getHeight() / 2;

    int endX = to.getX() + to.getWidth() / 2;
    int endY = to.getY() + to.getHeight() / 2;

    performTouch(startX, startY, endX, endY, DRAG_DURATION, HOLD_BEFORE_DRAG, HOLD_AFTER_DRAG);
  }

  private BufferedImage capture() {
    try {
      BufferedImage image =
          ImageIO.read(new ByteArrayInputStream(driver.getScreenshotAs(OutputType.BYTES)));

      if (image == null) {
        throw new IllegalStateException("Screenshot could not be decoded");
      }

      return image;
    } catch (IOException e) {
      throw new IllegalStateException("Unable to read screenshot", e);
    }
  }

  /**
   * Calculates the normalized mean RGB difference within an element's bounds.
   *
   * <p>Visual comparison is necessary because placed pieces remain in the native hierarchy with
   * reduced opacity. Pixel sampling reduces image-processing overhead.
   */
  private double difference(BufferedImage before, BufferedImage after, Rectangle area) {
    Assert.assertEquals(before.getWidth(), after.getWidth());
    Assert.assertEquals(before.getHeight(), after.getHeight());

    int left = Math.max(0, area.getX() + PIXEL_MARGIN);
    int top = Math.max(0, area.getY() + PIXEL_MARGIN);

    int right = Math.min(before.getWidth(), area.getX() + area.getWidth() - PIXEL_MARGIN);

    int bottom = Math.min(before.getHeight(), area.getY() + area.getHeight() - PIXEL_MARGIN);

    long total = 0;
    long samples = 0;

    for (int y = top; y < bottom; y += SAMPLE_INTERVAL) {
      for (int x = left; x < right; x += SAMPLE_INTERVAL) {
        total += pixelDifference(before.getRGB(x, y), after.getRGB(x, y));
        samples++;
      }
    }

    Assert.assertTrue(samples > 0, "Empty screenshot comparison area");

    return total / (samples * MAX_RGB_DIFFERENCE);
  }

  private int pixelDifference(int first, int second) {
    int red = Math.abs(((first >> 16) & CHANNEL_MASK) - ((second >> 16) & CHANNEL_MASK));

    int green = Math.abs(((first >> 8) & CHANNEL_MASK) - ((second >> 8) & CHANNEL_MASK));

    int blue = Math.abs((first & CHANNEL_MASK) - (second & CHANNEL_MASK));

    return red + green + blue;
  }
}
