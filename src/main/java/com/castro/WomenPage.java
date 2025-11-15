package com.castro;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.apache.commons.io.FileUtils;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.List;

public class WomenPage {
    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;

    // סלקטורים
    private By sortDropdown = By.id("sorter");
    private By descendingOrder = By.cssSelector("a.sorter-action.sort-asc");
    private By productLinks = By.cssSelector("a.product_quickview.product-quickview-trigger");
    private By allProducts = By.cssSelector(".category_products .product-item");

    public WomenPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(40));
        this.js = (JavascriptExecutor) driver;
    }

    // 🔽 מיון לפי מחיר יורד עם צילום מסך לפני ואחרי
    public void sortByPriceDescending() {
        try {
            takeScreenshot("before_sort");

            wait.until(ExpectedConditions.presenceOfElementLocated(sortDropdown));
            WebElement dropdown = driver.findElement(sortDropdown);
            js.executeScript("arguments[0].scrollIntoView(true);", dropdown);

            Select select = new Select(dropdown);
            select.selectByValue("high_to_low");
            System.out.println("⬇️ נבחר מיון לפי מחיר - מגבוה לנמוך");

            // ננסה ללחוץ על כפתור 'סדר יורד' אם הוא מופיע
            List<WebElement> arrows = driver.findElements(descendingOrder);
            if (!arrows.isEmpty()) {
                WebElement arrow = arrows.get(0);
                js.executeScript("arguments[0].click();", arrow);
                System.out.println("🔽 הופעל סדר יורד בהצלחה");
            } else {
                System.out.println("⚠️ כפתור 'סדר יורד' לא הופיע – נמשיך בלי זה");
            }

            waitUntilProductsReload();

            // נוסיף המתנה יזומה אחרי המיון
            waitAfterSorting(4);

            takeScreenshot("after_sort");

        } catch (Exception e) {
            System.out.println("❌ שגיאה במיון לפי מחיר יורד: " + e.getMessage());
        }
    }

    // 🕐 המתנה חכמה לטעינה של מוצרים לאחר מיון
    private void waitUntilProductsReload() {
        try {
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(allProducts));
            System.out.println("✅ המוצרים נטענו לאחר המיון");
        } catch (Exception e) {
            System.out.println("⚠️ לא זוהתה טעינה מחודשת של מוצרים");
        }
    }

    // 👗 פתיחת מוצר ראשון (כניסה ישירה כמו בגברים)
    public void openFirstProduct() {
        try {
            System.out.println("👗 נכנסנו לקטגוריית נשים");
            wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(productLinks, 3));

            List<WebElement> products = driver.findElements(productLinks);
            WebElement firstProduct = products.get(0);
            String productUrl = firstProduct.getAttribute("href");

            driver.navigate().to(productUrl);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("div.swatch-option.text")));
            System.out.println("💃 עמוד המוצר של נשים נטען בהצלחה!");
        } catch (Exception e) {
            System.out.println("❌ שגיאה בפתיחת מוצר בנשים: " + e.getMessage());
        }
    }

    // ⏳ המתנה יזומה לאחר מיון
    public void waitAfterSorting(int seconds) {
        try {
            System.out.println("⏳ ממתינים " + seconds + " שניות לאחר המיון...");
            Thread.sleep(seconds * 1000L);
            System.out.println("✅ ההמתנה הסתיימה, ממשיכים הלאה");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // 📸 צילום מסך (לפני / אחרי המיון)
    private void takeScreenshot(String fileName) {
        try {
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File dir = new File("screenshots");
            if (!dir.exists()) dir.mkdirs(); // ניצור את התיקייה אם לא קיימת
            File destination = new File(dir, fileName + ".png");
            FileUtils.copyFile(screenshot, destination);
            System.out.println("📸 נשמר צילום מסך: " + destination.getAbsolutePath());
        } catch (IOException e) {
            System.out.println("❌ שגיאה בשמירת צילום מסך: " + e.getMessage());
        }
    }
}
