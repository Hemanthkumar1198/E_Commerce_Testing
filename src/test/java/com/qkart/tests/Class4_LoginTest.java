package com.qkart.tests;

import com.qkart.base.BaseTest;
import com.qkart.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * Class 4 - Login Functionality:
 *  1. Click on the "LOGIN" button.
 *  2. Enter username  = admin123
 *  3. Enter password  = admin123
 *  4. Click the "Login" (Login to QKart) button.
 *  5. Use implicit wait (configured in BaseTest).
 *  6. Verify the Logout link is displaying.
 */
public class Class4_LoginTest extends BaseTest {

    @Test(description = "Login with admin123/admin123 and verify Logout link appears")
    public void loginFunctionality() {

        WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(20));

        // 1. Click on the header LOGIN button.
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Login']"))).click();

        // 2 & 3. Enter credentials (implicit wait handles the element lookup).
        WebElement username = getDriver().findElement(By.id("username"));
        WebElement password = getDriver().findElement(By.id("password"));

        username.sendKeys(ConfigReader.get("login.username"));   // admin123
        password.sendKeys(ConfigReader.get("login.password"));   // admin123

        // 4. Click the "Login to QKart" button on the login form.
        getDriver().findElement(
                By.xpath("//button[contains(normalize-space(),'LOGIN TO QKART') "
                        + "or normalize-space()='Login']")).click();

        // 6. Verify the Logout link/button is displayed after a successful login.
        WebElement logout = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[normalize-space()='Logout']")));

        Assert.assertTrue(logout.isDisplayed(),
                "Logout link should be displayed after a successful login");
    }
}
