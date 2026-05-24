package ui.mvp;

import bo.mvp.LoginBO;
import bo.mvp.LogoutBO;
import bo.mvp.TakeTestBO;
import io.qameta.allure.*;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import ui.TestListener;
import util.PropertyReader;

import static driver.DriverProvider.getDriver;

@Listeners({TestListener.class})
@Epic("Relocus Web Test Automation Framework")
@Feature("Проходження тесту")
public class TakeTestTest {

    private static final String TEST_TITLE = "Auto_Test_Created";

    @BeforeClass
    public void setup() {
        new LogoutBO().logout();
        new LoginBO().login("razdva@test.com", "1111");
        getDriver().get(PropertyReader.getProperty("base_url") + "main");
    }

    @Test
    @Story("Проходження тесту та відгук")
    @Description("Перевірка, що користувач може пройти тест відповівши на питання та залишити відгук")
    @Severity(SeverityLevel.NORMAL)
    public void takeTestTest() {
        new TakeTestBO()
                .takeTest(TEST_TITLE);
    }
}