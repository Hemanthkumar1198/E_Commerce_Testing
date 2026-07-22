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

public class Class4_LoginTest extends BaseTest {

    @Test(description = "Login with admin123/admin123 and verify Logout link appears")
    public void loginFunctionality() {

        WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(20));

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Login']"))).click();

        WebElement username = getDriver().findElement(By.id("username"));
        WebElement password = getDriver().findElement(By.id("password"));

        username.sendKeys(ConfigReader.get("login.username"));
        password.sendKeys(ConfigReader.get("login.password"));

        getDriver().findElement(
                By.xpath("//button[contains(normalize-space(),'LOGIN TO QKART') "
                        + "or normalize-space()='Login']")).click();

        WebElement logout = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[normalize-space()='Logout']")));

        Assert.assertTrue(logout.isDisplayed(),
                "Logout link should be displayed after a successful login");
    }
}
