package com.ui.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private static final By SEARCH_INPUT  = By.xpath("//input[@placeholder='Weather in your city']");
    private static final By SEARCH_BUTTON = By.xpath("//button[@type='submit' and contains(@class,'search')]");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void searchCity(String city) {
        type(SEARCH_INPUT, city);
        click(SEARCH_BUTTON);
    }
}
