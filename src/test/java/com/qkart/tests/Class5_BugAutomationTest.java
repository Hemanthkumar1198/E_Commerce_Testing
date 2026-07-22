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

public class Class5_BugAutomationTest extends BaseTest {

    private WebDriverWait wait;

    @Test(description = "Full QKart purchase journey incl. duplicate-item bug scenario")
    public void endToEndPurchaseFlow() {

        wait = new WebDriverWait(getDriver(), Duration.ofSeconds(25));

        String username = ConfigReader.get("register.username") + System.currentTimeMillis();
        String password = ConfigReader.get("register.password");

        registerUser(username, password);

        loginUser(username, password);

        addProductToCart("Yonex");
        String firstMessage = getToastMessage();
        System.out.println("First add-to-cart message: " + firstMessage);
        Assert.assertTrue(
                firstMessage.toLowerCase().contains("added to cart"),
                "Expected a success message when adding the item. Actual: " + firstMessage);

        addProductToCart("Yonex");
        String duplicateMessage = getToastMessage();
        System.out.println("Duplicate add-to-cart message: " + duplicateMessage);
        Assert.assertTrue(
                duplicateMessage.toLowerCase().contains("already")
                        && duplicateMessage.toLowerCase().contains("cart"),
                "Expected the 'Item already in cart' message. Actual: " + duplicateMessage);

        addRoadsterWithSize("8");
        String shoesMessage = getToastMessage();
        System.out.println("Roadster add-to-cart message: " + shoesMessage);
        Assert.assertTrue(shoesMessage.toLowerCase().contains("added to cart"),
                "Expected success message when adding Roadster shoes. Actual: " + shoesMessage);

        List<WebElement> cartItems = getDriver().findElements(
                By.cssSelector("div[class*='cart'] div[class*='ItemBox'], .cart-item"));
        System.out.println("Cart item elements found: " + cartItems.size());
        Assert.assertTrue(
                !getDriver().findElements(By.xpath("//*[contains(text(),'Order total')]")).isEmpty()
                        || !cartItems.isEmpty(),
                "Cart should contain at least one item");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(normalize-space(),'Checkout')]"))).click();

        wait.until(ExpectedConditions.urlContains("checkout"));
        System.out.println("Checkout page title: " + getDriver().getTitle());
        System.out.println("Checkout page URL  : " + getDriver().getCurrentUrl());
        Assert.assertTrue(getDriver().getCurrentUrl().contains("checkout"),
                "Should have navigated to the checkout page");

        String address = "12/A, MG Road, Bengaluru, Karnataka 560001";
        addNewAddress(address);

        WebElement addressText = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'MG Road')]")));
        Assert.assertTrue(addressText.isDisplayed(),
                "The entered address should be displayed after clicking ADD");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Delete']"))).click();

        boolean addressRemoved = wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//*[contains(text(),'MG Road')]")));
        Assert.assertTrue(addressRemoved, "Address should be removed after clicking Delete");
    }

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

        wait.until(ExpectedConditions.urlContains("login"));
    }

    private void loginUser(String username, String password) {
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

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[normalize-space()='Logout']")));
    }

    private void addProductToCart(String keyword) {
        WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='Search for items/categories']")));
        search.clear();
        search.sendKeys(keyword);
        search.sendKeys(Keys.ENTER);

        WebElement addToCart = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("(//button[contains(translate(normalize-space(),"
                        + "'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),"
                        + "'ADD TO CART')])[1]")));
        addToCart.click();
    }

    private String getToastMessage() {
        WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#notistack-snackbar, [role='alert']")));
        return toast.getText();
    }

    private void addRoadsterWithSize(String size) {
        WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='Search for items/categories']")));
        search.clear();
        search.sendKeys("Roadster");
        search.sendKeys(Keys.ENTER);

        WebElement sizeSelect = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("select")));
        new Select(sizeSelect).selectByVisibleText(size);

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("(//button[contains(translate(normalize-space(),"
                        + "'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),"
                        + "'ADD TO CART')])[1]"))).click();
    }

    private void addNewAddress(String address) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[contains(normalize-space(),'Add new address')]"))).click();

        WebElement addressField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("textarea, input[placeholder*='address' i]")));
        addressField.sendKeys(address);

        getDriver().findElement(
                By.xpath("//button[normalize-space()='Add']")).click();
    }
}
