package ui.mvp;

import bo.mvp.AddSkillBO;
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
public class AddSkillTest {

    private static final String TEST_SKILL = "Auto_Skill_Test";
    private static final String TEST_CHARACTERISTIC = "Auto_Characteristic_Test";

    @BeforeClass
    public void setup() {
        MongoCleanup.deleteSkillByType(TEST_SKILL);
        new LogoutBO().logout();
        new LoginBO().login("razdva@test.com", "1111");
    }

    @Test
    @Story("Додавання скілу")
    @Description("Перевірка, що адмін може додати новий скіл з створеною характеристикою та збереження в базі даних")
    @Severity(SeverityLevel.NORMAL)
    public void addSkillTest() {
        new AddSkillBO()
                .addSkill(TEST_SKILL, TEST_CHARACTERISTIC);
    }

    @AfterClass
    public void cleanup() {
        MongoCleanup.deleteSkillByType(TEST_SKILL);
    }
}