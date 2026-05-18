package AutoMationTestClasses;


import Classes.InventoryPage;
import Classes.LoginPage;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static AutoMationTestClasses.executeStep.globalFailed;
import static AutoMationTestClasses.executeStep.globalPassed;

public class FilterTest extends BaseTest {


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
            inventoryPage.waitForInventoryPageToLoad();
        });
        executeStep(username, "2. Filter A to Z", () -> {
            inventoryPage.selectFilter("az");
            List<String> actualNamesAz = inventoryPage.getItemNames();
            List<String> expectedNamesAz = new ArrayList<>(actualNamesAz);
            Collections.sort(expectedNamesAz);
            Assert.assertEquals(actualNamesAz, expectedNamesAz, "Filter Name (A to Z) failed");
        });

        executeStep(username, "3. Filter Z to A", () -> {
            inventoryPage.selectFilter("za");
            List<String> actualNamesZa = inventoryPage.getItemNames();
            List<String> expectedNamesZa = new ArrayList<>(actualNamesZa);
            expectedNamesZa.sort(Collections.reverseOrder());
            Assert.assertEquals(actualNamesZa, expectedNamesZa, "Filter Name (Z to A) failed");
        });

        executeStep(username, "4. Filter Low to High", () -> {
            inventoryPage.selectFilter("lohi");
            List<Double> actualPricesLoHi = inventoryPage.getItemPrices();
            List<Double> expectedPricesLoHi = new ArrayList<>(actualPricesLoHi);
            Collections.sort(expectedPricesLoHi);
            Assert.assertEquals(actualPricesLoHi, expectedPricesLoHi, "Filter Price (Low to High) failed");
        });

        executeStep(username, "5. Filter High to Low", () -> {
            inventoryPage.selectFilter("hilo");
            List<Double> actualPricesHiLo = inventoryPage.getItemPrices();
            List<Double> expectedPricesHiLo = new ArrayList<>(actualPricesHiLo);
            expectedPricesHiLo.sort(Collections.reverseOrder());
            Assert.assertEquals(actualPricesHiLo, expectedPricesHiLo, "Filter Price (High to Low) failed");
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