package com.castro;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.util.List;

public class MenPage {
    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;

    private By productLinks = By.cssSelector("a.product_quickview.product-quickview-trigger");

    public MenPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(40));
        this.js = (JavascriptExecutor) driver;
    }

    public void openFirstProduct() {
        try {
            System.out.println("🧥 נכנסנו לקטגוריית גברים");
            wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(productLinks, 3));

            List<WebElement> products = driver.findElements(productLinks);
            WebElement firstProduct = products.get(0);
            String productUrl = firstProduct.getAttribute("href");

            driver.navigate().to(productUrl);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("div.swatch-option.text")));
            System.out.println("👔 עמוד המוצר של גברים נטען בהצלחה!");
        } catch (Exception e) {
            System.out.println("❌ שגיאה בפתיחת מוצר בגברים: " + e.getMessage());
        }
    }
}
