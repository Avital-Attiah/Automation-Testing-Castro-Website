package com.castro;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;

public class HomePage {
    private WebDriver driver;
    private WebDriverWait wait;

    // סלקטורים קיימים
    private By womenCategory = By.cssSelector("a[aria-label='נשים']");
    private By menCategory = By.cssSelector("a[aria-label='גברים']");
    private By kidsCategory = By.cssSelector("a[aria-label='ילדים']");
    private By cookiePopupCloseBtn = By.cssSelector("aside.modal-popup button.action-close");

    // סלקטורים חדשים לעמוד יצירת קשר
    private By customerServiceLink = By.cssSelector("span.dl_footer_customer_service");
    private By contactUsLink = By.cssSelector("a[href='/customer-care/contact-us']");

    // בנאי
    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // פתיחת עמוד הבית
    public void openHomePage() {
        try {
            driver.get("https://www.castro.com/");
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(20));
            System.out.println("🏠 עמוד הבית נטען בהצלחה");
            closeCookiesIfExist();
        } catch (Exception e) {
            System.out.println("❌ שגיאה בטעינת עמוד הבית: " + e.getMessage());
        }
    }

    // סגירת חלון עוגיות אם קיים
    public void closeCookiesIfExist() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(cookiePopupCloseBtn));
            WebElement closeBtn = driver.findElement(cookiePopupCloseBtn);
            closeBtn.click();
            System.out.println("🍪 חלון העוגיות נסגר בהצלחה");
        } catch (Exception e) {
            System.out.println("⚠️ לא הופיע חלון עוגיות לסגירה");
        }
    }

    // מעבר לקטגוריית נשים
    public void openWomenCategory() {
        clickCategory(womenCategory, "נשים");
    }

    // מעבר לקטגוריית גברים
    public void openMenCategory() {
        clickCategory(menCategory, "גברים");
    }

    // מעבר לקטגוריית ילדים
    public void openKidsCategory() {
        clickCategory(kidsCategory, "ילדים");
    }

    // פונקציה משותפת לכל קטגוריה
    private void clickCategory(By categoryLocator, String categoryName) {
        try {
            WebElement category = wait.until(ExpectedConditions.elementToBeClickable(categoryLocator));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", category);
            System.out.println("🛍️ נכנסנו לקטגוריית " + categoryName);
        } catch (Exception e) {
            System.out.println("❌ שגיאה בכניסה לקטגוריית " + categoryName + ": " + e.getMessage());
        }
    }

    // 📩 גלילה ולחיצה על "שירות לקוחות"
    public void openCustomerService() {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;

            // גלילה הדרגתית למטה כדי לוודא שה-footer נטען
            for (int i = 0; i < 5; i++) {
                js.executeScript("window.scrollBy(0, document.body.scrollHeight/5);");
                Thread.sleep(500);
            }

            WebElement footerLink = wait.until(ExpectedConditions.visibilityOfElementLocated(customerServiceLink));
            js.executeScript("arguments[0].scrollIntoView(true);", footerLink);
            js.executeScript("arguments[0].click();", footerLink);

            System.out.println("📞 נלחץ על 'שירות לקוחות'");
        } catch (Exception e) {
            System.out.println("❌ שגיאה בלחיצה על 'שירות לקוחות': " + e.getMessage());
        }
    }

    // ✉️ כניסה לעמוד יצירת קשר
    public void openContactUs() {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            WebElement contactLink = wait.until(ExpectedConditions.presenceOfElementLocated(contactUsLink));

            js.executeScript("arguments[0].scrollIntoView(true);", contactLink);
            js.executeScript("arguments[0].click();", contactLink);

            System.out.println("📨 נכנס לעמוד יצירת קשר");
        } catch (Exception e) {
            System.out.println("❌ שגיאה בכניסה לעמוד יצירת קשר: " + e.getMessage());
        }
    }

}
