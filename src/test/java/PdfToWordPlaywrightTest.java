import com.microsoft.playwright.*;
import org.testng.annotations.*;
import java.nio.file.Paths;

public class PdfToWordPlaywrightTest {
    Playwright playwright;
    Browser browser;
    Page page;

    @BeforeClass
    public void setup() {
        playwright = Playwright.create();
        // Headless false to keep the execution visible
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
    }

    @AfterClass
    public void tearDown() {
        browser.close();
        playwright.close();
    }

    @Test
    public void testPdfToWordConversion() {
        // Step 1: Navigate to the PDF to Word tool
        page.navigate("https://www.pixelssuite.com/pdf-to-word");

        // Step 2: Upload the PDF file
        // UPDATED: Changed 'sample_document.pdf' to 'sample.pdf' to match your folder
        page.setInputFiles("input[type='file']", Paths.get("src/test/resources/sample.pdf"));
        System.out.println("Status: PDF file uploaded.");

        // Step 3: Trigger the Conversion
        page.click("button:has-text('Convert to Word')");
        System.out.println("Status: Conversion started...");

        // Step 4: Handle the Download
        Download download = page.waitForDownload(() -> {
            // Depending on the site, you might need to click a 'Download' button
            // that appears after processing. If it's automatic, this block stays as is.
        });

        // Step 5: Save the Word document
        download.saveAs(Paths.get("target/converted_sample.docx"));
        System.out.println("Status: File converted and saved to target folder.");
    }

}