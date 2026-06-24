package com.ui.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

public class SearchPage extends BasePage {

    private static final By FILTER_DROPDOWN = By.xpath("//select[@data-test='product-sort-container']");

    public SearchPage(WebDriver driver) {
        super(driver);
    }

    public void selectFilterByVisibleText(String option) {
        WebElement dropdown = driver.findElement(FILTER_DROPDOWN);
        new Select(dropdown).selectByVisibleText(option);
    }

    public void selectFilterByValue(String value) {
        WebElement dropdown = driver.findElement(FILTER_DROPDOWN);
        new Select(dropdown).selectByValue(value);
    }

    public String getSelectedFilter() {
        WebElement dropdown = driver.findElement(FILTER_DROPDOWN);
        return new Select(dropdown).getFirstSelectedOption().getText();
    }
}