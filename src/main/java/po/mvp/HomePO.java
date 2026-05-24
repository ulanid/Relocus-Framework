package po.mvp;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import util.AIDescription;
import util.CustomElement;
import util.Decorator;
import util.PropertyReader;

import java.time.Duration;

import static driver.DriverProvider.getDriver;

public class HomePO {

    public HomePO() {
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(By.xpath("//body")));
        PageFactory.initElements(new Decorator(getDriver()), this);
    }

    @FindBy(xpath = "//*[@id=\"root\"]/div[1]/nav/div/div[3]/a")
    @AIDescription("a element with class navbar_link_exit inside navbar-icons-desktop that logs out user [HomePO.logOutButton]")
    private CustomElement logOutButton;

    @FindBy(xpath = "//*[@id=\"root\"]/div[4]/div[1]/div/div/div[2]/div/div/div/div[3]/div/span")
    @AIDescription("last p element with class field-value inside profile_info div on profile page [HomePO.myEmailVisible]")
    private CustomElement myEmailVisible;

    public HomePO verifyLogOutButton() {
        System.out.println("CURRENT URL: " + getDriver().getCurrentUrl());
        logOutButton.waitForVisible();
        System.out.println("Logout button found");
        return this;
    }

    public HomePO verifyMyEmail() {
        myEmailVisible.waitForVisible();
        System.out.println("Email element found");
        return this;
    }

    public void logout() {
        String currentUrl = getDriver().getCurrentUrl();
        boolean isAuthenticated = currentUrl.contains("profile") ||
                currentUrl.contains("main") ||
                currentUrl.contains("admin") ||
                currentUrl.contains("constructor") ||
                currentUrl.contains("test") ||
                currentUrl.contains("results");

        if (!isAuthenticated) {
            System.out.println("Logout skipped: not on authenticated page");
            return;
        }

        logOutButton.init();
        ((JavascriptExecutor) getDriver())
                .executeScript("arguments[0].scrollIntoView({block: 'center'});", logOutButton.getWebElement());
        new WebDriverWait(getDriver(), Duration.ofSeconds(5))
                .until(ExpectedConditions.elementToBeClickable(logOutButton.getWebElement()));
        ((JavascriptExecutor) getDriver())
                .executeScript("arguments[0].click();", logOutButton.getWebElement());
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.or(
                        ExpectedConditions.urlContains("login"),
                        ExpectedConditions.urlToBe(PropertyReader.getProperty("base_url"))));
    }
}