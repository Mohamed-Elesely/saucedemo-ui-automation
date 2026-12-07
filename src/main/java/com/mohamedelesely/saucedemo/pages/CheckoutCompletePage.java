package com.mohamedelesely.saucedemo.pages;

import com.mohamedelesely.saucedemo.core.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Final confirmation screen after a completed purchase. */
public class CheckoutCompletePage extends BasePage {

    private static final By COMPLETE_HEADER = By.cssSelector("[data-test='complete-header']");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    public String confirmationMessage() {
        return text(COMPLETE_HEADER);
    }
}
