package po.mvp;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.openqa.selenium.By;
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

public class AddCharacteristicPO {

    public AddCharacteristicPO() {
        PageFactory.initElements(new Decorator(getDriver()), this);
    }

    @FindBy(xpath = "//*[@id=\"add_characteristic\"]")
    @AIDescription("button with data-testid add_characteristic that opens modal to add new characteristic [AddCharacteristicPO.addCharacteristicButton]")
    private CustomElement addCharacteristicButton;

    @FindBy(xpath = "/html/body/div[3]/div/div/div[2]/form/div/input")
    @AIDescription("text input with data-testid characteristic_input inside modal dialog for entering characteristic title [AddCharacteristicPO.titleInput]")
    private CustomElement titleInput;

    @FindBy(xpath = "/html/body/div[3]/div/div/div[3]/button[2]")
    @AIDescription("button with data-testid save_characteristic inside modal footer for saving new characteristic [AddCharacteristicPO.saveButton]")
    private CustomElement saveButton;

    public AddCharacteristicPO clickAddCharacteristic() {
        addCharacteristicButton.click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[contains(@class,'modal') and contains(@class,'show')]")));
        return this;
    }

    public AddCharacteristicPO enterTitle(String title) {
        titleInput.sendKeys(title);
        return this;
    }

    public AddCharacteristicPO clickSave() {
        saveButton.click();
        return this;
    }

    public void verifyCharacteristicInDb(String title) {
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .withMessage("DB verification failed: characteristic '" + title + "' not found in 'characteristics' collection")
                .until(driver -> MongoProvider.getCollection("characteristics")
                        .find(new Document("title", title))
                        .first() != null);
        System.out.println("DB verification: characteristic '" + title + "' found in DB");
    }
}