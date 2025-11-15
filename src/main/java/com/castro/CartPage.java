package com.castro;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.FileOutputStream;
import java.time.Duration;
import java.util.List;

public class CartPage {
    private WebDriver driver;
    private WebDriverWait wait;

    private By cartButton = By.cssSelector("a.action.showcart");
    private By totalCounter = By.cssSelector("a.action.button.minicart-to-cart-button span.count");

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(40));
    }

    // פתיחת עגלת הקניות
    public void openCartPage() {
        try {
            WebElement cartIcon = wait.until(ExpectedConditions.elementToBeClickable(cartButton));
            cartIcon.click();
            System.out.println("🛒 נלחץ אייקון עגלת הקניות");

            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.minicart_content")),
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.minicart-wrapper")),
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector("ol.minicart-items"))
            ));
            System.out.println("✅ עגלת הקניות נפתחה בהצלחה!");
        } catch (Exception e) {
            System.out.println("❌ שגיאה בפתיחת עגלת הקניות: " + e.getMessage());
        }
    }

    // כמות מוצרים כוללת
    public int getTotalItemsQuantity() {
        try {
            // המתנה חכמה לשינוי הערך מ-0
            wait.until(driver -> {
                try {
                    WebElement counter = driver.findElement(totalCounter);
                    String text = counter.getText().trim();
                    return !text.isEmpty() && !text.equals("0");
                } catch (Exception e) {
                    return false;
                }
            });

            String countText = driver.findElement(totalCounter).getText().trim();
            int count = Integer.parseInt(countText);
            System.out.println("🧮 כמות כוללת לפי counter העליון: " + count);
            return count;
        } catch (Exception e) {
            System.out.println("⚠️ לא נמצאה כמות כוללת בעגלה");
            return 0;
        }
    }

    // ייצוא לאקסל
    public void exportCartToExcel() {
        try {
            // נוודא שעגלת הקניות פתוחה
            WebElement cartContainer = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("div.minicart_content")));

            // נגלול כדי לוודא שכל המוצרים נטענו
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollTop = arguments[0].scrollHeight", cartContainer);
            Thread.sleep(2000);

            // נאתר את רשימת כל המוצרים
            List<WebElement> items = driver.findElements(By.cssSelector("li.product-cart.castro_product_minicart"));
            System.out.println("🧾 נמצאו בעגלה " + items.size() + " מוצרים.");

            // אם לא נמצאו מוצרים - נצא
            if (items.isEmpty()) {
                System.out.println("⚠️ לא נמצאו מוצרים בעגלה.");
                return;
            }

            // יצירת קובץ אקסל חדש
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Cart Items");

            // כותרות
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Product Name");
            header.createCell(1).setCellValue("Price");
            header.createCell(2).setCellValue("Quantity");

            int rowNum = 1;
            for (WebElement item : items) {
                String name = "";
                String price = "";
                String qty = "1";

                try {
                    name = item.findElement(By.cssSelector(".product-item-name, .product-name, .product_title")).getText();
                } catch (Exception ignored) {}

                try {
                    price = item.findElement(By.cssSelector(".price, .cart-price, .product_price")).getText();
                } catch (Exception ignored) {}

                try {
                    WebElement qtyInput = item.findElement(By.cssSelector("input.qty"));
                    qty = qtyInput.getAttribute("value");
                    if (qty == null || qty.isEmpty()) qty = "1";
                } catch (Exception ignored) {}

                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(name);
                row.createCell(1).setCellValue(price);
                row.createCell(2).setCellValue(qty);
            }

            // התאמת רוחב טורים
            for (int i = 0; i < 3; i++) {
                sheet.autoSizeColumn(i);
            }

            // נתיב קובץ בפרויקט
            String filePath = System.getProperty("user.dir") + "\\CartItems.xlsx";
            FileOutputStream out = new FileOutputStream(filePath);
            workbook.write(out);
            out.close();
            workbook.close();

            System.out.println("✅ קובץ Excel נוצר בהצלחה: " + filePath);

        } catch (Exception e) {
            System.out.println("❌ שגיאה ביצוא לאקסל: " + e.getMessage());
        }
    }

}
