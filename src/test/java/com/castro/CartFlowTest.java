package com.castro;

import org.testng.Assert;
import org.testng.annotations.Test;

public class CartFlowTest extends BaseTest {

    @Test
    public void cartFlow_threeCategories_oneWithQuantityTwo() {
        HomePage home = new HomePage(driver);
        WomenPage women = new WomenPage(driver);
        MenPage men = new MenPage(driver);
        KidsPage kids = new KidsPage(driver);
        ProductPage product = new ProductPage(driver);
        CartPage cart = new CartPage(driver);

        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("🛍️ התחלת בדיקת זרימת קנייה מלאה");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");


        // 🔹 נשים
        System.out.println("\n👠 שלב 1: קטגוריית נשים");
        home.openWomenCategory();
        women.openFirstProduct();
        product.selectSizeAndAddToCart();

        // 🔹 מיון
        System.out.println("\n🧮 שלב 2: מיון קטגוריית נשים");
        home.openHomePage();
        home.openWomenCategory();
        women.sortByPriceDescending();
        women.waitAfterSorting(4);

        // 🔹 גברים
        System.out.println("\n👕 שלב 3: קטגוריית גברים");
        home.openHomePage();
        home.openMenCategory();
        men.openFirstProduct();
        product.selectSizeAndAddToCartTwice();

        // 🔹 ילדים
        System.out.println("\n👶 שלב 4: קטגוריית ילדים");
        home.openHomePage();
        home.openKidsCategory();
        kids.openFirstProduct();
        product.selectSizeAndAddToCart();

        // 🔹 בדיקת עגלה
        System.out.println("\n🧺 שלב 5: בדיקת עגלת הקניות");
        cart.openCartPage();

        int totalItems = cart.getTotalItemsQuantity();
        System.out.println("📦 סה\"כ כמות בעגלה: " + totalItems);

        // 📊 נייצא את הנתונים לאקסל
        cart.exportCartToExcel();

        // ✅ נוודא שהכמות תקינה
        Assert.assertTrue(totalItems >= 2, "❌ כמות הפריטים בעגלה לא נכונה!");

        System.out.println("\n✅ הבדיקה הושלמה בהצלחה!");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }
}
