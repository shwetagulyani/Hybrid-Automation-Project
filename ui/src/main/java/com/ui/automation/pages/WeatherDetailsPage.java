package com.ui.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class WeatherDetailsPage extends BasePage{

    public WeatherDetailsPage(WebDriver driver){
        super(driver);
    }

    private static final String DAY_TAB    = "//div[contains(@class,'weather-scrollable')]//button[%d]";
    private static final By     EVENING_6PM = By.xpath("//span[text()='6 p.m']");

    public void daysFromTodayClick(int days) {
        By dayTab = By.xpath(String.format(DAY_TAB, days + 1));
        scrollIntoView(dayTab);
        click(dayTab);
    }

    public String waitAndGetCurrentUrl() {
        waitForUrlToContain("city");
        return getCurrentUrl();
    }

    public boolean isEveningTempSet() {
        return isDisplayed(EVENING_6PM);
    }

}
