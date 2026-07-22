package com.qkart.tests;

import com.qkart.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * Class 1:
 * Validate that all the necessary UI elements are present and clickable
 * (Login button, Register button, Search text box).
 */
public class Class1_UIElementsTest extends BaseTest {

    @Test(description = "Login button is present and clickable")
    public void loginButtonIsPresentAndClickable() {
        WebElement login = new WebDriverWait(getDriver(), Duration.ofSeconds(20))
                .until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[normalize-space()='Login']")));

        Assert.assertTrue(login.isDisplayed(), "Login button should be displayed");
        Assert.assertTrue(login.isEnabled(), "Login button should be clickable/enabled");
    }

    @Test(description = "Register button is present and clickable")
    public void registerButtonIsPresentAndClickable() {
        WebElement register = new WebDriverWait(getDriver(), Duration.ofSeconds(20))
                .until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[normalize-space()='Register']")));

        Assert.assertTrue(register.isDisplayed(), "Register button should be displayed");
        Assert.assertTrue(register.isEnabled(), "Register button should be clickable/enabled");
    }

    @Test(description = "Search text box is present and enabled")
    public void searchTextBoxIsPresentAndClickable() {
        WebElement search = new WebDriverWait(getDriver(), Duration.ofSeconds(20))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[placeholder='Search for items/categories']")));

        Assert.assertTrue(search.isDisplayed(), "Search box should be displayed");
        Assert.assertTrue(search.isEnabled(), "Search box should be enabled/clickable");

        // Prove it is interactable.
        search.click();
        search.sendKeys("shoes");
        Assert.assertEquals(search.getAttribute("value"), "shoes",
                "Search box should accept typed text");
    }
}
