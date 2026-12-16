package cqc.pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.testng.Assert;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DragPage extends BasePage {
    private static final List<String> PIECES = List.of("l1", "c1", "r1", "l2", "c2", "r2", "l3", "c3", "r3");
    private static final By SUCCESS = text("Congratulations");
    private final Map<String, Rectangle> originalPieces = new LinkedHashMap<>();
    private BufferedImage initialImage;

    public DragPage(AndroidDriver driver) {
        super(driver);
    }

    public void solve() {
        initialImage = capture();
        for (String piece : PIECES) {
            originalPieces.put(piece, element(id("drag-" + piece)).getRect());
        }
        for (int i = 0; i < PIECES.size(); i++) {
            String piece = PIECES.get(i);
            Rectangle source = element(id("drag-" + piece)).getRect();
            Rectangle target = element(id("drop-" + piece)).getRect();
            BufferedImage before = capture();
            drag(source, target);
            if (i < PIECES.size() - 1) {
                until(() -> {
                    BufferedImage after = capture();
                    return difference(before, after, source) > 0.025 && difference(before, after, target) > 0.015;
                }, "Piece or drop zone did not visually change: " + piece);
            }
        }
        shown(SUCCESS);
        shown(text("You made it, click retry if you want to try it again."));
        shown(id("button-Retry"));
    }

    public void retry() {
        tap(id("button-Retry"));
        hidden(SUCCESS);
        for (String piece : PIECES) {
            shown(id("drag-" + piece));
        }
        until(() -> {
            BufferedImage reset = capture();
            return originalPieces.values().stream().allMatch(rect -> difference(initialImage, reset, rect) < 0.025);
        }, "Puzzle pieces did not return to their initial visual state");
    }

    private void drag(Rectangle from, Rectangle to) {
        int startX = from.getX() + from.getWidth() / 2;
        int startY = from.getY() + from.getHeight() / 2;
        int endX = to.getX() + to.getWidth() / 2;
        int endY = to.getY() + to.getHeight() / 2;
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence gesture = new Sequence(finger, 0);
        gesture.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        gesture.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        gesture.addAction(new org.openqa.selenium.interactions.Pause(finger, Duration.ofMillis(250)));
        gesture.addAction(finger.createPointerMove(Duration.ofMillis(900), PointerInput.Origin.viewport(), endX, endY));
        gesture.addAction(new org.openqa.selenium.interactions.Pause(finger, Duration.ofMillis(200)));
        gesture.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(gesture));
    }

    private BufferedImage capture() {
        try {
            return ImageIO.read(new ByteArrayInputStream(driver.getScreenshotAs(OutputType.BYTES)));
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read screenshot", e);
        }
    }

    private double difference(BufferedImage before, BufferedImage after, Rectangle area) {
        Assert.assertEquals(before.getWidth(), after.getWidth());
        Assert.assertEquals(before.getHeight(), after.getHeight());
        long total = 0;
        long samples = 0;
        int left = Math.max(0, area.getX() + 2);
        int top = Math.max(0, area.getY() + 2);
        int right = Math.min(before.getWidth(), area.getX() + area.getWidth() - 2);
        int bottom = Math.min(before.getHeight(), area.getY() + area.getHeight() - 2);
        for (int y = top; y < bottom; y += 2) {
            for (int x = left; x < right; x += 2) {
                int a = before.getRGB(x, y);
                int b = after.getRGB(x, y);
                total += Math.abs(((a >> 16) & 255) - ((b >> 16) & 255));
                total += Math.abs(((a >> 8) & 255) - ((b >> 8) & 255));
                total += Math.abs((a & 255) - (b & 255));
                samples++;
            }
        }
        Assert.assertTrue(samples > 0, "Empty screenshot comparison area");
        return total / (samples * 765.0);
    }
}
