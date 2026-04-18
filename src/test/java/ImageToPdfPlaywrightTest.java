import com.microsoft.playwright.*;
import org.testng.annotations.*;
import java.nio.file.Paths;

public class ImageToPdfPlaywrightTest {
    Playwright playwright;
    Browser browser;
    Page page;

    @BeforeClass
    public void setup() {
        playwright = Playwright.create();
        // Headless false so you can see the interaction during development
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
    }

    @AfterClass
    public void tearDown() {
        browser.close();
        playwright.close();
    }

    @Test
    public void testImageToPdfConversion() {
        // Step 1: Navigate to the Image to PDF tool
        page.navigate("https://www.pixelssuite.com/image-to-pdf");

        // Step 2: Native File Upload
        // Using the same file input selector as your previous tool
        page.setInputFiles("input[type='file']", Paths.get("src/test/resources/image02.png"));
        System.out.println("Status: Image uploaded.");

        // Step 3: Configure Settings (Optional - matching the screenshot)
        // Selecting 'A4' and 'Portrait' (these are usually default, but good for stability)
        page.click("button:has-text('A4')");
        page.click("button:has-text('Portrait')");
        System.out.println("Status: Settings configured (A4, Portrait).");

        // Step 4: Click 'Create PDF' and wait for the download
        // In the screenshot, the button text is "Create PDF"
        Download download = page.waitForDownload(() -> {
            page.click("button:has-text('Create PDF')");
        });

        // Step 5: Save the result
        download.saveAs(Paths.get("target/output_document.pdf"));
        System.out.println("Status: PDF created and saved to target folder.");
    }
}