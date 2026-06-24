package com.ui.automation.tests;

import com.ui.automation.base.BaseTest;
import com.ui.automation.pages.WeatherDetailsPage;
import com.ui.automation.pages.WeatherSearchTopNav;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class WeatherTest extends BaseTest {

    private WeatherDetailsPage weatherDetailsPage;
    private WeatherSearchTopNav weatherSearchTopNav;

    @BeforeMethod
    public void initPage() {
        weatherSearchTopNav = new WeatherSearchTopNav(driver);
        weatherDetailsPage = new WeatherDetailsPage(driver);
    }

    @DataProvider(name = "cityData")
    public Object[][] cityData() {
        return new Object[][] {
                {"Dubai"}
        };
    }

    @Test(dataProvider = "cityData", description = "Verify weather search and evening temp for a city")
    public void searchWeather(String city) {

        // Step 1 — search city in top nav
        weatherSearchTopNav.searchCity(city);

        // Step 2 — validate first result contains expected city and click it
        String firstResult = weatherSearchTopNav.getFirstResultCityName();
        Assert.assertTrue(firstResult.contains(city),
                "First dropdown result mismatch. Expected: " + city + ", actual: " + firstResult);

        weatherSearchTopNav.searchDropDownClick();

        // Step 3 — wait for navigation and validate redirected to city page
        String currentUrl = weatherDetailsPage.waitAndGetCurrentUrl();
        Assert.assertTrue(currentUrl.contains("city"),
                "URL does not contain 'city', actual URL: " + currentUrl);

        // Step 4 — click the day that is 2 days from today
        weatherDetailsPage.daysFromTodayClick(2);

        // Step 5 — validate 6pm evening temperature is set
        Assert.assertTrue(weatherDetailsPage.isEveningTempSet(),
                "Evening (6pm) temperature for day+2 is not set for city: " + city);
    }
}