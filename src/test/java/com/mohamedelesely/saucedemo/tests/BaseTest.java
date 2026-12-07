package com.mohamedelesely.saucedemo.tests;

import com.mohamedelesely.saucedemo.core.DriverFactory;
import io.qameta.allure.Attachment;
import io.qameta.allure.testng.AllureTestNg;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

/** Starts a fresh browser for every test and attaches a screenshot when one fails. */
@Listeners(AllureTestNg.class)
public abstract class BaseTest {

    protected static final String VALID_USER = "standard_user";
    protected static final String LOCKED_OUT_USER = "locked_out_user";
    protected static final String PASSWORD = "secret_sauce";

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        DriverFactory.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            captureScreenshot(result.getMethod().getMethodName());
        }
        DriverFactory.quitDriver();
    }

    @Attachment(value = "Screenshot on failure: {testName}", type = "image/png")
    private byte[] captureScreenshot(String testName) {
        return ((TakesScreenshot) DriverFactory.getDriver()).getScreenshotAs(OutputType.BYTES);
    }
}
