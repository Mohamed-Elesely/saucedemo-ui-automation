package com.mohamedelesely.saucedemo.core;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Shared explicit-wait helpers for every page object.
 *
 * <p>Interactions are dispatched through the DOM on purpose. The SauceDemo React build ignores the
 * mouse and keyboard events Chrome receives from WebDriver when the suite runs headless, so raw
 * {@code element.click()} and {@code sendKeys} silently do nothing. Dispatching the same click and
 * setting the value with the native setter plus input/change events keeps the app in sync and the
 * suite deterministic in CI.</p>
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    protected void type(By locator, String text) {
        WebElement field = visible(locator);
        ((JavascriptExecutor) driver).executeScript(
                "const el = arguments[0];"
                        + "const value = arguments[1];"
                        + "const setter = Object.getOwnPropertyDescriptor(el.constructor.prototype, 'value').set;"
                        + "setter.call(el, value);"
                        + "el.dispatchEvent(new Event('input', { bubbles: true }));"
                        + "el.dispatchEvent(new Event('change', { bubbles: true }));",
                field, text);
    }

    protected void selectByText(By locator, String visibleText) {
        ((JavascriptExecutor) driver).executeScript(
                "const select = arguments[0];"
                        + "const wanted = arguments[1];"
                        + "const option = Array.from(select.options).find(o => o.text.trim() === wanted);"
                        + "if (!option) { throw new Error('Option not found: ' + wanted); }"
                        + "select.value = option.value;"
                        + "select.dispatchEvent(new Event('change', { bubbles: true }));",
                visible(locator), visibleText);
    }

    protected String text(By locator) {
        return visible(locator).getText().trim();
    }

    protected List<WebElement> all(By locator) {
        return driver.findElements(locator);
    }

    protected boolean isVisible(By locator) {
        try {
            return visible(locator).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Waits until the browser URL contains the given fragment. */
    protected void waitForUrl(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }
}
