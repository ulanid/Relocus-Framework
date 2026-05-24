package ui.mvp;

import bo.mvp.CreateTestBO;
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
@Feature("Конструктор")
public class CreateTestTest {

    private static final String TEST_TITLE = "Auto_Test_Created";

    @BeforeClass
    public void setup() {
        MongoCleanup.deleteTestByTitle(TEST_TITLE);
        new LogoutBO().logout();
        new LoginBO().login("razdva@test.com", "1111");
    }

    @Test
    @Story("Створення тесту")
    @Description("Перевірка, що адмін може створити новий тест в конструкторі та збереження в базі даних")
    @Severity(SeverityLevel.NORMAL)
    public void createTestTest() {
        new CreateTestBO()
                .createTest(TEST_TITLE, "Автоматично створений тест для експерименту");
    }

    @AfterClass
    public void cleanup() {}
}