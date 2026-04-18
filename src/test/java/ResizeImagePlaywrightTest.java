import com.microsoft.playwright.*;
import org.testng.annotations.*;
import java.nio.file.Paths;

public class ResizeImagePlaywrightTest {
    Playwright playwright;
    Browser browser;
    Page page;

    @BeforeClass
    public void setup() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
    }

    @AfterClass
    public void tearDown() {
        browser.close();
        playwright.close();
    }

    @Test
    public void testResizeImageAndDownload() {
        // Step 1: Navigate to the Resize Image tool
        page.navigate("https://www.pixelssuite.com/resize-image");

        // Step 2: Upload the image (using image02.png from your resources)
        page.setInputFiles("input[type='file']", Paths.get("src/test/resources/image02.png"));
        System.out.println("Status: Image uploaded.");

        // Step 3: Edit the Width to 5288
        // We target the first input box in the Resize section
        // Since 'Keep aspect' is checked in your screenshot, the height will auto-adjust
        Locator widthInput = page.locator("input[type='number']").first();
        widthInput.fill(""); // Clear existing value
        widthInput.fill("5288");
        System.out.println("Status: Width updated to 5288.");

        // Step 4: Handle the Download
        // The button text in your screenshot is "Download PNG"
        Download download = page.waitForDownload(() -> {
            page.click("button:has-text('Download PNG')");
        });

        // Step 5: Save the resized image
        download.saveAs(Paths.get("target/resized_image_5288.png"));
        System.out.println("Status: Resized image downloaded and saved.");
    }
}