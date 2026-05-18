package po.mvp;

import org.bson.Document;
import org.openqa.selenium.By;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import util.AIDescription;
import util.CustomElement;
import util.Decorator;
import util.MongoProvider;

import java.time.Duration;

import static driver.DriverProvider.getDriver;

public class AddSkillPO {

    public AddSkillPO() {
        PageFactory.initElements(new Decorator(getDriver()), this);
    }

    @FindBy(xpath = "/html/body/div[1]/div[4]/div/div/div[1]/div/div[1]/a")
    @AIDescription("tab link for navigating to skills section in admin panel [AddSkillPO.skillsTab]")
    private CustomElement skillsTab;

    @FindBy(xpath = "/html/body/div[1]/div[4]/div/div/div[2]/div/div[1]/div/button")
    @AIDescription("button with data-testid add_skill that opens modal to add new skill [AddSkillPO.addSkillButton]")
    private CustomElement addSkillButton;

    @FindBy(xpath = "//input[@name='title' and contains(@class,'titleInput')]")
    @AIDescription("text input with data-testid skill_title for entering skill name inside modal [AddSkillPO.skillNameInput]")
    private CustomElement skillNameInput;

    @FindBy(xpath = "//select[.//option[@value]]")
    @AIDescription("select element with data-testid characteristic_select for choosing characteristic inside modal [AddSkillPO.characteristicSelect]")
    private CustomElement characteristicSelect;

    @FindBy(xpath = "//button[contains(@class,'saveButton')]")
    @AIDescription("button with data-testid save_skill inside modal footer for saving new skill [AddSkillPO.saveButton]")
    private CustomElement saveButton;

    public AddSkillPO clickAddSkill() {
        addSkillButton.click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[contains(@class,'modal') and contains(@class,'show')]")));
        return this;
    }

    public AddSkillPO enterSkillName(String name) {
        new WebDriverWait(getDriver(), Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[contains(@class,'modal') and contains(@class,'show')]")));
        skillNameInput.sendKeys(name);
        return this;
    }

    public AddSkillPO selectCharacteristic(String characteristicName) {
        characteristicSelect.init();
        new Select(characteristicSelect.getWebElement()).selectByVisibleText(characteristicName);
        return this;
    }

    public AddSkillPO clickSave() {
        saveButton.click();
        return this;
    }

    public void verifySkillInDb(String type) {
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .withMessage("DB verification failed: skill '" + type + "' not found in 'soft_skills' collection")
                .until(driver -> MongoProvider.getCollection("soft_skills")
                        .find(new Document("type", type))
                        .first() != null);
        System.out.println("DB verification: skill '" + type + "' found in DB");
    }
}