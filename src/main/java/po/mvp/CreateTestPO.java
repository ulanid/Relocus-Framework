package po.mvp;

import org.bson.Document;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import util.AIDescription;
import util.CustomElement;
import util.Decorator;
import util.MongoProvider;

import java.time.Duration;

import static driver.DriverProvider.getDriver;

public class CreateTestPO {

    public CreateTestPO() {
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("test_constructor"));
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//div[contains(@class,'app')]")));
        PageFactory.initElements(new Decorator(getDriver()), this);
    }

    @FindBy(xpath = "//input[contains(@class,'test_name')]")
    @AIDescription("input field with class test-title-input for entering test title in constructor [CreateTestPO.testNameInput]")
    private CustomElement testNameInput;

    @FindBy(xpath = "//textarea[contains(@class,'test_description')]")
    @AIDescription("textarea with class test-desc-input for entering test description in constructor [CreateTestPO.testDescriptionInput]")
    private CustomElement testDescriptionInput;

    @FindBy(xpath = "//div[@id='skill-selector']")
    @AIDescription("div element with id test-skill-selector that acts as dropdown for adding characteristic in constructor page [CreateTestPO.skillSelector]")
    private CustomElement skillSelector;

    @FindBy(xpath = "//li[@role='option' and contains(text(),'Auto_Characteristic_Test')]")
    @AIDescription("li with role option and visible text Auto_Characteristic_Test in open MUI select menu [CreateTestPO.skillOption]")
    private CustomElement skillOption;

    @FindBy(xpath = "//*[@id=\"root\"]/div[4]/aside/div[1]/div[1]/div/div")
    @AIDescription("div containing span with text Так / Ні in side panel of constructor [CreateTestPO.firstQuestionType]")
    private CustomElement firstQuestionType;

    @FindBy(xpath = "//textarea[@id=':r3:']")
    @AIDescription("textarea inside question item for entering question text with maxlength 300 in yes no question [CreateTestPO.questionTextInput]")
    private CustomElement questionTextInput;

    @FindBy(xpath = "//input[@type='number'][@id=':r4:']")
    @AIDescription("number input that follows the Так button in yes no question item [CreateTestPO.yesScoreInput]")
    private CustomElement yesScoreInput;

    @FindBy(xpath = "//input[@type='number'][@id=':r6:']")
    @AIDescription("number input that follows the Ні button in yes no question item [CreateTestPO.noScoreInput]")
    private CustomElement noScoreInput;

    @FindBy(xpath = "//button[contains(text(),'Створити тест')]")
    @AIDescription("button with class create-test-btn and text Створити тест at bottom of constructor [CreateTestPO.createTestButton]")
    private CustomElement createTestButton;

    public CreateTestPO enterTestName(String name) {
        testNameInput.click();
        testNameInput.sendKeys(name);
        return this;
    }

    public CreateTestPO enterTestDescription(String description) {
        testDescriptionInput.click();
        testDescriptionInput.sendKeys(description);
        return this;
    }

    public CreateTestPO selectSkill() {
        skillSelector.click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//li[@role='option']")));
        skillOption.click();
        return this;
    }

    public CreateTestPO addFirstQuestionType() {
        firstQuestionType.click();
        return this;
    }

    public CreateTestPO enterQuestionText(String text) {
        questionTextInput.click();
        questionTextInput.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        questionTextInput.sendKeys(Keys.BACK_SPACE);
        questionTextInput.sendKeys(text);
        return this;
    }

    public CreateTestPO enterYesScore(String score) {
        yesScoreInput.init();
        ((JavascriptExecutor) getDriver())
                .executeScript("arguments[0].scrollIntoView({block: 'center'});", yesScoreInput.getWebElement());
        new WebDriverWait(getDriver(), Duration.ofSeconds(5))
                .until(ExpectedConditions.elementToBeClickable(yesScoreInput.getWebElement()));
        ((JavascriptExecutor) getDriver())
                .executeScript("arguments[0].click();", yesScoreInput.getWebElement());
        yesScoreInput.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        yesScoreInput.sendKeys(Keys.BACK_SPACE);
        yesScoreInput.sendKeys(score);
        return this;
    }

    public CreateTestPO enterNoScore(String score) {
        noScoreInput.init();
        ((JavascriptExecutor) getDriver())
                .executeScript("arguments[0].scrollIntoView({block: 'center'});", noScoreInput.getWebElement());
        new WebDriverWait(getDriver(), Duration.ofSeconds(5))
                .until(ExpectedConditions.elementToBeClickable(noScoreInput.getWebElement()));
        ((JavascriptExecutor) getDriver())
                .executeScript("arguments[0].click();", noScoreInput.getWebElement());
        noScoreInput.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        noScoreInput.sendKeys(Keys.BACK_SPACE);
        noScoreInput.sendKeys(score);
        return this;
    }

    public CreateTestPO clickCreateTest() {
        createTestButton.init();
        ((JavascriptExecutor) getDriver())
                .executeScript("arguments[0].scrollIntoView({block: 'center'});", createTestButton.getWebElement());
        new WebDriverWait(getDriver(), Duration.ofSeconds(5))
                .until(ExpectedConditions.elementToBeClickable(createTestButton.getWebElement()));
        ((JavascriptExecutor) getDriver())
                .executeScript("arguments[0].click();", createTestButton.getWebElement());
        return this;
    }

    public void verifyTestInDb(String title) {
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .withMessage("DB verification failed: test '" + title + "' not found in 'tests' collection")
                .until(driver -> MongoProvider.getCollection("tests")
                        .find(new Document("title", title))
                        .first() != null);
        System.out.println("DB verification: test '" + title + "' found in DB");
    }
}