package com.mohamedelesely.saucedemo.pages;

import com.mohamedelesely.saucedemo.core.BasePage;
import io.qameta.allure.Step;
import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Product catalogue page shown after a successful login. */
public class InventoryPage extends BasePage {

    private static final By PAGE_TITLE = By.cssSelector("[data-test='title']");
    private static final By CART_BADGE = By.cssSelector(".shopping_cart_badge");
    private static final By CART_LINK = By.cssSelector(".shopping_cart_link");
    private static final By SORT_DROPDOWN = By.cssSelector("[data-test='product-sort-container']");
    private static final By ITEM_PRICES = By.cssSelector(".inventory_item_price");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    private static By addButton(String productSlug) {
        return By.cssSelector("[data-test='add-to-cart-" + productSlug + "']");
    }

    private static By removeButton(String productSlug) {
        return By.cssSelector("[data-test='remove-" + productSlug + "']");
    }

    public String pageTitle() {
        return text(PAGE_TITLE);
    }

    @Step("Add {productSlug} to the cart")
    public InventoryPage addProductToCart(String productSlug) {
        click(addButton(productSlug));
        // The button switching to "Remove" is the page's own signal that the item is in the cart.
        visible(removeButton(productSlug));
        return this;
    }

    @Step("Remove {productSlug} from the cart")
    public InventoryPage removeProductFromCart(String productSlug) {
        click(removeButton(productSlug));
        visible(addButton(productSlug));
        return this;
    }

    public int cartBadgeCount() {
        return isVisible(CART_BADGE) ? Integer.parseInt(text(CART_BADGE)) : 0;
    }

    @Step("Sort products by {visibleText}")
    public InventoryPage sortBy(String visibleText) {
        selectByText(SORT_DROPDOWN, visibleText);
        return this;
    }

    /** Prices in the order the catalogue currently displays them. */
    public List<Double> displayedPrices() {
        List<Double> prices = new ArrayList<>();
        for (WebElement price : all(ITEM_PRICES)) {
            prices.add(Double.parseDouble(price.getText().replace("$", "").trim()));
        }
        return prices;
    }

    @Step("Open the shopping cart")
    public CartPage openCart() {
        click(CART_LINK);
        waitForUrl("/cart.html");
        return new CartPage(driver);
    }
}
