package com.castro;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import io.github.bonigarcia.wdm.WebDriverManager;

public class CartTest {
    public static void main(String[] args) {
        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();

        try {
            driver.manage().window().maximize();
            driver.get("https://www.castro.com/");
            System.out.println("🌍 האתר נפתח בהצלחה!");

            HomePage home = new HomePage(driver);
            ProductPage product = new ProductPage(driver);
            WomenPage women = new WomenPage(driver);
            MenPage men = new MenPage(driver);
            KidsPage kids = new KidsPage(driver);

            // קטגוריית נשים
            home.closeCookiesIfExist();
            home.openWomenCategory();
            women.sortByPriceDescending();
            women.openFirstProduct();
            product.selectSizeAndAddToCart();

            // קטגוריית גברים
            driver.navigate().to("https://www.castro.com/");
            System.out.println("🏠 חזרה לעמוד הבית");
            home.openMenCategory();
            men.openFirstProduct();
            product.selectSizeAndAddToCartTwice();

            // קטגוריית ילדים
            driver.navigate().to("https://www.castro.com/");
            System.out.println("🏠 חזרה לעמוד הבית");
            home.openKidsCategory();
            kids.openFirstProduct();
            product.selectSizeAndAddToCart();

            System.out.println("✅ כל המוצרים נוספו בהצלחה לעגלה!");
        } catch (Exception e) {
            System.out.println("❌ שגיאה בתסריט הראשי: " + e.getMessage());
        } finally {
            driver.quit();
            System.out.println("🧹 הדפדפן נסגר.");
        }
    }
}
