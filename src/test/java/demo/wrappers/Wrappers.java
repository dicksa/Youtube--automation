package demo.wrappers;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;

public class Wrappers {

    public static void goToUrlAndWait(WebDriver driver, String url) {
        driver.get(url);
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(
                webDriver -> ((JavascriptExecutor) webDriver)
                        .executeScript("return document.readyState")
                        .equals("complete"));
    }

    public static void clickTillUnclickable(WebDriver driver, By locator) throws InterruptedException {
        while (true) {
            try {
                WebElement element = driver.findElement(locator);
                if (element.isEnabled()) {
                    element.click();
                    Thread.sleep(800);
                } else {
                    break;
                }
            } catch (Exception e) {
                break;
            }
        }
    }

    public static WebElement waitTillClickable(WebDriver driver, By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static void scrollMoviesShelfToExtremeRight(WebDriver driver) throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        By rightArrowXpath = By.xpath(
                "//span[contains(text(),'Top selling')]" +
                        "/ancestor::div[@id='dismissible']" +
                        "//div[@id='right-arrow']//button");
        while (true) {
            try {
                WebElement rightArrow = wait.until(ExpectedConditions.presenceOfElementLocated(rightArrowXpath));
                rightArrow.click();
                Thread.sleep(800);
            } catch (TimeoutException | NoSuchElementException | ElementNotInteractableException e) {
                break;
            }
        }
    }

    public static int getMusicDetails(WebDriver driver, By parentLocator) {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement parent = wait.until(
                ExpectedConditions.visibilityOfElementLocated(parentLocator));
        String playlistTitle = parent
                .findElement(By.xpath(".//h3"))
                .getText();

        System.out.println("Playlist Name: " + playlistTitle);
        String songText = parent
                .findElement(By.xpath(".//div[@class='yt-badge-shape__text']"))
                .getText();
        int songCount = Integer.parseInt(songText.replaceAll("[^\\d]", ""));
        return songCount;
    }

    public static void findElementAndClick(WebDriver driver, By locator) throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        wait.until(ExpectedConditions.visibilityOf(element));
        element.click();
        Thread.sleep(1000);
    }

    public static void findElementAndClickWE(WebDriver driver, WebElement we, By locator) {
        WebElement element = we.findElement(locator);
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView(true);", element);
        element.click();
    }

    public static String findElementAndPrint(WebDriver driver, By locator, int elementNo) {
        WebElement we = driver.findElements(locator).get(elementNo);
        String txt = we.getText();
        return txt;
    }

    public static long printLatestNewsAndReturnLikesSum(WebDriver driver) {

    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    WebElement newsSection = wait.until(
            ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//ytd-rich-section-renderer[1]")
            )
    );
    List<WebElement> newsCards = newsSection.findElements(
            By.xpath(".//ytd-rich-item-renderer")
    );

    long totalLikes = 0;

    for (int i = 0; i < Math.min(3, newsCards.size()); i++) {

        WebElement card = newsCards.get(i);

        String title = card.findElement(By.id("header")).getText();
        String body = card.findElement(By.id("body")).getText();

        System.out.println("---- News " + (i + 1) + " ----");
        System.out.println("Title : " + title);
        System.out.println("Body  : " + body);

        try {
            String likesText = card
                    .findElement(By.xpath(".//span[@id='vote-count-middle']"))
                    .getText();

            totalLikes += convertToNumericValue(likesText);

        } catch (NoSuchElementException e) {
        }
    }

    return totalLikes;
}

    public static long convertToNumericValue(String value) {
        value = value.trim().toUpperCase();
        char lastChar = value.charAt(value.length() - 1);
        int multiplier = 1;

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
        String numericPart = value.substring(0, value.length() - 1);
        double number = Double.parseDouble(numericPart);
        return (long) (number * multiplier);
    }
}
