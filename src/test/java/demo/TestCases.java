package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import org.testng.annotations.AfterClass;

import java.sql.Wrapper;
import java.time.Duration;
import java.util.List;
import java.util.logging.Level;

import javax.swing.text.Utilities;

import demo.utils.ExcelDataProvider;

import demo.wrappers.Wrappers;

public class TestCases extends ExcelDataProvider {
        ChromeDriver driver;

        @Test(enabled = true)
        public void testCase01() throws InterruptedException {
                By aboutLocator = By.xpath("//a[contains(text(),'About')]");
                Wrappers.findElementAndClick(driver, aboutLocator);

                By youtubeContentLocator = By.xpath("//section[@class='ytabout__content']");
                String content = Wrappers.findElementAndPrint(driver, youtubeContentLocator, 0);
                System.out.println(content);
        }

        @Test(enabled = true)
        public void testCase02() throws InterruptedException {
                SoftAssert softAssert = new SoftAssert();
                By moviesTab = By.xpath("//a[@title='Movies']");
                By movieCategory = By.xpath("//ytd-grid-movie-renderer[last()]" +
                                "//span[contains(@class,'grid-movie-renderer-metadata')]");
                By movieBadge = By.xpath("(//ytd-grid-movie-renderer[last()]" +
                                "//ytd-badge-supported-renderer[contains(@class,'badges style-scope')]" +
                                "//badge-shape)[2]");
                Wrappers.waitTillClickable(driver, moviesTab).click();
                Wrappers.scrollMoviesShelfToExtremeRight(driver);
                String categoryText = driver.findElement(movieCategory).getText();
                softAssert.assertFalse(categoryText.isEmpty(),
                                "Movie category should not be empty");
                boolean badgeDisplayed = driver.findElement(movieBadge).isDisplayed();
                softAssert.assertTrue(badgeDisplayed,
                                "Movie generic badge should be present");

                softAssert.assertAll();
        }

        @Test(enabled = true)
        public void testCase03() throws InterruptedException {

                Wrappers.findElementAndClick(driver, By.xpath("//a[@title='Music']"));
                By locator_musicDetail = By.xpath(
                                "//ytd-rich-section-renderer[1]//ytd-rich-item-renderer[not(@hidden)][last()]");
                int songCount = Wrappers.getMusicDetails(driver, locator_musicDetail);
                SoftAssert sa = new SoftAssert();
                sa.assertTrue(songCount <= 50);
                sa.assertAll();
        }

        @Test(enabled = true)
        public void testCase04() throws InterruptedException {
                Wrappers.findElementAndClick(driver, By.xpath("(//a[@title='Show more'])[1]"));
                Wrappers.findElementAndClick(driver, By.xpath("//a[@title='News']"));

                long totalLikes = Wrappers.printLatestNewsAndReturnLikesSum(driver);

                System.out.println("Total Likes of first 3 news posts: " + totalLikes);
        }
        // @ Test(enabled = true)
        // public void testCase05() {
        // }
        @BeforeMethod
        public void startBrowser() {
                System.setProperty("java.util.logging.config.file", "logging.properties");

                // NOT NEEDED FOR SELENIUM MANAGER
                // WebDriverManager.chromedriver().timeout(30).setup();

                ChromeOptions options = new ChromeOptions();
                LoggingPreferences logs = new LoggingPreferences();

                logs.enable(LogType.BROWSER, Level.ALL);
                logs.enable(LogType.DRIVER, Level.ALL);
                options.setCapability("goog:loggingPrefs", logs);
                options.addArguments("--remote-allow-origins=*");

                System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

                driver = new ChromeDriver(options);
                driver.manage().window().maximize();
                Wrappers.goToUrlAndWait(driver, "https://www.youtube.com");
        }

        @AfterMethod
        public void endTest() {
                driver.quit();

        }
}