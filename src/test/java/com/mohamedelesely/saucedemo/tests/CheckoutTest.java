package com.mohamedelesely.saucedemo.tests;

import com.mohamedelesely.saucedemo.core.DriverFactory;
import com.mohamedelesely.saucedemo.pages.CheckoutCompletePage;
import com.mohamedelesely.saucedemo.pages.CheckoutInformationPage;
import com.mohamedelesely.saucedemo.pages.CheckoutOverviewPage;
import com.mohamedelesely.saucedemo.pages.LoginPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("SauceDemo store")
@Feature("Checkout")
public class CheckoutTest extends BaseTest {

    private CheckoutInformationPage startCheckout() {
        return new LoginPage(DriverFactory.getDriver())
                .open()
                .loginAs(VALID_USER, PASSWORD)
                .addProductToCart("sauce-labs-backpack")
                .openCart()
                .checkout();
    }

    @Test(description = "A customer can buy a product end to end")
    @Description("Login, add a product, checkout with valid details and confirm the order")
    public void customerCanCompleteAPurchase() {
        CheckoutCompletePage complete = startCheckout()
                .fillCustomerDetails("Mohamed", "Elesely", "12345")
                .continueToOverview()
                .finishOrder();

        Assert.assertEquals(complete.confirmationMessage(), "Thank you for your order!",
                "Order confirmation message");
        Assert.assertTrue(complete.currentUrl().contains("/checkout-complete.html"), "Should end on the complete page");
    }

    @Test(description = "The order overview shows the product and its price")
    public void overviewShowsTheSelectedProduct() {
        CheckoutOverviewPage overview = startCheckout()
                .fillCustomerDetails("Mohamed", "Elesely", "12345")
                .continueToOverview();

        Assert.assertEquals(overview.itemNames().get(0), "Sauce Labs Backpack", "Product on the overview");
        Assert.assertEquals(overview.itemPrice(0), "$29.99", "Price on the overview");
        Assert.assertTrue(overview.total().contains("Total:"), "A total should be displayed");
    }

    @Test(description = "Checkout is blocked when the postal code is missing")
    public void checkoutWithoutPostalCodeIsBlocked() {
        CheckoutInformationPage information = startCheckout()
                .fillCustomerDetails("Mohamed", "Elesely", "")
                .continueExpectingError();

        Assert.assertTrue(information.errorMessage().contains("Postal Code is required"),
                "Expected postal code error, got: " + information.errorMessage());
        Assert.assertTrue(information.currentUrl().contains("/checkout-step-one.html"),
                "Should stay on the information step");
    }
}
