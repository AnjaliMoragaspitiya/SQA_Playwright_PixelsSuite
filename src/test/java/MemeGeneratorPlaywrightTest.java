import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.testng.Assert;
import org.testng.annotations.*;
import java.nio.file.Paths;
import java.io.File;

public class MemeGeneratorPlaywrightTest {

    private Playwright playwright;
    private Browser browser;
    private Page page;

    private static final String URL = "https://www.pixelssuite.com/meme-generator";
    private static final String TEST_IMAGE = "src/test/resources/image02.png";
    private static final String DOWNLOAD_PATH = "target/generated_meme.png";

    @BeforeClass
    public void setup() {
        playwright = Playwright.create();
        // Set headless to false to see the execution during your Viva
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
    }

    @AfterClass
    public void tearDown() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    @Test(description = "Verify meme generation with top & bottom text overlays using Playwright")
    public void testMemeGeneration() {

        // 1. Open the page
        page.navigate(URL);
        System.out.println("[INFO] Navigated to Meme Generator.");

        // 2. Upload the base image
        // Playwright handles hidden inputs automatically; no need for JS execution to unhide
        page.setInputFiles("input[type='file']", Paths.get(TEST_IMAGE));
        System.out.println("[INFO] Image uploaded.");

        // 3. Wait for canvas/preview to confirm UI is ready
        page.waitForSelector("canvas, .preview-area img",
                new Page.WaitForSelectorOptions().setState(WaitForSelectorState.ATTACHED));
        System.out.println("[INFO] Preview rendered — UI is ready.");

        // 4. Locate and fill text inputs
        // Playwright's fill() automatically clears and triggers 'input'/'change' events for React
        Locator textInputs = page.locator("input.border.rounded.w-full");

        Assert.assertTrue(textInputs.count() >= 2,
                "Expected at least 2 text inputs but found: " + textInputs.count());

        textInputs.nth(0).fill("SQA ASSIGNMENT");
        System.out.println("[INFO] Top text entered.");

        textInputs.nth(1).fill("2026 SUCCESS");
        System.out.println("[INFO] Bottom text entered.");

        // 5. Click "Download Meme" and handle the download stream
        // Playwright captures the download event directly, avoiding folder polling
        Download download = page.waitForDownload(() -> {
            page.click("button:has-text('Download')");
        });

        // 6. Save the downloaded file
        download.saveAs(Paths.get(DOWNLOAD_PATH));

        File downloadedFile = new File(DOWNLOAD_PATH);
        Assert.assertTrue(downloadedFile.exists(), "Meme download failed — file not found in target folder.");
        System.out.println("[PASS] Meme Generator test passed. File saved to: " + DOWNLOAD_PATH);
    }
}