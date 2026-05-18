package po.mvp;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import util.AIDescription;
import util.CustomElement;
import util.Decorator;

import java.time.Duration;

import static driver.DriverProvider.getDriver;

public class RegistrationPO {

    public RegistrationPO() {
        PageFactory.initElements(new Decorator(getDriver()), this);
    }

    @FindBy(xpath = "//*[@id=\"root\"]/div[4]/form/a")
    @AIDescription("button or link with text Зареєструватись that navigates to registration page on login form [RegistrationPO.registerNavButton]")
    private CustomElement registerNavButton;

    @FindBy(xpath = "//*[@id=\"root\"]/div[4]/form/div[1]/input")
    @AIDescription("text input with data-testid firstName for entering first name on registration form [RegistrationPO.firstNameInput]")
    private CustomElement firstNameInput;

    @FindBy(xpath = "//*[@id=\"root\"]/div[4]/form/div[2]/input")
    @AIDescription("text input with data-testid lastName for entering last name on registration form [RegistrationPO.lastNameInput]")
    private CustomElement lastNameInput;

    @FindBy(xpath = "//*[@id=\"root\"]/div[4]/form/div[3]/input")
    @AIDescription("email input with data-testid email for entering email address on registration form [RegistrationPO.emailInput]")
    private CustomElement emailInput;

    @FindBy(xpath = "//*[@id=\"root\"]/div[4]/form/div[4]/input")
    @AIDescription("password input with data-testid password for entering new password on registration form [RegistrationPO.passwordInput]")
    private CustomElement passwordInput;

    @FindBy(xpath = "//*[@id=\"root\"]/div[4]/form/div[5]/input")
    @AIDescription("password input with data-testid confirmPassword for confirming password on registration form [RegistrationPO.confirmPasswordInput]")
    private CustomElement confirmPasswordInput;

    @FindBy(xpath = "//*[@id=\"root\"]/div[4]/form/div[6]/select")
    @AIDescription("select element with data-testid sex on registration form [RegistrationPO.genderSelect]")
    private CustomElement genderSelect;

    @FindBy(xpath = "//*[@id=\"root\"]/div[4]/form/div[7]/select")
    @AIDescription("select element with data-testid course on registration form [RegistrationPO.yearSelect]")
    private CustomElement yearSelect;

    @FindBy(xpath = "//*[@id=\"root\"]/div[4]/form/div[8]/select")
    @AIDescription("select element with data-testid direction on registration form [RegistrationPO.directionSelect]")
    private CustomElement directionSelect;

    @FindBy(xpath = "//*[@id=\"root\"]/div[4]/form/button")
    @AIDescription("submit button with text Зареєструватись on registration form [RegistrationPO.registerButton]")
    private CustomElement registerButton;

    public RegistrationPO clickRegisterNavButton() {
        registerNavButton.click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(driver -> driver.getCurrentUrl().contains("registration"));
        return this;
    }

    public RegistrationPO enterFirstName(String firstName) {
        firstNameInput.sendKeys(firstName);
        return this;
    }

    public RegistrationPO enterLastName(String lastName) {
        lastNameInput.sendKeys(lastName);
        return this;
    }

    public RegistrationPO enterEmail(String email) {
        emailInput.sendKeys(email);
        return this;
    }

    public RegistrationPO enterPassword(String password) {
        passwordInput.sendKeys(password);
        return this;
    }

    public RegistrationPO enterConfirmPassword(String password) {
        confirmPasswordInput.sendKeys(password);
        return this;
    }

    public RegistrationPO selectGender(String gender) {
        genderSelect.init();
        ((JavascriptExecutor) getDriver())
                .executeScript("arguments[0].scrollIntoView({block: 'center'});", genderSelect.getWebElement());
        new Select(genderSelect.getWebElement()).selectByVisibleText(gender);
        return this;
    }

    public RegistrationPO selectYear(String year) {
        yearSelect.init();
        ((JavascriptExecutor) getDriver())
                .executeScript("arguments[0].scrollIntoView({block: 'center'});", yearSelect.getWebElement());
        new Select(yearSelect.getWebElement()).selectByVisibleText(year);
        return this;
    }

    public RegistrationPO selectDirection(String direction) {
        directionSelect.init();
        ((JavascriptExecutor) getDriver())
                .executeScript("arguments[0].scrollIntoView({block: 'center'});", directionSelect.getWebElement());
        new Select(directionSelect.getWebElement()).selectByVisibleText(direction);
        return this;
    }

    public HomePO clickRegisterButton() {
        registerButton.click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.invisibilityOfElementLocated(
                        By.xpath("//form[contains(@class,'registrater_main') or contains(@class,'auth_form')]")));
        return new HomePO();
    }
}