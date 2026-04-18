import com.microsoft.playwright.*;
import org.testng.annotations.*;
import java.nio.file.Paths;

public class CropImagePlaywrightTest {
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
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    @Test
    public void testImageCropping() {
        page.navigate("https://www.pixelssuite.com/crop-image");

        page.setInputFiles("input[type='file']", Paths.get("src/test/resources/image02.png"));
        System.out.println("[INFO] Image uploaded for cropping.");

        Locator widthInput = page.locator("input[type='number']").first();
        widthInput.fill("");
        widthInput.fill("200");

        Locator heightInput = page.locator("input[type='number']").nth(1);
        heightInput.fill("");
        heightInput.fill("150");
        System.out.println("[INFO] Crop dimensions set to 200x150.");

        Download download = page.waitForDownload(() -> {
            page.click("button:has-text('Download PNG')");
        });

        download.saveAs(Paths.get("target/cropped_image.png"));
        System.out.println("[PASS] Cropped image saved to target folder.");
    }
}