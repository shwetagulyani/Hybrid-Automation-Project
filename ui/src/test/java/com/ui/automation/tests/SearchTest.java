package com.ui.automation.tests;

import com.ui.automation.base.BaseTest;
import com.ui.automation.pages.SearchPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class SearchTest extends BaseTest {

    private SearchPage searchPage;

    @BeforeMethod
    public void initPage() {
        searchPage = new SearchPage(driver);
    }

    @Test
    public void testDefaultFilterIsNameAToZ() {
        Assert.assertEquals(searchPage.getSelectedFilter(), "Name (A to Z)",
                "Default filter mismatch, actual: " + searchPage.getSelectedFilter());
    }

    @Test
    public void testFilterByNameZToA() {
        searchPage.selectFilterByVisibleText("Name (Z to A)");
        Assert.assertEquals(searchPage.getSelectedFilter(), "Name (Z to A)",
                "Filter not applied, actual: " + searchPage.getSelectedFilter());
    }

    @Test
    public void testFilterByPriceLowToHigh() {
        searchPage.selectFilterByValue("lohi");
        Assert.assertEquals(searchPage.getSelectedFilter(), "Price (low to high)",
                "Filter not applied, actual: " + searchPage.getSelectedFilter());
    }

    @Test
    public void testFilterByPriceHighToLow() {
        searchPage.selectFilterByValue("hilo");
        Assert.assertEquals(searchPage.getSelectedFilter(), "Price (high to low)",
                "Filter not applied, actual: " + searchPage.getSelectedFilter());
    }
}