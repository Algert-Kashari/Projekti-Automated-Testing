package com.miniproject.pages;

import com.miniproject.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

public class CategoryPage extends BasePage {

    private final By productGridLocator = By.cssSelector("ul.products-grid");
    private final By ajaxLoader = By.cssSelector(".loading-mask, .block-content-wrap.loading");
    private final By firstProductItemLocator = By.cssSelector("ul.products-grid > li.item:first-child");
    private final By productItemsLocator = By.cssSelector("ul.products-grid li.item");
    private final By blackColorFilterLocator = By.xpath("//a[.//img[@alt='Black']]");
    private final By priceFilter0to100Locator = By.cssSelector("a[href*='price=0-100']");

    @FindBy(id = "narrow-by-list")
    private WebElement shoppingOptionsPanel;

    @FindBy(css = "select[title='Sort By']")
    private WebElement sortByDropdown;

    @FindBy(css = "a.skip-link.skip-account")
    private WebElement accountLink;

    public CategoryPage() {
        super();
        waitForPageLoad();
    }

    private void waitForPageLoad() {
        wait.withTimeout(Duration.ofSeconds(30)).until(
            webDriver -> ((JavascriptExecutor) webDriver).executeScript("return document.readyState").equals("complete"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(ajaxLoader));
        wait.until(ExpectedConditions.visibilityOfElementLocated(productGridLocator));
    }

    private void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    public String getFirstProductBoxShadow(boolean afterHover) {
        waitForPageLoad();
        WebElement firstProductLink = driver.findElement(firstProductItemLocator).findElement(By.cssSelector("a.product-image"));
        if (afterHover) {
            new Actions(driver).moveToElement(firstProductLink).perform();
            try { Thread.sleep(500); } catch (InterruptedException e) {}
        }
        return firstProductLink.getCssValue("box-shadow");
    }

    public void filterByBlackColor() {
        waitForPageLoad();
        wait.until(ExpectedConditions.visibilityOf(shoppingOptionsPanel));
        WebElement blackFilter = wait.until(ExpectedConditions.elementToBeClickable(blackColorFilterLocator));
        jsClick(blackFilter);
        waitForPageLoad();
    }

    public boolean areProductsShowingSelectedColorBorder() {
        List<WebElement> products = getProductItems();
        if (products.isEmpty()) {
            return false; // No products to check, so fail.
        }
        // Check every product. If even one doesn't have the style, return false.
        for (WebElement product : products) {
            try {
                WebElement blackSwatchLink = product.findElement(By.cssSelector("a[title='Black']"));
                String borderStyle = blackSwatchLink.getCssValue("border");
                // Check if the border is a solid blueish color. The exact color is 'rgb(51, 153, 204)'
                if (!borderStyle.contains("1px solid rgb(51, 153, 204)")) {
                    return false;
                }
            } catch (Exception e) {
                // If a product doesn't have a black swatch at all, it's a filter failure.
                return false;
            }
        }
        // If the loop completes without returning false, all products are correct.
        return true;
    }


    public void filterByPrice0to100() {
        waitForPageLoad();
        WebElement priceFilter = wait.until(ExpectedConditions.elementToBeClickable(priceFilter0to100Locator));
        jsClick(priceFilter);
        waitForPageLoad();
    }

    public List<WebElement> getProductItems() {
        waitForPageLoad();
        return driver.findElements(productItemsLocator);
    }

    public void sortByPrice() {
        waitForPageLoad();
        new Select(sortByDropdown).selectByVisibleText("Price");
        waitForPageLoad();
    }

    public List<Double> getProductPrices() {
        return getProductItems().stream()
            .map(product -> {
                String priceText;
                List<WebElement> specialPrice = product.findElements(By.cssSelector(".special-price .price"));
                priceText = !specialPrice.isEmpty() ? specialPrice.get(0).getText() : product.findElement(By.cssSelector(".regular-price .price")).getText();
                return Double.parseDouble(priceText.replaceAll("[^0-9.]", ""));
            }).collect(Collectors.toList());
    }

    public void addFirstTwoProductsToWishlist() {
        waitForPageLoad();
        List<WebElement> products = getProductItems();
        if (products.size() < 2) throw new IllegalStateException("Not enough products available.");

        addProductToWishlist(products.get(0));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("li.success-msg")));
        driver.navigate().back();
        waitForPageLoad();

        products = getProductItems();
        addProductToWishlist(products.get(1));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("li.success-msg")));
    }

    private void addProductToWishlist(WebElement product) {
        new Actions(driver).moveToElement(product).perform();
        WebElement wishlistLink = wait.until(ExpectedConditions.elementToBeClickable(product.findElement(By.cssSelector(".link-wishlist"))));
        jsClick(wishlistLink);
    }

    public String getWishlistCountInHeader() {
        wait.until(ExpectedConditions.elementToBeClickable(accountLink)).click();
        WebElement wishlistLinkInDropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.cssSelector("div#header-account a[href*='wishlist']")
        ));
        return wishlistLinkInDropdown.getText().replace("items", "").replace("(", "").replace(")", "").trim();
    }
}