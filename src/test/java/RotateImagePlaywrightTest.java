import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.testng.Assert;
import org.testng.annotations.*;
import java.nio.file.Paths;
import java.io.File;

public class RotateImagePlaywrightTest {
    private Playwright playwright;
    private Browser browser;
    private Page page;

    private static final String URL = "https://www.pixelssuite.com/rotate-image";
    private static final String TEST_IMAGE = "src/test/resources/image02.png";
    private static final String SAVE_PATH = "target/rotated_result.png";

    @BeforeClass
    public void setup() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
    }

    @AfterClass
    public void tearDown() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    @Test(description = "Automated test to upload, rotate using slider/buttons, and download")
    public void testRotateImageFlow() {
        page.navigate(URL);
        System.out.println("[INFO] Navigated to Rotate Image tool.");

        // Step 1: Upload image
        page.setInputFiles("input[type='file']", Paths.get(TEST_IMAGE));
        System.out.println("[INFO] Image uploaded.");

        // Step 2: Interact with Rotation Buttons
        // Clicking the +90 button
        page.click("button:has-text('+90°')");
        System.out.println("[INFO] Rotated +90 degrees via button.");

        // Step 3: Interact with the Angle Slider
        // In this tool, the slider typically ranges from 0 to 360
        Locator angleSlider = page.locator("input[type='range']");
        angleSlider.fill("180");
        System.out.println("[INFO] Slider adjusted to 180 degrees.");

        // Step 4: Handle Download
        page.waitForSelector("button:has-text('Download Rotated')",
                new Page.WaitForSelectorOptions().setState(WaitForSelectorState.VISIBLE));

        Download download = page.waitForDownload(() -> {
            page.click("button:has-text('Download Rotated')");
        });

        // Step 5: Save and Verify
        download.saveAs(Paths.get(SAVE_PATH));
        Assert.assertTrue(new File(SAVE_PATH).exists(), "[FAIL] Rotated file not saved.");

        System.out.println("[PASS] Rotate Image test successful. File saved to: " + SAVE_PATH);
    }
}