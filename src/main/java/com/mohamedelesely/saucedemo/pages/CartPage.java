package com.mohamedelesely.saucedemo.pages;

import com.mohamedelesely.saucedemo.core.BasePage;
import io.qameta.allure.Step;
import java.util.List;
import java.util.stream.Collectors;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriver;

/** Cart page: the list of products the user intends to buy. */
public class CartPage extends BasePage {

    private static final By CART_ITEMS = By.cssSelector(".cart_item");
    private static final By ITEM_NAMES = By.cssSelector(".inventory_item_name");
    private static final By CHECKOUT_BUTTON = By.cssSelector("[data-test='checkout']");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public int itemCount() {
        return all(CART_ITEMS).size();
    }

    public List<String> itemNames() {
        List<WebElement> names = all(ITEM_NAMES);
        return names.stream().map(element -> element.getText().trim()).collect(Collectors.toList());
    }

    @Step("Remove {productSlug} from the cart page")
    public CartPage removeItem(String productSlug) {
        int before = itemCount();
        click(By.cssSelector("[data-test='remove-" + productSlug + "']"));
        wait.until(driver -> driver.findElements(CART_ITEMS).size() == before - 1);
        return this;
    }

    @Step("Proceed to checkout")
    public CheckoutInformationPage checkout() {
        click(CHECKOUT_BUTTON);
        waitForUrl("/checkout-step-one.html");
        return new CheckoutInformationPage(driver);
    }
}
