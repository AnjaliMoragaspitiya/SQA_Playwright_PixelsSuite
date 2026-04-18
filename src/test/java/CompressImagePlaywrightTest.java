import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.testng.Assert;
import org.testng.annotations.*;
import java.nio.file.Paths;
import java.io.File;

public class CompressImagePlaywrightTest {
    private Playwright playwright;
    private Browser browser;
    private Page page;

    // Constants for the test
    private static final String URL = "https://www.pixelssuite.com/compress-image";
    private static final String TEST_IMAGE = "src/test/resources/image01.jpg";
    private static final String SAVE_PATH = "target/compressed_result.jpg";

    @BeforeClass
    public void setup() {
        playwright = Playwright.create();
        // Headless false is critical for your Viva demonstration marks [cite: 109]
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
    }

    @AfterClass
    public void tearDown() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    @Test(description = "Automated test to upload, adjust slider to 80%, and download compressed image")
    public void testFullCompressionFlow() {
        page.navigate(URL);
        page.setInputFiles("input[type='file']", Paths.get(TEST_IMAGE));

        page.waitForSelector("input[type='range']",
                new Page.WaitForSelectorOptions().setState(WaitForSelectorState.VISIBLE));

        Locator qualitySlider = page.locator("input[type='range']");

        // FIX: Use decimal value 0.8 to represent 80%
        qualitySlider.fill("0.8");
        System.out.println("[INFO] Slider adjusted to 0.8 (80% quality).");

        Download download = page.waitForDownload(() -> {
            page.click("button:has-text('Download')");
        });

        download.saveAs(Paths.get(SAVE_PATH));
        Assert.assertTrue(new File(SAVE_PATH).exists());

        System.out.println("[PASS] Full flow complete. File saved.");
    }
}