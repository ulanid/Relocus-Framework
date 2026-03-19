package util;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static driver.DriverProvider.getWait;

public class CustomElement {
        WebElement webElement;

        public CustomElement(WebElement webElement) {
            this.webElement = webElement;
        }

    public WebElement getWebElement() {
        return webElement;
    }

    public CustomElement waitForVisible() {
            getWait().until(ExpectedConditions.visibilityOf(webElement));

            return this;
        }
    }
