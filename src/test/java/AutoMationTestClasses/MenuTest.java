package AutoMationTestClasses;

import Classes.InventoryPage;
import Classes.LoginPage;
import Classes.WaitUtils;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import static AutoMationTestClasses.executeStep.globalFailed;
import static AutoMationTestClasses.executeStep.globalPassed;

public class MenuTest extends BaseTest {

    public void executeStep(String account, String stepName, Runnable stepLogic) {
        try {
            stepLogic.run();
            System.out.println("✅ [" + account + "] Step Passed: " + stepName);
            globalPassed.add("[" + account + "] " + stepName);
        } catch (Throwable e) {
            System.out.println("❌ [" + account + "] Step Failed: " + stepName + " | Reason: " + e.getMessage());
            globalFailed.add("[" + account + "] " + stepName + " (" + e.getMessage() + ")");
        }
    }
    @Test(dataProvider = "accounts", dataProviderClass = TestData.class)
    public void filterTest(String username, String password) {

        LoginPage loginPage = new LoginPage(driver);
        InventoryPage inventoryPage = new InventoryPage(driver);

        System.out.println("\n========================================================");
        System.out.println("Executing Filter Tests for Account: " + username);
        System.out.println("========================================================");

        executeStep(username, "1. Login", () -> {
            loginPage.login(username, password);
            Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"), "Login failed");
        });

        executeStep(username, "3. About", () -> {

            inventoryPage.openMenu();

            inventoryPage.clickAbout();

            WaitUtils.waitForUrlContains(driver, "saucelabs.com", 10);

            Assert.assertTrue(driver.getCurrentUrl().contains("saucelabs.com"), "About link failed");

            driver.navigate().back();
            WaitUtils.waitForUrlContains(driver, "inventory.html", 10);});


        executeStep(username, "2. All Items", () -> {
            WaitUtils.waitForElementClickable(driver, By.className("inventory_item_name"), 10).click();
            Assert.assertTrue(WaitUtils.waitForUrlContains(driver, "inventory-item.html", 10),
                    "Failed to navigate to item page");
            inventoryPage.openMenu();
            inventoryPage.clickAllItems();
            Assert.assertTrue(WaitUtils.waitForUrlContains(driver, "inventory.html", 10),
                    "All Items link failed");});



        executeStep(username, "4. Reset App State", () -> {
            inventoryPage.addBackpackToCart();
            Assert.assertEquals(inventoryPage.getCartBadgeText(), "1", "Add to cart failed");
            inventoryPage.refreshPage();
            inventoryPage.openMenu();
            inventoryPage.clickReset();

            Assert.assertTrue(inventoryPage.isCartEmpty(),"Reset App State failed");});


        executeStep(username, "5. Logout", () -> {
            inventoryPage.refreshPage();
            inventoryPage.openMenu();
            inventoryPage.clickLogout();
            Assert.assertTrue(loginPage.isLoginButtonVisible(), "Logout failed");
        });
    }

    @AfterClass
    public void printFinalSummary() {
        System.out.println("\n========================================================");
        System.out.println("FINAL TEST SUMMARY FOR ALL ACCOUNTS");
        System.out.println("========================================================");
        System.out.println("Total Passed Steps: " + globalPassed.size());
        for (String p : globalPassed) {
            System.out.println("  ✅ " + p);
        }
        System.out.println("\nTotal Failed Steps: " + globalFailed.size());
        for (String f : globalFailed) {
            System.out.println("  ❌ " + f);
        }
        System.out.println("========================================================\n");
    }
}