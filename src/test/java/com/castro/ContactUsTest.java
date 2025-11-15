package com.castro;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;
import io.github.bonigarcia.wdm.WebDriverManager;

public class ContactUsTest {
    private WebDriver driver;
    private HomePage home;
    private ContactUsPage contact;

    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://www.castro.com/");
        home = new HomePage(driver);
        contact = new ContactUsPage(driver);
    }

    @Test(priority = 1)
    public void testContactFormFull() {
        home.closeCookiesIfExist();
        home.openCustomerService();
        home.openContactUs();


        contact.fillForm("אביטל", "עטיה", "avital@example.com", "0501234567", "בדיקה אוטומטית תקינה");
        contact.submitForm();

        // דוגמה: בדיקה שאין הודעת שגיאה על המסך
        boolean hasError = contact.isErrorVisible();
        Assert.assertFalse(hasError, "נמצאה הודעת שגיאה למרות מילוי תקין!");
        System.out.println("✅ בדיקה תקינה עברה בהצלחה");
    }

    @Test(priority = 2)
    public void testEmptyFields() {
        driver.navigate().to("https://www.castro.com/customer-care/contact-us");
        contact.fillForm("", "", "", "", "");
        contact.submitForm();

        boolean hasError = contact.isErrorVisible();
        Assert.assertTrue(hasError, "❌ נצפה שגיאה על שדות ריקים – אך לא הופיעה!");
        System.out.println("⚠️ בדיקת שדות ריקים עברה בהצלחה (נמצאה שגיאה)");
    }

    @Test(priority = 3)
    public void testInvalidEmail() {
        driver.navigate().to("https://www.castro.com/customer-care/contact-us");
        contact.fillForm("אביטל", "עטיה", "avital@", "0501234567", "אימייל לא תקין");
        contact.submitForm();

        boolean hasError = contact.isErrorVisible();
        Assert.assertTrue(hasError, "❌ נצפה הודעת שגיאה על אימייל לא תקין – אך לא הופיעה!");
        System.out.println("⚠️ בדיקת אימייל לא תקין עברה בהצלחה");
    }

    @Test(priority = 4)
    public void testInvalidPhone() {
        driver.navigate().to("https://www.castro.com/customer-care/contact-us");
        contact.fillForm("אביטל", "עטיה", "avital@example.com", "abcd", "טלפון לא תקין");
        contact.submitForm();

        boolean hasError = contact.isErrorVisible();
        Assert.assertTrue(hasError, "❌ נצפה הודעת שגיאה על טלפון לא תקין – אך לא הופיעה!");
        System.out.println("⚠️ בדיקת טלפון לא תקין עברה בהצלחה");
    }

    @AfterClass
    public void tearDown() {
        driver.quit();
        System.out.println("🧹 סגר דפדפן");
    }
}
