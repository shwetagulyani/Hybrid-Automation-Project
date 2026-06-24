package com.ui.automation.tests;

import com.ui.automation.base.BaseTest;
import com.ui.automation.pages.SignUpPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class SignUpTests extends BaseTest {

    private SignUpPage signUpPage;

    @BeforeMethod
    public void initPage(){
        signUpPage = new SignUpPage(driver);
    }

    @Test(description = "SignUpTest")
    public void SignUpTest(){
        signUpPage.signUp("standard_user", "secret_sauce");
        Assert.assertTrue(driver.getCurrentUrl().contains("inventory"));

    }
}
