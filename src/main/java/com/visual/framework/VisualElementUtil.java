package com.visual.framework;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import ru.yandex.qatools.ashot.AShot;
import ru.yandex.qatools.ashot.Screenshot;
import ru.yandex.qatools.ashot.comparison.ImageDiff;
import ru.yandex.qatools.ashot.comparison.ImageDiffer;
import ru.yandex.qatools.ashot.shooting.ShootingStrategies;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class VisualElementUtil {

    /**
     * Captures a full-page screenshot tailored for headless Chrome.
     */
    public static BufferedImage capturePage(WebDriver driver) {
        Screenshot screenshot = new AShot()
                .shootingStrategy(ShootingStrategies.viewportPasting(100)) // Handles infinite scroll stitching
                .takeScreenshot(driver);
        return screenshot.getImage();
    }

    /**
     * Compares the live browser page against a saved baseline image asset.
     * Returns true if there are zero pixel mismatches.
     */
    public static boolean compareImages(BufferedImage actualImage, String baselinePath, String diffOutputPath) throws IOException {
        File baselineFile = new File(baselinePath);
        
        // Mode 1: If no baseline image exists yet, save the current screen as the official baseline
        if (!baselineFile.exists()) {
            ImageIO.write(actualImage, "PNG", baselineFile);
            System.out.println("[INFO] Baseline checkpoint missing. Saved current screen as baseline to: " + baselinePath);
            return true;
        }

        // Mode 2: Baseline exists. Run pixel-by-pixel differential calculations
        BufferedImage expectedImage = ImageIO.read(baselineFile);
        ImageDiff diff = new ImageDiffer().makeDiff(expectedImage, actualImage);

        // If changes are found, save an overlay highlighting the layout shifts in red
        if (diff.hasDiff()) {
            File diffFile = new File(diffOutputPath);
            File parentDir = diffFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            ImageIO.write(diff.getMarkedImage(), "PNG", diffFile);
            System.out.println("[WARNING] Visual mismatch detected! Diff overlay saved to: " + diffOutputPath);
            return false;
        }

        return true;
    }
}
