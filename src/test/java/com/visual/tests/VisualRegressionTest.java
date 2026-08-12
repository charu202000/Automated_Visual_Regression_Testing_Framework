package com.visual.tests;

import com.visual.framework.VisualElementUtil;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.time.Duration;

public class VisualRegressionTest {

    private WebDriver driver;
    private final String baselineImg = "./src/test/resources/baselines/sauce_landing.png";
    private final String diffImg     = "./target/visual-diffs/sauce_landing_diff.png";

    @BeforeClass
    public void setup() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1920,1080"); // Lock screen dimensions to ensure pixel alignment

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
    }

    @Test
    public void testLandingPageLayout() throws IOException {
        driver.get("https://saucedemo.com");

        // 1. Capture the live browser view canvas
        BufferedImage livePageImage = VisualElementUtil.capturePage(driver);

        // 2. Perform pixel alignment comparison checks
        boolean isVisualMatch = VisualElementUtil.compareImages(livePageImage, baselineImg, diffImg);

        // Assert that the visual design matches the baseline precisely
        Assert.assertTrue(isVisualMatch, "Visual layout shift detected on landing screen! Review diff folder overlay.");
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
