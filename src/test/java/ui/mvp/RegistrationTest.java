package ui.mvp;

import bo.mvp.LogoutBO;
import bo.mvp.RegistrationBO;
import io.qameta.allure.*;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import ui.TestListener;
import util.MongoCleanup;

@Listeners({TestListener.class})
@Epic("Relocus Web Test Automation Framework")
@Feature("Автентифікація")
public class RegistrationTest {

    private static final String TEST_EMAIL = "test_reg@test.com";

    @BeforeClass
    public void setup() {
        MongoCleanup.deleteUserByEmail(TEST_EMAIL);
    }

    @Test
    @Story("Успішна реєстрація")
    @Description("Перевірка, що новий користувач може зареєструватись з валідними даними")
    @Severity(SeverityLevel.CRITICAL)
    public void successfulRegistrationTest() {
        new RegistrationBO()
                .register(
                        "Тест",
                        "Тестовий",
                         TEST_EMAIL,
                        "1111",
                        "Жіноча",
                        "2021",
                        "Web-Programming"
                )
                .verifyLogOutButton();
    }

    @AfterClass
    public void cleanup() {
        new LogoutBO().logout();
        MongoCleanup.deleteUserByEmail(TEST_EMAIL);
    }
}
