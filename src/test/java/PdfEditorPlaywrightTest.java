import com.microsoft.playwright.*;
import org.testng.annotations.*;
import java.nio.file.Paths;

public class PdfEditorPlaywrightTest {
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
    public void testPdfEditorUploadDownload() {
        // Step 1: Navigate to the PDF Editor
        page.navigate("https://www.pixelssuite.com/pdf-editor");

        // Step 2: Upload the PDF
        // Using sample.pdf from your resources folder
        page.setInputFiles("input[type='file']", Paths.get("src/test/resources/sample.pdf"));
        System.out.println("Status: PDF uploaded to editor.");

        // Step 3: Handle the Download
        // We click the blue 'Download' button in the toolbar
        Download download = page.waitForDownload(() -> {
            page.click("button:has-text('Download')");
        });

        // Step 4: Save the result
        download.saveAs(Paths.get("target/downloaded_from_editor.pdf"));
        System.out.println("Status: PDF downloaded successfully from editor.");
    }
}