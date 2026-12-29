package TESTNG;

import java.time.Duration;
import java.util.Properties;
import java.util.regex.*;
import javax.mail.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.*;
import org.testng.annotations.Test;
import com.aventstack.extentreports.*;
import com.aventstack.extentreports.model.Media;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class daab_ai_end_to_end {

    WebDriver driver;
    WebDriverWait wait, longWait;
    JavascriptExecutor js;

    @Test
    public void fullEndToEndFlow() throws Exception {
        ExtentReports extent = new ExtentReports();
        extent.attachReporter(new ExtentSparkReporter("test-output/ExtentReport.html"));
        ExtentTest test = extent.createTest("E2E - Brand PDF & Video AI Review");

        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(60));
        longWait = new WebDriverWait(driver, Duration.ofSeconds(120));
        js = (JavascriptExecutor) driver;

        // Read sensitive values from environment variables
        String appUrl = System.getenv().getOrDefault("APP_URL", "https://example-app.com");
        String email = System.getenv().getOrDefault("TEST_EMAIL", "testuser@example.com");
        String appPassword = System.getenv("GMAIL_APP_PASSWORD");
        String workspaceName = System.getenv().getOrDefault("WORKSPACE_NAME", "Demo Workspace");

        try {
            // 1. Login & OTP
            driver.get(appUrl);
            driver.manage().window().maximize();
            type(By.id("identifier-field"), email);
            click(By.xpath("//span[text()='Continue']"));

            wait.until(ExpectedConditions.urlContains("factor-one"));
            WebElement otpBox = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("input[maxlength='6']")));
            js.executeScript("arguments[0].focus();", otpBox);
            new Actions(driver).sendKeys(getOtp(email, appPassword)).perform();
            wait.until(ExpectedConditions.urlContains("/dashboard"));
            test.pass("1. Login Successful", snap());

            // 2. Create Brand & Upload PDF
            click(By.xpath("//*[normalize-space()='Brands']"));
            click(By.xpath("(//button[contains(., 'Create Brand')])[1]"));
            type(By.cssSelector("input[placeholder='e.g. Woodgrove IT']"), "NOVA AI");
            type(By.cssSelector("[placeholder='Brief description of this brand']"), "QA Test Brand");
            click(By.xpath("//button[normalize-space()='Next']"));

            uploadFile(System.getProperty("user.dir") + "/src/test/resources/Brand_Guidelines.pdf");
            Thread.sleep(3000);
            click(By.xpath("(//button[normalize-space()='Create Brand'])[last()]"));

            // 3. Wait 1 Min After Brand Upload
            Thread.sleep(60000);
            test.pass("2. Brand Created with PDF", snap());

            // 4. Open NOVA AI, Click "Read again" & Wait
            click(By.xpath("//*[normalize-space()='NOVA AI']"));
            jsClick(By.xpath("//button[normalize-space()='Read again']"));
            longWait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//*[contains(text(), 'Reading the guideline')]")));
            test.pass("3. Guideline Read Complete", snap());

            // 5. Open Workspace & Upload Video
            jsClick(By.cssSelector("a[data-project-root-name='" + workspaceName + "']"));
            wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/brands")));
            Thread.sleep(2000);

            uploadFile(System.getProperty("user.dir") + "/src/test/resources/Sample_Test_Video.mp4");
            Thread.sleep(5000);
            click(By.partialLinkText("Sample_Test_Video"));
            test.pass("4. Video Uploaded & Opened", snap());

            // 6. Run Review with NOVA AI & Wait Till Done
            click(By.xpath("//button[normalize-space()='Run Review']"));
            click(By.xpath("//*[normalize-space()='NOVA AI']"));
            click(By.xpath("//button[contains(., 'Start Review')]"));

            longWait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//*[contains(text(), 'Reviewing...')]")));
            longWait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(text(), 'Review complete')]")));
            test.pass("5. AI Brand Review Completed", snap());

            // 7. Play Video
            WebElement video = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("video")));
            js.executeScript("arguments[0].play();", video);
            Thread.sleep(5000);
            test.pass("6. Video Playing After Review", snap());

        } catch (Exception e) {
            test.fail(e.getMessage(), snap());
            throw e;
        } finally {
            extent.flush();
            driver.quit();
        }
    }

    // --- Easy Helper Methods ---
    void click(By by) { wait.until(ExpectedConditions.elementToBeClickable(by)).click(); }
    void jsClick(By by) { js.executeScript("arguments[0].click();", wait.until(ExpectedConditions.elementToBeClickable(by))); }
    void type(By by, String text) { wait.until(ExpectedConditions.visibilityOfElementLocated(by)).sendKeys(text); }
    void uploadFile(String path) { wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("input[type='file']"))).sendKeys(path); }

    Media snap() {
        try {
            return MediaEntityBuilder.createScreenCaptureFromBase64String(
                ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64)).build();
        } catch (Exception e) { return null; }
    }

    String getOtp(String email, String appPassword) throws Exception {
        Properties props = new Properties();
        props.put("mail.store.protocol", "imaps");
        Store store = Session.getInstance(props).getStore("imaps");
        store.connect("https://gmail.com", email, appPassword);

        for (int i = 0; i < 10; i++) {
            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_WRITE);
            Message msg = inbox.getMessage(inbox.getMessageCount());
            if (!msg.isSet(Flags.Flag.SEEN) && msg.getSubject().contains("verification code")) {
                Matcher m = Pattern.compile("\\d{6}").matcher(msg.getSubject());
                if (m.find()) { inbox.close(true); store.close(); return m.group(); }
            }
            inbox.close(false);
            Thread.sleep(3000);
        }
        throw new RuntimeException("OTP not received");
    }
}
