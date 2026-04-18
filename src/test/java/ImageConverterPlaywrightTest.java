import com.microsoft.playwright.*;
import org.testng.annotations.*;
import java.nio.file.Paths;

public class ImageConverterPlaywrightTest {
    Playwright playwright;
    Browser browser;
    Page page;

    @BeforeClass
    public void setup() {
        playwright = Playwright.create();
        // launch options help us see the browser for your Viva demo
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
    }

    @AfterClass
    public void tearDown() {
        browser.close();
        playwright.close();
    }

    @Test
    public void testImageConversion() {
        // Step 1: Navigate to the tool
        page.navigate("https://www.pixelssuite.com/convert-to-jpg");

        // Step 2: Native File Upload
        // No need to unhide elements! Playwright finds the file input automatically.
        page.setInputFiles("input[type='file']", Paths.get("src/test/resources/image02.png"));
        System.out.println("Status: Image uploaded.");

        // Step 3: Wait for conversion and Download
        // We 'catch' the download event when the button is clicked
        Download download = page.waitForDownload(() -> {
            page.click("button:has-text('Download')");
        });

        // Step 4: Save the result
        download.saveAs(Paths.get("target/converted_image.jpg"));
        System.out.println("Status: Image converted and saved to target folder.");
    }
}