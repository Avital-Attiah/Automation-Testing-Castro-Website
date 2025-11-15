package com.castro;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class ContactUsPage {
    private WebDriver driver;
    private WebDriverWait wait;

    private By firstName = By.id("contact_us.firstname");
    private By lastName = By.id("contact_us.lastname");
    private By email = By.id("contact_us.email");
    private By phone = By.id("contact_us.phone");
    private By notes = By.id("contact_us.notes");
    private By submitBtn = By.cssSelector("button[type='submit']");

    public ContactUsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // מילוי כל שדות הטופס
    public void fillForm(String fName, String lName, String mail, String phoneNum, String msg) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstName)).clear();
        driver.findElement(firstName).sendKeys(fName);

        driver.findElement(lastName).clear();
        driver.findElement(lastName).sendKeys(lName);

        driver.findElement(email).clear();
        driver.findElement(email).sendKeys(mail);

        driver.findElement(phone).clear();
        driver.findElement(phone).sendKeys(phoneNum);

        driver.findElement(notes).clear();
        driver.findElement(notes).sendKeys(msg);

        System.out.println("📝 מילוי טופס יצירת הקשר הושלם");
    }

    // שליחת הטופס
    // שליחת הטופס
    public void submitForm() {
        try {
            By submitBtnLocator = By.cssSelector("button[name='send']");
            WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(submitBtnLocator));

            JavascriptExecutor js = (JavascriptExecutor) driver;

            // גלילה והשהייה קטנה לוודא שהכפתור גלוי באמת
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", submitBtn);
            Thread.sleep(800);

            // ניסיון ראשון: קליק רגיל
            try {
                submitBtn.click();
                System.out.println("📤 קליק רגיל על כפתור שלח");
            } catch (Exception e) {
                // אם לא מצליח — נשתמש ב־JavaScript
                js.executeScript("arguments[0].click();", submitBtn);
                System.out.println("📤 בוצע קליק ב-JavaScript על כפתור שלח");
            }

            Thread.sleep(1500); // המתנה קלה אחרי השליחה

        } catch (Exception e) {
            System.out.println("❌ שגיאה בלחיצה על כפתור שלח: " + e.getMessage());
        }
    }


    // בדיקה האם מופיעה הודעת שגיאה על המסך
    public boolean isErrorVisible() {
        try {
            // ניסיון למצוא הודעת שגיאה טיפוסית (כמו mage-error או validation-advice)
            WebElement error = driver.findElement(By.cssSelector(".mage-error, .validation-advice"));
            if (error.isDisplayed()) {
                System.out.println("🚨 נמצאה הודעת שגיאה: " + error.getText());
                return true;
            }
        } catch (NoSuchElementException e) {
            // אם לא נמצאה הודעת שגיאה גלויה
            try {
                // לבדוק אם יש שדות עם class="error"
                int errorInputs = driver.findElements(By.cssSelector("input.error, textarea.error")).size();
                if (errorInputs > 0) {
                    System.out.println("🚨 נמצאו שדות עם סימון שגיאה.");
                    return true;
                }
            } catch (Exception ignore) {}
            return false;
        }
        return false;
    }
}
