package util;

import ai.OllamaService;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static driver.DriverProvider.getDriver;
import static driver.DriverProvider.getWait;

public class CustomElement {

    WebElement webElement;
    String description;

    public CustomElement(WebElement webElement) {
        this.webElement = webElement;
    }

    public WebElement getWebElement() {
        return webElement;
    }

    public void init() {
        if (!isPresent()) {
            System.out.println("[Locator Recovery] Element not found, recovering: " + description);
            webElement = OllamaService.findElementInContext(description);
        }
        getWait()
                .withMessage("Element not visible after init: " + description)
                .until(ExpectedConditions.visibilityOf(webElement));
    }

    private boolean isPresent() {
        if (webElement == null) return false;
        if (description == null) return false;
        try {
            return webElement.isDisplayed() && webElement.isEnabled();
        } catch (StaleElementReferenceException | NoSuchElementException e) {
            return false;
        }
    }

    public CustomElement waitForVisible() {
        init();
        getWait()
                .withMessage("Element not visible after waitForVisible: " + description)
                .until(ExpectedConditions.visibilityOf(webElement));
        return this;
    }

    public void sendKeys(String text) {
        init();
        webElement.sendKeys(text);
    }

    public void click() {
        init();
        webElement.click();
    }

    public void clear() {
        init();
        webElement.clear();
    }

    public String getText() {
        init();
        return webElement.getText();
    }

    public boolean isDisplayed() {
        init();
        return webElement.isDisplayed();
    }

    public void sendKeys(CharSequence... keysToSend) {
        init();
        webElement.sendKeys(keysToSend);
    }
}