package com.castro;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.util.List;

public class KidsPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // סלקטור מדויק למוצרים בעמוד הילדים
    private By productLinks = By.cssSelector("a.product_quickview.product-quickview-trigger");

    public KidsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    // פתיחת המוצר הראשון
    public void openFirstProduct() {
        try {
            System.out.println("🔄 ממתינים להופעת מוצרים בקטגוריית ילדים...");
            wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(productLinks, 0));

            List<WebElement> products = driver.findElements(productLinks);
            WebElement firstProduct = products.get(0);

            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", firstProduct);
            Thread.sleep(500); // זמן טעינה קטן
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", firstProduct);

            System.out.println("👶 נכנסנו למוצר הראשון בקטגוריית ילדים");
        } catch (Exception e) {
            System.out.println("❌ שגיאה בפתיחת מוצר ילדים: " + e.getMessage());
        }
    }
}
