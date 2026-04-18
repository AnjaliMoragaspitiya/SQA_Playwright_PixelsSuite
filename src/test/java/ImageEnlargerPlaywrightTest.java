import com.microsoft.playwright.*;
import org.testng.annotations.*;
import java.nio.file.Paths;

public class ImageEnlargerPlaywrightTest {
    Playwright playwright;
    Browser browser;
    Page page;

    @BeforeClass
    public void setup() {
        playwright = Playwright.create();
        // Headless false for your Viva demonstration [cite: 109]
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
    }

    @AfterClass
    public void tearDown() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    @Test
    public void testImageEnlarging() {
        // Step 1: Navigate to the tool URL [cite: 16]
        page.navigate("https://www.pixelssuite.com/image-enlarger");

        // Step 2: Native File Upload
        // Using image01.jpg from your resources folder
        page.setInputFiles("input[type='file']", Paths.get("src/test/resources/image01.jpg"));
        System.out.println("Status: Image uploaded for enlarging.");

        // Step 3: Adjust Scale Slider
        // In your screenshot, the scale is set to 170%
        // We use the fill method to set the value of the range input
        Locator scaleSlider = page.locator("input[type='range']");
        scaleSlider.fill("170");
        System.out.println("Status: Scale adjusted to 170%.");

        // Step 4: Wait for processing and Download
        // The button text in the screenshot is "Download PNG"
        Download download = page.waitForDownload(() -> {
            page.click("button:has-text('Download PNG')");
        });

        // Step 5: Save the enlarged image to the target folder
        download.saveAs(Paths.get("target/enlarged_image.png"));
        System.out.println("Status: Enlarged image saved successfully.");
    }
}