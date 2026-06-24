package com.ui.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class SearchResultsPage extends BasePage {

    private static final By RESULTS_LIST       = By.xpath("//ul[@class='search-dropdown-menu']//li");
    private static final By FIRST_RESULT_LINK  = By.xpath("(//ul[@class='search-dropdown-menu']//li//a)[1]");
    private static final By FIRST_RESULT_CITY  = By.xpath("(//ul[@class='search-dropdown-menu']//li//a/span)[1]");

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public String getFirstResultCityName() {
        return getText(FIRST_RESULT_CITY);
    }

    public void clickFirstResult() {
        click(FIRST_RESULT_LINK);
    }
}