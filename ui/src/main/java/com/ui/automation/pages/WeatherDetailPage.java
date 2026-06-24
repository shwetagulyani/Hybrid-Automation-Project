package com.ui.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class WeatherDetailPage extends BasePage {

    private static final By CITY_NAME = By.xpath("//h2[@class='city-name']/span[not(@class)]");

    // Daily forecast cards — index is 0-based, so day+2 = index 2
    private static final String FORECAST_CARD   = "(//ul[contains(@class,'day-list')]//li)[%d]";
    private static final String EVENING_TEMP    = "(//ul[contains(@class,'day-list')]//li)[%d]//span[contains(@class,'evening')]";

    public WeatherDetailPage(WebDriver driver) {
        super(driver);
    }

    public String getCityName() {
        return getText(CITY_NAME);
    }

    public boolean isEveningTempSetForDay(int dayIndex) {
        By eveningTempLocator = By.xpath(String.format(EVENING_TEMP, dayIndex));
        String temp = getText(eveningTempLocator);
        return temp != null && !temp.isBlank();
    }
}