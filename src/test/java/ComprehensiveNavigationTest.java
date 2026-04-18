import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.testng.annotations.*;
import static org.testng.Assert.assertTrue;

public class ComprehensiveNavigationTest {
    Playwright playwright;
    Browser browser;
    Page page;

    @BeforeClass
    public void setup() {
        playwright = Playwright.create();
        // Headless false is essential for your Viva demonstration [cite: 98]
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
    }

    @AfterClass
    public void tearDown() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @Test
    public void testAllNavigationElements() {
        // Step 1: Navigate to the system URL [cite: 16]
        page.navigate("https://www.pixelssuite.com/");
        System.out.println("Status: Home page loaded.");

        // --- SECTION 1: Home Page Tool Cards ---
        // Testing Image to PDF navigation [cite: 18]
        page.click("text=Image → PDF");
        assertTrue(page.url().contains("image-to-pdf"), "Navigation to Image to PDF failed");
        System.out.println("Status: Verified Image to PDF Card.");
        page.goBack();

        // Testing PDF Editor navigation via "Open Editor" [cite: 18]
        page.click("text=Open Editor →");
        assertTrue(page.url().contains("pdf-editor"), "Navigation to PDF Editor failed");
        System.out.println("Status: Verified PDF Editor Card.");
        page.navigate("https://www.pixelssuite.com/"); // Returning home to reset state

        // --- SECTION 2: Navbar Dropdowns (Synchronization Fix) ---
        System.out.println("Testing Navbar Dropdowns...");

        // 1. Document Converter Dropdown
        page.hover("text=Document Converter");
        // Waiting for the state to be VISIBLE to prevent TimeoutErrors
        page.waitForSelector("a:has-text('PDF → Word')",
                new Page.WaitForSelectorOptions().setState(WaitForSelectorState.VISIBLE));
        page.click("a:has-text('PDF → Word')");
        assertTrue(page.url().contains("pdf-to-word"), "Dropdown navigation to PDF to Word failed");
        System.out.println("Status: Verified Document Converter Dropdown.");

        // 2. Resize Dropdown
        page.hover("text=Resize");
        page.waitForSelector("a:has-text('Batch Resize')",
                new Page.WaitForSelectorOptions().setState(WaitForSelectorState.VISIBLE));
        page.click("a:has-text('Batch Resize')");
        assertTrue(page.url().contains("batch-resize"), "Dropdown navigation to Batch Resize failed");
        System.out.println("Status: Verified Resize Dropdown.");

        // --- SECTION 3: 'More Tools' Navigation ---
        page.hover("text=More");
        page.waitForSelector("text=Meme Generator",
                new Page.WaitForSelectorOptions().setState(WaitForSelectorState.VISIBLE));
        page.click("text=Meme Generator");
        assertTrue(page.url().contains("meme-generator"), "Navigation to Meme Generator failed");

        System.out.println("Final Status: All essential navigation paths verified successfully.");
    }
}