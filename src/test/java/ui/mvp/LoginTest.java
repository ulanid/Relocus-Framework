package ui.mvp;

import bo.mvp.LoginBO;
import io.qameta.allure.*;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import ui.TestListener;

@Listeners({TestListener.class})
@Epic("Relocus Web Test Automation Framework")
@Feature("Автентифікація")
public class LoginTest {

    @Test
    @Story("Успішний логін")
    @Description("Перевірка, що користувач може увійти з валідними даними та бачить свою пошту та кнопку виходу")
    @Severity(SeverityLevel.CRITICAL)
    public void successfulLoginTest() {
        new LoginBO()
                .login("razdva@test.com", "1111")
                .verifyLogOutButton()
                .verifyMyEmail();
    }
}