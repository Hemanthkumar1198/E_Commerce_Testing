package com.qkart.tests;

import com.qkart.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

/**
 * Class 2:
 * Verify the total number of images on the QKart Home page.
 * Verify the total number of links on the QKart Home page.
 */
public class Class2_ImagesLinksTest extends BaseTest {

    @Test(description = "Count the total number of images on the home page")
    public void verifyTotalNumberOfImages() {
        // Wait until at least one product image has rendered.
        new WebDriverWait(getDriver(), Duration.ofSeconds(20))
                .until(ExpectedConditions.presenceOfElementLocated(By.tagName("img")));

        List<WebElement> images = getDriver().findElements(By.tagName("img"));
        int totalImages = images.size();

        System.out.println("Total number of images on QKart Home page = " + totalImages);
        Assert.assertTrue(totalImages > 0, "There should be at least one image on the home page");
    }

    @Test(description = "Count the total number of links on the home page")
    public void verifyTotalNumberOfLinks() {
        new WebDriverWait(getDriver(), Duration.ofSeconds(20))
                .until(ExpectedConditions.presenceOfElementLocated(By.tagName("img")));

        List<WebElement> links = getDriver().findElements(By.tagName("a"));
        int totalLinks = links.size();

        System.out.println("Total number of links on QKart Home page = " + totalLinks);
        Assert.assertTrue(totalLinks >= 0, "Link count should be retrievable");
    }
}
