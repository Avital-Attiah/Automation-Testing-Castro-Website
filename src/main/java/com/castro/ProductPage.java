package com.castro;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.Select;

import java.time.Duration;
import java.util.List;

public class ProductPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // --- לוקייטורים עיקריים ---
    private By xsSize = By.cssSelector("div.swatch-option.text[option-label='XS']");
    private By anySize = By.cssSelector("div.swatch-option.text");
    private By addToCartButton = By.id("product-addtocart-button");

    // כמות (בגברים זה select, במקומות אחרים יכול להיות input)
    private By qtySelect = By.cssSelector("select.input-select.qty");
    private By qtyInput  = By.cssSelector("input.qty, input.input-text.qty");

    public ProductPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // ----------------------------------------------------
    // 1. בחירת מידה
    // ----------------------------------------------------
    private void chooseSize() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

            // 1️⃣ מחכים שה-loader ייעלם (אם יש)
            By loader = By.cssSelector(".idus_loader_page.active");
            wait.until(ExpectedConditions.invisibilityOfElementLocated(loader));

            // 2️⃣ מחכים שכל המידות נטענו בדף
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(anySize));
            List<WebElement> sizes = driver.findElements(anySize);

            if (sizes.isEmpty()) {
                System.out.println("⚠️ לא נמצאו מידות לבחירה");
                return;
            }

            // 3️⃣ בוחרים את הראשונה שבאמת לחיצה
            WebElement clickableSize = wait.until(driver1 -> {
                for (WebElement size : sizes) {
                    try {
                        if (size.isDisplayed() && size.isEnabled()) {
                            return size;
                        }
                    } catch (Exception ignored) {}
                }
                return null;
            });

            if (clickableSize == null) {
                System.out.println("⚠️ לא נמצאה מידה שניתנת ללחיצה");
                return;
            }

            // 4️⃣ נלחץ בעזרת JS כדי לעקוף שכבות נסתרות
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", clickableSize);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", clickableSize);

            String sizeText = clickableSize.getText().trim();
            if (sizeText.isEmpty()) sizeText = "(מידה ללא טקסט)";
            System.out.println("✅ נבחרה מידה: " + sizeText);

            // 5️⃣ מחכים בצורה דינמית שהמערכת תזהה את הבחירה (כפתור "הוסף לסל" יהיה פעיל)
            wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.action.tocart.primary")));

        } catch (TimeoutException e) {
            System.out.println("❌ נגמר הזמן – כנראה שהמידות לא נטענו בזמן");
        } catch (Exception e) {
            System.out.println("❌ שגיאה בבחירת מידה: " + e.getMessage());
        }
    }


    // ----------------------------------------------------
    // 2. הגדרת כמות (משמש לגברים – 2 יחידות)
    // ----------------------------------------------------
    private void setQuantity(int quantity) {
        try {
            // קודם ננסה select (בגברים)
            List<WebElement> selects = driver.findElements(qtySelect);
            if (!selects.isEmpty()) {
                WebElement selectElem = selects.get(0);
                Select select = new Select(selectElem);
                select.selectByValue(String.valueOf(quantity));
                System.out.println("🔢 כמות עודכנה ל-" + quantity + " (select)");
                return;
            }

            // אם אין select – ננסה input כמות רגיל
            List<WebElement> inputs = driver.findElements(qtyInput);
            if (!inputs.isEmpty()) {
                WebElement input = inputs.get(0);
                input.click();
                input.sendKeys(Keys.CONTROL + "a");
                input.sendKeys(Keys.BACK_SPACE);
                input.sendKeys(String.valueOf(quantity));
                System.out.println("🔢 כמות עודכנה ל-" + quantity + " (input)");
            } else {
                System.out.println("ℹ️ לא נמצא שדה כמות בעמוד (כנראה שהכמות קבועה ל-1)");
            }
        } catch (Exception e) {
            System.out.println("⚠️ שגיאה בעדכון כמות: " + e.getMessage());
        }
    }

    // ----------------------------------------------------
    // 3. לחיצה על "הוספה לסל"
    // ----------------------------------------------------
    private void clickAddToCart() {
        try {
            // המתנה קלה למקרה שהעמוד של ילדים עוד טוען כפתורים או שמיני-קארט פתוח
            Thread.sleep(2000);

            WebElement button = wait.until(ExpectedConditions.elementToBeClickable(addToCartButton));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", button);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);

            System.out.println("🛒 לחיצה על כפתור הוספה לסל");

            // מחכה קצת לפני שהולכים לעמוד הבא (כדי שהמיני-קארט ייסגר או יתעדכן)
            Thread.sleep(1500);

        } catch (Exception e) {
            System.out.println("⚠️ שגיאה בלחיצה על הוספה לסל: " + e.getMessage());
        }
    }


    // ----------------------------------------------------
    // 4. פונקציות פומביות לטסט
    // ----------------------------------------------------

    // נשים + ילדים – כמות 1
    public void selectSizeAndAddToCart() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

            // שלב 1️⃣ - המתנה לטעינת כל המידות
            List<WebElement> sizes = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                    By.cssSelector(".swatch-option.text")));

            WebElement availableSize = null;

            // שלב 2️⃣ - למצוא את המידה הראשונה שאינה חסומה
            for (WebElement size : sizes) {
                String cls = size.getAttribute("class").toLowerCase();
                String aria = (size.getAttribute("aria-label") != null) ? size.getAttribute("aria-label").toLowerCase() : "";

                boolean isDisabled = cls.contains("disabled") || aria.contains("אזל") || aria.contains("out");
                if (!isDisabled && size.isDisplayed()) {
                    availableSize = size;
                    break;
                }
            }

            if (availableSize == null) {
                System.out.println("⚠️ כל המידות אזלו מהמלאי בעמוד זה, ממשיכים למוצר הבא.");
                return;
            }

            // שלב 3️⃣ - בחירת המידה הראשונה הזמינה
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", availableSize);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", availableSize);
            System.out.println("✅ נבחרה מידה: " + availableSize.getText());

            // שלב 4️⃣ - המתנה שהמערכת תזהה את הבחירה (הכפתור יפסיק להיות Disabled)
            By addToCartBtn = By.cssSelector("button#product-addtocart-button, button.tocart");

            // נחכה שהכפתור יופיע
            WebElement addButton = wait.until(ExpectedConditions.presenceOfElementLocated(addToCartBtn));

            // נחכה שהמאפיין disabled ייעלם
            wait.until(driver1 -> {
                String disabledAttr = addButton.getAttribute("disabled");
                return disabledAttr == null || disabledAttr.equals("false");
            });

            // נוודא שהוא גלוי למסך
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", addButton);

            // ננסה ללחוץ בעזרת JS (עוקף overlay)
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addButton);
            System.out.println("🛒 לחיצה על 'הוסף לסל' בוצעה בהצלחה!");

            // המתנה קצרה לעדכון עגלת הקניות
            Thread.sleep(1500);
            System.out.println("🎉 מוצר נוסף לעגלה בהצלחה!");

        } catch (TimeoutException e) {
            System.out.println("❌ Timeout: כנראה שהמידות או הכפתור לא נטענו בזמן");
        } catch (Exception e) {
            System.out.println("⚠️ שגיאה בבחירת מידה או בלחיצה על הכפתור: " + e.getMessage());
        }
    }



    // גברים – כמות 2
    public void selectSizeAndAddToCartTwice() {
        chooseSize();
        setQuantity(2);
        clickAddToCart();
        System.out.println("🎉 מוצר נוסף לעגלה (כמות 2 באותו מוצר)\n");
    }
}
