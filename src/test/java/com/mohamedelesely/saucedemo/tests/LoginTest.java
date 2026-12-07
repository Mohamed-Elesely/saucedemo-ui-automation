package com.mohamedelesely.saucedemo.tests;

import com.mohamedelesely.saucedemo.core.DriverFactory;
import com.mohamedelesely.saucedemo.pages.InventoryPage;
import com.mohamedelesely.saucedemo.pages.LoginPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("SauceDemo store")
@Feature("Login")
public class LoginTest extends BaseTest {

    @Test(description = "A standard user reaches the product catalogue")
    @Description("Valid credentials log in and land on the inventory page with the Products title")
    public void standardUserCanLogIn() {
        InventoryPage inventory = new LoginPage(DriverFactory.getDriver())
                .open()
                .loginAs(VALID_USER, PASSWORD);

        Assert.assertEquals(inventory.pageTitle(), "Products", "Inventory title");
        Assert.assertTrue(inventory.currentUrl().contains("/inventory.html"), "Should be on the inventory page");
    }

    @Test(description = "A locked out user is refused with the matching message")
    public void lockedOutUserIsRefused() {
        LoginPage login = new LoginPage(DriverFactory.getDriver())
                .open()
                .submitExpectingError(LOCKED_OUT_USER, PASSWORD);

        Assert.assertEquals(login.errorMessage(),
                "Epic sadface: Sorry, this user has been locked out.",
                "Locked out message");
    }

    @Test(description = "A wrong password is rejected")
    public void wrongPasswordIsRejected() {
        LoginPage login = new LoginPage(DriverFactory.getDriver())
                .open()
                .submitExpectingError(VALID_USER, "wrong_password");

        Assert.assertTrue(login.errorMessage().contains("Username and password do not match any user"),
                "Expected credentials error, got: " + login.errorMessage());
    }

    @Test(description = "An empty username is rejected before any login attempt")
    public void emptyUsernameIsRejected() {
        LoginPage login = new LoginPage(DriverFactory.getDriver())
                .open()
                .submitExpectingError("", PASSWORD);

        Assert.assertEquals(login.errorMessage(), "Epic sadface: Username is required", "Username required message");
    }
}
