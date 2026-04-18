import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.testng.Assert;
import org.testng.annotations.*;
import java.nio.file.Paths;
import java.io.File;

public class FlipImagePlaywrightTest {
    private Playwright playwright;
    private Browser browser;
    private Page page;

    private static final String URL = "https://www.pixelssuite.com/flip-image";
    private static final String TEST_IMAGE = "src/test/resources/image02.png";
    private static final String SAVE_PATH = "target/flipped_result.png";

    @BeforeClass
    public void setup() {
        playwright = Playwright.create();
        // Visible browser for Viva demonstration
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
    }

    @AfterClass
    public void tearDown() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    @Test(description = "Automated test to upload, flip horizontally and vertically, and download")
    public void testFlipImageFlow() {
        // Step 1: Navigate
        page.navigate(URL);
        System.out.println("[INFO] Navigated to Flip Image tool.");

        // Step 2: Upload
        page.setInputFiles("input[type='file']", Paths.get(TEST_IMAGE));
        System.out.println("[INFO] Image uploaded successfully.");

        // Step 3: Wait for processing and check Flip options
        // Using 'check' ensures the checkboxes are ticked regardless of their state
        page.waitForSelector("text=Flip Horizontal", new Page.WaitForSelectorOptions().setState(WaitForSelectorState.VISIBLE));

        page.check("input[type='checkbox'] >> nth=0"); // Flip Horizontal
        System.out.println("[INFO] Flip Horizontal enabled.");

        page.check("input[type='checkbox'] >> nth=1"); // Flip Vertical
        System.out.println("[INFO] Flip Vertical enabled.");

        // Step 4: Download the result
        // Handling the download stream directly
        Download download = page.waitForDownload(() -> {
            page.click("button:has-text('Download PNG')");
        });

        // Step 5: Save and confirm
        download.saveAs(Paths.get(SAVE_PATH));
        Assert.assertTrue(new File(SAVE_PATH).exists(), "[FAIL] Flipped image not found in target.");

        System.out.println("[PASS] Flip Image test successful. File saved to: " + SAVE_PATH);
    }
}