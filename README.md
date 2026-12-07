# SauceDemo UI Automation

A Selenium WebDriver test suite for the [SauceDemo](https://www.saucedemo.com) practice store, written in Java with TestNG, Maven, the Page Object Model and Allure reports.

Ten tests cover login, the product catalogue, the cart and the full checkout flow, including the negative cases a tester would look for: a locked out user, a wrong password, an empty username, a missing postal code.

![Allure report overview](docs/allure-report-overview.png)

## What the suite covers

| Test class | Test | What it checks |
| --- | --- | --- |
| `LoginTest` | `standardUserCanLogIn` | Valid credentials land on the inventory page with the Products title |
| `LoginTest` | `lockedOutUserIsRefused` | `locked_out_user` gets the locked out message and stays on the login page |
| `LoginTest` | `wrongPasswordIsRejected` | A wrong password returns the "username and password do not match" error |
| `LoginTest` | `emptyUsernameIsRejected` | Submitting without a username returns "Username is required" |
| `CartTest` | `addingProductsUpdatesTheCart` | Two products update the badge to 2 and both appear on the cart page |
| `CartTest` | `removingProductUpdatesTheCart` | Removing one product leaves the other and drops the badge to 1 |
| `CartTest` | `sortingByPriceOrdersTheCatalogue` | "Price (low to high)" actually returns ascending prices |
| `CheckoutTest` | `customerCanCompleteAPurchase` | Login, add to cart, checkout with valid details, order confirmed |
| `CheckoutTest` | `overviewShowsTheSelectedProduct` | The overview shows the product, its price and a total |
| `CheckoutTest` | `checkoutWithoutPostalCodeIsBlocked` | Checkout is blocked with "Postal Code is required" and stays on step one |

Last run: **10 tests, 0 failures** on Chrome 157 with JDK 17, in about 23 seconds.

## Structure

```
pom.xml                                  Maven build, dependencies and the TestNG suite
testng.xml                               suite definition, grouped as Login / Cart / Checkout
src/main/java/.../core/Config.java       base URL and headless flag, both overridable
src/main/java/.../core/DriverFactory.java creates and quits one ChromeDriver per test
src/main/java/.../core/BasePage.java     explicit waits, click/type/select helpers
src/main/java/.../pages/                 one class per screen: Login, Inventory, Cart,
                                         CheckoutInformation, CheckoutOverview, CheckoutComplete
src/test/java/.../tests/BaseTest.java    browser setup and a screenshot attached to failed tests
src/test/java/.../tests/                 LoginTest, CartTest, CheckoutTest
docs/                                    screenshots of the Allure report
```

Every page object takes a `WebDriver` in its constructor and returns the next page object from each action, so a test reads as a flow: `login().addProductToCart("sauce-labs-backpack").openCart().checkout()`.

There are no `Thread.sleep` calls and no implicit waits. Each interaction waits for the state the page itself produces, such as the add-to-cart button turning into a remove button, or the URL moving to the next step.

## How to run

Requirements: JDK 17 or newer, Maven 3.9, and Chrome installed. Selenium Manager downloads the matching driver on the first run.

```bash
mvn test                        # headless Chrome, the default
mvn test -Dheadless=false       # watch the browser
mvn test -DbaseUrl=https://www.saucedemo.com
```

Allure report:

```bash
mvn test
allure serve target/allure-results      # needs the Allure command line installed
```

The results land in `target/allure-results`; `allure generate target/allure-results -o allure-report` writes a static report you can open or attach to a CI job.

## A note on the interaction helpers

`BasePage.click()` and `BasePage.type()` dispatch through the DOM (a DOM click, and the native value setter plus `input`/`change` events) instead of calling `element.click()` and `sendKeys()`. The React build ignores the mouse and keyboard events Chrome receives from WebDriver when the suite runs headless, so raw interactions silently do nothing while the tests still report green on the wrong state. Dispatching the same actions through the DOM keeps the app in sync and the suite deterministic in CI. Everything else, including the waits and the assertions, is ordinary Selenium and TestNG.

## Notes

- Credentials are the public SauceDemo practice accounts (`standard_user`, `locked_out_user` / `secret_sauce`), so nothing secret is stored in the repository.
- `target/`, `allure-results/` and `allure-report/` are ignored by git.
