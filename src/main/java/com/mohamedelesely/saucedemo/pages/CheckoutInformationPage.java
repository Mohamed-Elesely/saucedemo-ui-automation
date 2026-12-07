package com.mohamedelesely.saucedemo.pages;

import com.mohamedelesely.saucedemo.core.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Checkout step one: the customer information form. */
public class CheckoutInformationPage extends BasePage {

    private static final By FIRST_NAME = By.cssSelector("[data-test='firstName']");
    private static final By LAST_NAME = By.cssSelector("[data-test='lastName']");
    private static final By POSTAL_CODE = By.cssSelector("[data-test='postalCode']");
    private static final By CONTINUE_BUTTON = By.cssSelector("[data-test='continue']");
    private static final By ERROR_MESSAGE = By.cssSelector("[data-test='error']");

    public CheckoutInformationPage(WebDriver driver) {
        super(driver);
    }

    @Step("Enter customer details for {firstName} {lastName}, postal code {postalCode}")
    public CheckoutInformationPage fillCustomerDetails(String firstName, String lastName, String postalCode) {
        type(FIRST_NAME, firstName);
        type(LAST_NAME, lastName);
        type(POSTAL_CODE, postalCode);
        return this;
    }

    @Step("Continue to the order overview")
    public CheckoutOverviewPage continueToOverview() {
        click(CONTINUE_BUTTON);
        waitForUrl("/checkout-step-two.html");
        return new CheckoutOverviewPage(driver);
    }

    @Step("Continue with an incomplete form")
    public CheckoutInformationPage continueExpectingError() {
        click(CONTINUE_BUTTON);
        return this;
    }

    public String errorMessage() {
        return text(ERROR_MESSAGE);
    }
}
