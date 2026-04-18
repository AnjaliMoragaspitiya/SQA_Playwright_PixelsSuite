import com.microsoft.playwright.*;
import org.testng.annotations.*;
import java.nio.file.Paths;

public class WordToPdfPlaywrightTest {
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
    public void testWordToPdfConversion() {
        // Step 1: Navigate to the Word to PDF tool
        page.navigate("https://www.pixelssuite.com/word-to-pdf");

        // Step 2: Upload the Word file
        // Using sample.docx which was visible in your resources folder
        page.setInputFiles("input[type='file']", Paths.get("src/test/resources/sample.docx"));
        System.out.println("Status: Word file uploaded.");

        // Step 3: Trigger the Conversion
        // The button text in your screenshot is "Convert to PDF"
        page.click("button:has-text('Convert to PDF')");
        System.out.println("Status: Conversion process started...");

        // Step 4: Handle the Download
        Download download = page.waitForDownload(() -> {
            // Note: If the site requires a second click on a 'Download' button 
            // after the progress bar finishes, add it here.
        });

        // Step 5: Save the PDF result
        download.saveAs(Paths.get("target/converted_from_word.pdf"));
        System.out.println("Status: File successfully converted to PDF and saved.");
    }
}