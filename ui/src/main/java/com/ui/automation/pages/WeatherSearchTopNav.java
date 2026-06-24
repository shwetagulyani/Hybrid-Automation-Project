package com.ui.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class WeatherSearchTopNav extends BasePage {

    public WeatherSearchTopNav(WebDriver driver){
        super(driver);
    }

    private final By SEARCH_FIELD = By.xpath("//input[@placeholder='Search City']");

    private final By FIRST_RESULT = By.xpath("(//div[@class='text-base font-medium text-white'])[1]");

    public void searchCity(String city) {
        type(SEARCH_FIELD, city);
    }

    public String getFirstResultCityName() {
        return getText(FIRST_RESULT);
    }

    public void searchDropDownClick() {
        click(FIRST_RESULT);
    }



}
