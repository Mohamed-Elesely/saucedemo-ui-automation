package com.mohamedelesely.saucedemo.pages;

import com.mohamedelesely.saucedemo.core.BasePage;
import io.qameta.allure.Step;
import java.util.List;
import java.util.stream.Collectors;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Checkout step two: order summary before the purchase is confirmed. */
public class CheckoutOverviewPage extends BasePage {

    private static final By ITEM_NAMES = By.cssSelector(".inventory_item_name");
    private static final By ITEM_PRICES = By.cssSelector(".inventory_item_price");
    private static final By SUBTOTAL = By.cssSelector(".summary_subtotal_label");
    private static final By TOTAL = By.cssSelector(".summary_total_label");
    private static final By FINISH_BUTTON = By.cssSelector("[data-test='finish']");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
    }

    public List<String> itemNames() {
        List<WebElement> names = all(ITEM_NAMES);
        return names.stream().map(element -> element.getText().trim()).collect(Collectors.toList());
    }

    public String itemPrice(int index) {
        return all(ITEM_PRICES).get(index).getText().trim();
    }

    public String subtotal() {
        return text(SUBTOTAL);
    }

    public String total() {
        return text(TOTAL);
    }

    @Step("Finish the order")
    public CheckoutCompletePage finishOrder() {
        click(FINISH_BUTTON);
        waitForUrl("/checkout-complete.html");
        return new CheckoutCompletePage(driver);
    }
}
