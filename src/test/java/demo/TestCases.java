package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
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
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.time.Duration;
import java.util.List;
import java.util.logging.Level;

import demo.utils.ExcelDataProvider;
// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases extends ExcelDataProvider{ // Lets us read the data
        ChromeDriver driver;

        /*
         * TODO: Write your tests here with testng @Test annotation.
         * Follow `testCase01` `testCase02`... format or what is provided in
         * instructions
         */

        /*
         * Do not change the provided methods unless necessary, they will help in
         * automation and assessment
         */
        @BeforeTest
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
                driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

                driver.manage().window().maximize();
        }

        @BeforeMethod
        public void goToYT() throws InterruptedException{
                Wrappers.goToUrlAndWait(driver, "https://www.youtube.com/");
                Thread.sleep((new java.util.Random().nextInt(3)+2) * 1000);
        }

        @Test(enabled = true)
        public void testCase01() throws InterruptedException{
                System.out.println("Start Test case 01");
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
                By aboutlocator = By.xpath("//a[contains(text(),'About')]");
                wait.until(ExpectedConditions.elementToBeClickable(aboutlocator));
                Wrappers.findElementAndClick(driver, aboutlocator);
                By youtubeContentLocator = By.xpath("//section[@class='ytabout__content']");
                String content = Wrappers.findElementAndPrint(driver, youtubeContentLocator, 0);
                System.out.println(content);
        }

        @Test(enabled = true)
        public void testCase02() throws InterruptedException{
                System.out.println("Start Test case 02");
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
                Wrappers.findElementAndClick(driver, By.xpath("//a[@title='Movies']"));
                Thread.sleep((new java.util.Random().nextInt(3)+2) * 1000);
                By rightArrow = By.xpath("//span[contains(text(),'Top selling')]/ancestor::div[@id='dismissible']//div[@id='right-arrow']/ytd-button-renderer");
                wait.until(ExpectedConditions.elementToBeClickable(rightArrow));
                Wrappers.clickTillUnclickable(driver, rightArrow);
                Thread.sleep((new java.util.Random().nextInt(3)+2) * 1000);
                By movieList = By.xpath("//span[contains(text(),'Top selling')]/ancestor::div[@id='dismissible']//ytd-grid-movie-renderer");
                wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(movieList));
                List<String> movieCategoryDetails = Wrappers.getMovieDetails(driver, movieList);
                SoftAssert sa = new SoftAssert();
                String movieCategory = movieCategoryDetails.get(0);
                sa.assertTrue(movieCategory.equals("comedy")||movieCategory.equals("Action & adventure")||movieCategory.equals("Drama")||movieCategory.equals("Indian cinema"));
                String movieBadge = movieCategoryDetails.get(1);
                sa.assertTrue(movieBadge.equals("A")||movieBadge.equals("U/A 13+")||movieBadge.equals("U/A"));
                sa.assertAll();
        }

        @Test(enabled = true)
        public void testCase03() throws InterruptedException{
                System.out.println("Start Test case 03");
                Wrappers.findElementAndClick(driver, By.xpath("//a[@title='Music']"));
                Thread.sleep((new java.util.Random().nextInt(3)+2) * 1000);
                By locator_musicDetail = By.xpath("(//div[@id='contents']/ytd-rich-item-renderer[4])[4]");
                int songCount = Wrappers.getMusicDetails(driver, locator_musicDetail);
                SoftAssert sa = new SoftAssert();
                sa.assertTrue(songCount<=50);
        }

        @Test(enabled = true)
        public void testCase04() throws InterruptedException{
                System.out.println("Start Test case 04");
                Wrappers.findElementAndClick(driver, By.xpath("//a[@title='News']"));
                Thread.sleep((new java.util.Random().nextInt(3)+2) * 1000);
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

                WebElement contentCards = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[@id='rich-shelf-header-container' and contains(.,'Latest news post')]/ancestor::div[@id='dismissible']")));
                Thread.sleep((new java.util.Random().nextInt(3)+2) * 1000);
                long sumOfVotes = 0;
                for(int i=0; i<3; i++){
                        System.out.println(Wrappers.findElementAndPrintWE(driver, By.xpath("//div[@id='header']"), contentCards, i));
                        System.out.println(Wrappers.findElementAndPrintWE(driver, By.xpath("//div[@id='body']"), contentCards, i));
                        try{
                                String res = Wrappers.findElementAndPrintWE(driver, By.xpath("//span[@id='vote-count-middle']"), contentCards, i);
                                sumOfVotes = sumOfVotes + Wrappers.converToNumericValue(res);
                        }catch(NoSuchElementException e){
                                System.out.println("Vote not present - " + e.getMessage());
                        }
                        Thread.sleep((new java.util.Random().nextInt(3)+2) * 1000);
                }
                System.out.println(sumOfVotes);
                System.out.println("End Test case 04");
        }

        @AfterTest
        public void endTest() {
                driver.close();
                driver.quit();

        }
}