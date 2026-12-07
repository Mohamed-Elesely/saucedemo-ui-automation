package com.mohamedelesely.saucedemo.tests;

import com.mohamedelesely.saucedemo.core.DriverFactory;
import com.mohamedelesely.saucedemo.pages.CartPage;
import com.mohamedelesely.saucedemo.pages.InventoryPage;
import com.mohamedelesely.saucedemo.pages.LoginPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import java.util.ArrayList;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("SauceDemo store")
@Feature("Cart")
public class CartTest extends BaseTest {

    private InventoryPage loggedInInventory() {
        return new LoginPage(DriverFactory.getDriver()).open().loginAs(VALID_USER, PASSWORD);
    }

    @Test(description = "Adding two products updates the cart badge and the cart page")
    public void addingProductsUpdatesTheCart() {
        InventoryPage inventory = loggedInInventory()
                .addProductToCart("sauce-labs-backpack")
                .addProductToCart("sauce-labs-bike-light");

        Assert.assertEquals(inventory.cartBadgeCount(), 2, "Cart badge after adding two products");

        CartPage cart = inventory.openCart();
        Assert.assertEquals(cart.itemCount(), 2, "Items listed in the cart");
        Assert.assertTrue(cart.itemNames().contains("Sauce Labs Backpack"), "Backpack should be in the cart");
        Assert.assertTrue(cart.itemNames().contains("Sauce Labs Bike Light"), "Bike light should be in the cart");
    }

    @Test(description = "Removing a product from the cart updates badge and list")
    public void removingProductUpdatesTheCart() {
        InventoryPage inventory = loggedInInventory()
                .addProductToCart("sauce-labs-backpack")
                .addProductToCart("sauce-labs-bike-light")
                .removeProductFromCart("sauce-labs-backpack");

        Assert.assertEquals(inventory.cartBadgeCount(), 1, "Cart badge after removing one product");

        CartPage cart = inventory.openCart();
        Assert.assertEquals(cart.itemCount(), 1, "Items left in the cart");
        Assert.assertEquals(cart.itemNames().get(0), "Sauce Labs Bike Light", "Remaining product");
    }

    @Test(description = "Sorting by price low to high orders the catalogue correctly")
    public void sortingByPriceOrdersTheCatalogue() {
        List<Double> prices = loggedInInventory()
                .sortBy("Price (low to high)")
                .displayedPrices();

        List<Double> sorted = new ArrayList<>(prices);
        sorted.sort(Double::compareTo);

        Assert.assertFalse(prices.isEmpty(), "Catalogue should list products");
        Assert.assertEquals(prices, sorted, "Prices should be in ascending order");
    }
}
