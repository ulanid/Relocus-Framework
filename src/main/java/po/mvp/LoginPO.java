package po.mvp;

import ai.OllamaService;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import util.Decorator;

import java.time.Duration;

import static driver.DriverProvider.getDriver;

public class LoginPO {

    public LoginPO() {
        PageFactory.initElements(new Decorator(getDriver()), this);
        getDriver().get("http://localhost:3000/");
        getDriver().manage().window().maximize();
    }

    @FindBy(xpath = "//wrong"
            //"//*[@id=\"root\"]/div[4]/form/div[1]/input")
    )
    private WebElement usernameInput;

    @FindBy(xpath = "//wrong"
            //"//*[@id=\"root\"]/div[4]/form/div[2]/input")
    )
    private WebElement passwordInput;

    @FindBy(xpath = "//wrong"
            //"//*[@id=\"root\"]/div[4]/form/button")
    )
    private WebElement logInButton;

    public LoginPO enterUsername(String username) {
        try {
            usernameInput.sendKeys(username);
        } catch (Exception ignored) {
            System.out.println("Username locator failed.");
            OllamaService.findElement("email input field").sendKeys(username);
        }
        return this;
    }

    public LoginPO enterPassword(String password) {
        try {
            passwordInput.sendKeys(password);
        } catch (Exception ignored) {
            System.out.println("Password locator failed.");
            OllamaService.findElement("password input field").sendKeys(password);
        }
        return this;
    }

    public HomePO clickLogIn() {
        try {
            logInButton.click();
        } catch (Exception ignored) {
            System.out.println("Login button locator failed.");
            OllamaService.findElement("button type submit with text Увійти").click();
        }

        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(driver -> driver.getCurrentUrl().contains("profile"));

        return new HomePO();
    }
}