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

public class LoginPO {

    public LoginPO() {
        getDriver().get(PropertyReader.getProperty("base_url") + "login");
        ((JavascriptExecutor) getDriver()).executeScript("localStorage.clear();");
        getDriver().navigate().refresh();
        PageFactory.initElements(new Decorator(getDriver()), this);
    }

    @FindBy(xpath = "//*[@id=\"root\"]/div[4]/form/div[1]/input")
    @AIDescription("email input field with type email on login form [LoginPO.usernameInput]")
    private CustomElement usernameInput;

    @FindBy(xpath = "//*[@id=\"root\"]/div[4]/form/div[2]/input")
    @AIDescription("password input field on login form [LoginPO.passwordInput]")
    private CustomElement passwordInput;

    @FindBy(xpath = "//*[@id=\"root\"]/div[4]/form/button")
    @AIDescription("button element with text Увійти on login form [LoginPO.logInButton]")
    private CustomElement logInButton;

    public LoginPO enterUsername(String username) {
        usernameInput.sendKeys(username);
        return this;
    }

    public LoginPO enterPassword(String password) {
        passwordInput.sendKeys(password);
        return this;
    }

    public HomePO clickLogIn() {
        logInButton.click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(driver -> driver.getCurrentUrl().contains("profile"));
        return new HomePO();
    }
}