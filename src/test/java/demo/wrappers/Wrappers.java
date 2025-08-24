package demo.wrappers;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.channels.Pipe.SourceChannel;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;

public class Wrappers {
    /*
     * Write your selenium wrappers here
     */
    public static void goToUrlAndWait(WebDriver driver, String Url){
        driver.get(Url);
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(
            webDriver -> ((JavascriptExecutor) webDriver).executeScript("return document.readyState").equals("complete")
        );
    }

    public static void sendKeysWrapper(WebDriver driver, By locator, String textToSend){
        System.out.println("Sending Keys");
        try{
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            WebElement textInput = driver.findElement(locator);
            textInput.clear();
            textInput.sendKeys(textToSend);
            textInput.sendKeys(Keys.ENTER);
        }catch (Exception e){
            System.out.println("Exception Occured! " + e.getMessage());
        }
    }

    public static void clickTillUnclickable(WebDriver driver, By locator){
        try{
            WebElement element = driver.findElement(locator);
            while (element.isDisplayed()) {
                element.click();
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public static List<String> getMovieDetails(WebDriver driver, By locator){
        List<WebElement> movieList = driver.findElements(locator);
        String movieCategory = movieList.get(movieList.size()-1).findElement(By.xpath(".//span[contains(@class,'grid-movie-renderer-metadata')]")).getText();
        System.out.println(movieCategory);
        movieCategory = movieCategory.split(" . ")[0];
        System.out.println(movieCategory);
        String movieBadge = movieList.get(movieList.size()-1).findElement(By.xpath(".//ytd-badge-supported-renderer[contains(@class,'badge')]/div[2]/p")).getText();
        System.out.println(movieBadge);
        return Arrays.asList(movieCategory,movieBadge);
    }

    public static int getMusicDetails(WebDriver driver, By locator){
        //WebElement songsParent = driver.findElement(locator);
        //List<WebElement> musicList = songsParent.findElements(By.xpath(".//div[@id='contents']"));
        // if(musicList.size() <= 0){
        //     throw new NoSuchElementException("Expected at least 1 music item but found: " +musicList.size());
        // }
        String playlistName = driver.findElement(By.xpath(".//a[contains(@class,'wiz__title')]/span")).getText();
        System.out.println("Playlist Name: " + playlistName);
        String mostRightSongCount = driver.findElement(By.xpath(".//div[contains(@class,'wiz__text') and contains(text(),'songs')]")).getText();
        return Integer.parseInt(mostRightSongCount.split(" ")[0]);
    }

    public static void findElementAndClick(WebDriver driver, By locator) throws InterruptedException{
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        wait.until(ExpectedConditions.visibilityOf(element));
        element.click();
        Thread.sleep(1000);
    }

    public static void findElementAndClickWE(WebDriver driver, WebElement we, By locator){
        WebElement element = we.findElement(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
        element.click();
    }

    public static String findElementAndPrint(WebDriver driver, By locator, int elementNo){
        WebElement we = driver.findElements(locator).get(elementNo);
        String txt = we.getText();
        return txt;
    }

    public static String findElementAndPrintWE(WebDriver driver, By locator, WebElement we, int elementNo){
        WebElement element = we.findElements(locator).get(elementNo);
        String txt = element.getText();
        return txt;
    }

    public static long converToNumericValue(String value){
        value = value.trim().toUpperCase();
        char lastChar = value.charAt(value.length()-1);
        int multiplier =1;
        switch (lastChar) {
            case 'K':
                multiplier = 1000;
                break;
            case 'M':
                multiplier = 1000000;
                break;
            case 'B':
                multiplier = 1000000000;
                break;
            default:
                if (Character.isDigit(lastChar)) {
                    return Long.parseLong(value);
                }
                throw new IllegalArgumentException("Invalid format: " + value);
        }
        String numericPart = value.substring(0, value.length()-1);
        double number = Double.parseDouble(numericPart);
        return (long) (number * multiplier);
    }
}
