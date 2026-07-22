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
 * Class 3:
 * Verify the placeholder in the Search textbox = 'Search for items/categories'
 * Verify the Title of the page = 'QKart'
 * Verify the URL contains 'https'
 */
public class Class3_PageValidationTest extends BaseTest {

    @Test(description = "Search textbox placeholder is correct")
    public void verifySearchPlaceholder() {
        WebElement search = new WebDriverWait(getDriver(), Duration.ofSeconds(20))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[placeholder='Search for items/categories']")));

        String placeholder = search.getAttribute("placeholder");
        Assert.assertEquals(placeholder, "Search for items/categories",
                "Search placeholder text mismatch");
    }

    @Test(description = "Page title is QKart")
    public void verifyPageTitle() {
        String title = getDriver().getTitle();
        System.out.println("Page title = " + title);
        Assert.assertEquals(title, "QKart", "Page title should be 'QKart'");
    }

    @Test(description = "URL uses https")
    public void verifyUrlContainsHttps() {
        String currentUrl = getDriver().getCurrentUrl();
        System.out.println("Current URL = " + currentUrl);
        Assert.assertTrue(currentUrl.contains("https"),
                "URL should contain 'https' but was: " + currentUrl);
    }
}
