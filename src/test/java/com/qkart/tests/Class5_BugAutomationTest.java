package com.qkart.tests;

import com.qkart.base.BaseTest;
import com.qkart.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

/**
 * Class 5 - End-to-end flow that automates a detected bug
 * ("Item already added" duplicate message) plus the full purchase journey:
 *
 *  1.  Open the application.
 *  2.  Register a new user.
 *  3.  Login with that user.
 *  4.  Search + Add "Yonex" racquet to the cart via "ADD TO CART".
 *  5.  Validate "Product added to cart" toast.
 *  6.  Click "ADD TO CART" again -> validate the duplicate-item message.
 *  7.  Add "Roadster" Men's Running Shoes and pick a size.
 *  8.  Validate the cart items.
 *  9.  Click Checkout.
 *  10. Verify the checkout page.
 *  11. Add a new address, ADD it, and verify it is displayed.
 *  12. Delete the address to remove it.
 */
public class Class5_BugAutomationTest extends BaseTest {

    private WebDriverWait wait;

    @Test(description = "Full QKart purchase journey incl. duplicate-item bug scenario")
    public void endToEndPurchaseFlow() {

        wait = new WebDriverWait(getDriver(), Duration.ofSeconds(25));

        // Unique username so the test can be re-run without collisions.
        String username = ConfigReader.get("register.username") + System.currentTimeMillis();
        String password = ConfigReader.get("register.password");

        // ---- Step 2 : Register --------------------------------------------
        registerUser(username, password);

        // ---- Step 3 : Login -----------------------------------------------
        loginUser(username, password);

        // ---- Step 4 & 5 : Add Yonex racquet, validate success message -----
        addProductToCart("Yonex");
        String firstMessage = getToastMessage();
        System.out.println("First add-to-cart message: " + firstMessage);
        Assert.assertTrue(
                firstMessage.toLowerCase().contains("added to cart"),
                "Expected a success message when adding the item. Actual: " + firstMessage);

        // ---- Step 6 : Add the same item again, validate duplicate message --
        addProductToCart("Yonex");
        String duplicateMessage = getToastMessage();
        System.out.println("Duplicate add-to-cart message: " + duplicateMessage);
        Assert.assertTrue(
                duplicateMessage.toLowerCase().contains("already")
                        && duplicateMessage.toLowerCase().contains("cart"),
                "Expected the 'Item already in cart' message. Actual: " + duplicateMessage);

        // ---- Step 7 : Add Roadster shoes and pick a size from the dropdown -
        addRoadsterWithSize("8");
        String shoesMessage = getToastMessage();
        System.out.println("Roadster add-to-cart message: " + shoesMessage);
        Assert.assertTrue(shoesMessage.toLowerCase().contains("added to cart"),
                "Expected success message when adding Roadster shoes. Actual: " + shoesMessage);

        // ---- Step 8 : Validate the cart is not empty ----------------------
        List<WebElement> cartItems = getDriver().findElements(
                By.cssSelector("div[class*='cart'] div[class*='ItemBox'], .cart-item"));
        System.out.println("Cart item elements found: " + cartItems.size());
        // Fall back to checking that the cart total is visible.
        Assert.assertTrue(
                !getDriver().findElements(By.xpath("//*[contains(text(),'Order total')]")).isEmpty()
                        || !cartItems.isEmpty(),
                "Cart should contain at least one item");

        // ---- Step 9 : Checkout --------------------------------------------
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(normalize-space(),'Checkout')]"))).click();

        // ---- Step 10 : Verify the checkout page ---------------------------
        wait.until(ExpectedConditions.urlContains("checkout"));
        System.out.println("Checkout page title: " + getDriver().getTitle());
        System.out.println("Checkout page URL  : " + getDriver().getCurrentUrl());
        Assert.assertTrue(getDriver().getCurrentUrl().contains("checkout"),
                "Should have navigated to the checkout page");

        // ---- Step 11 : Add a new address and verify it is displayed -------
        String address = "12/A, MG Road, Bengaluru, Karnataka 560001";
        addNewAddress(address);

        WebElement addressText = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'MG Road')]")));
        Assert.assertTrue(addressText.isDisplayed(),
                "The entered address should be displayed after clicking ADD");

        // ---- Step 12 : Delete the address ---------------------------------
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Delete']"))).click();

        boolean addressRemoved = wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//*[contains(text(),'MG Road')]")));
        Assert.assertTrue(addressRemoved, "Address should be removed after clicking Delete");
    }

    // ==================================================================
    //  Helper methods
    // ==================================================================

    private void registerUser(String username, String password) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Register']"))).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")))
                .sendKeys(username);
        getDriver().findElement(By.id("password")).sendKeys(password);
        getDriver().findElement(By.id("confirmPassword")).sendKeys(password);

        getDriver().findElement(
                By.xpath("//button[contains(normalize-space(),'Register Now') "
                        + "or contains(normalize-space(),'REGISTER')]")).click();

        // After a successful registration QKart redirects to the login page.
        wait.until(ExpectedConditions.urlContains("login"));
    }

    private void loginUser(String username, String password) {
        // If not already on the login page, click LOGIN.
        if (!getDriver().getCurrentUrl().contains("login")) {
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[normalize-space()='Login']"))).click();
        }

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")))
                .sendKeys(username);
        getDriver().findElement(By.id("password")).sendKeys(password);

        getDriver().findElement(
                By.xpath("//button[contains(normalize-space(),'LOGIN TO QKART') "
                        + "or normalize-space()='Login']")).click();

        // Wait until we are back on the products page (Logout visible).
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[normalize-space()='Logout']")));
    }

    /** Search for a product by keyword and click its "ADD TO CART" button. */
    private void addProductToCart(String keyword) {
        WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='Search for items/categories']")));
        search.clear();
        search.sendKeys(keyword);
        search.sendKeys(Keys.ENTER);

        // Click the first matching product's ADD TO CART button.
        WebElement addToCart = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("(//button[contains(translate(normalize-space(),"
                        + "'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),"
                        + "'ADD TO CART')])[1]")));
        addToCart.click();
    }

    /** Read the text of the notistack toast/snackbar message. */
    private String getToastMessage() {
        WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#notistack-snackbar, [role='alert']")));
        return toast.getText();
    }

    /**
     * Search "Roadster", pick a size from the native &lt;select&gt; dropdown that
     * sits on the product card, then click that card's "Add to cart" button.
     */
    private void addRoadsterWithSize(String size) {
        WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='Search for items/categories']")));
        search.clear();
        search.sendKeys("Roadster");
        search.sendKeys(Keys.ENTER);

        // The size dropdown is a native <select> (MuiNativeSelect) with options 6-10.
        WebElement sizeSelect = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("select")));
        new Select(sizeSelect).selectByVisibleText(size);

        // Click the (now filtered) Roadster card's Add to cart button.
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("(//button[contains(translate(normalize-space(),"
                        + "'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),"
                        + "'ADD TO CART')])[1]"))).click();
    }

    /** Fill in and save a new delivery address on the checkout page. */
    private void addNewAddress(String address) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[contains(normalize-space(),'Add new address')]"))).click();

        WebElement addressField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("textarea, input[placeholder*='address' i]")));
        addressField.sendKeys(address);

        // Click the ADD button that saves the address.
        getDriver().findElement(
                By.xpath("//button[normalize-space()='Add']")).click();
    }
}
