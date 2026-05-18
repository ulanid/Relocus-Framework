package po.mvp;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import util.AIDescription;
import util.CustomElement;
import util.Decorator;

import java.time.Duration;

import static driver.DriverProvider.getDriver;

public class TakeTestPO {

    public TakeTestPO() {
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[contains(@class,'card-title')]")));
        PageFactory.initElements(new Decorator(getDriver()), this);
    }

    @FindBy(xpath = "//input[contains(@placeholder,'Пошук тестів')]")
    @AIDescription("search input field with class searchbar on main page for filtering tests [TakeTestPO.searchInput]")
    private CustomElement searchInput;

    @FindBy(xpath = "//button[contains(@class,'start_test_btn')]")
    @AIDescription("button with class begin-test-btn and text Почати inside test card [TakeTestPO.startTestButton]")
    private CustomElement startTestButton;

    @FindBy(xpath = "//button[contains(@class,'start-btn')]")
    @AIDescription("button with class desc-begin-btn and text Почати тест inside modal footer div [TakeTestPO.startTestDescriptionButton]")
    private CustomElement startTestDescriptionButton;

    @FindBy(xpath = "//button[contains(@class,'yesno-btn') and contains(@class,'yes')]")
    @AIDescription("button with class yes-answer-btn and text Так in question card [TakeTestPO.yesButton]")
    private CustomElement yesButton;

    @FindBy(xpath = "//button[contains(@class,'create_test')]")
    @AIDescription("button with class finish-test-btn and text Завершити тест at bottom of test page [TakeTestPO.finishTestButton]")
    private CustomElement finishTestButton;

    @FindBy(xpath = "//textarea[contains(@class,'feedback-textarea')]")
    @AIDescription("textarea element with class test-feedback-input in feedback form [TakeTestPO.feedbackTextarea]")
    private CustomElement feedbackTextarea;

    @FindBy(xpath = "//button[contains(@class,'feedback-submit-btn')]")
    @AIDescription("button element with class submit-feedback-btn in feedback form [TakeTestPO.submitFeedbackButton]")
    private CustomElement submitFeedbackButton;

    public TakeTestPO searchTest(String testTitle) {
        searchInput.sendKeys(testTitle);
        new WebDriverWait(getDriver(), Duration.ofSeconds(15))
                .withMessage("Test card with start button not found after searching for: " + testTitle)
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//button[normalize-space()='Почати']")));
        ((JavascriptExecutor) getDriver()).executeScript("window.scrollBy(0, 1000);");
        return this;
    }

    public TakeTestPO clickStartTest(String testTitle) {
        startTestButton.click();
        return this;
    }

    public TakeTestPO clickStartTestDescription() {
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[contains(@class,'modal') and contains(@class,'show')]")));
        startTestDescriptionButton.click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/test/"));
        return this;
    }

    public TakeTestPO clickYes() {
        yesButton.click();
        return this;
    }

    public TakeTestPO clickFinishTest() {
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[normalize-space()='Завершити тест']")));
        finishTestButton.click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//textarea[@placeholder]")));
        return this;
    }

    public TakeTestPO enterFeedback(String message) {
        feedbackTextarea.sendKeys(message);
        return this;
    }

    public TakeTestPO clickSubmitFeedback() {
        submitFeedbackButton.click();
        return this;
    }

    public void verifyFeedbackVisible(String message) {
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .withMessage("Feedback verification failed: message '" + message + "' not found on page")
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[contains(@class,'feedback-message') and contains(text(),'" + message + "')]")));
        System.out.println("Feedback verification: message '" + message + "' found on page");
    }
}