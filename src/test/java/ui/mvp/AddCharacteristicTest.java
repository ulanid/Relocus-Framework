package ui.mvp;

import bo.mvp.AddCharacteristicBO;
import bo.mvp.LoginBO;
import bo.mvp.LogoutBO;
import io.qameta.allure.*;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import ui.TestListener;
import util.MongoCleanup;

@Listeners({TestListener.class})
@Epic("Relocus Web Test Automation Framework")
@Feature("Адмін панель")
public class AddCharacteristicTest {

    private static final String TEST_TITLE = "Auto_Characteristic_Test";

    @BeforeClass
    public void setup() {
        MongoCleanup.deleteCharacteristicByTitle(TEST_TITLE);
        new LogoutBO().logout();
        new LoginBO().login("razdva@test.com", "1111");
    }

    @Test
    @Story("Додавання характеристики")
    @Description("Перевірка, що адмін може додати нову характеристику та збереження в базі даних")
    @Severity(SeverityLevel.NORMAL)
    public void addCharacteristicTest() {
        new AddCharacteristicBO()
                .addCharacteristic(TEST_TITLE);
    }

    @AfterClass
    public void cleanup() {}
}