package bo.mvp;

import io.qameta.allure.Step;
import org.testng.Assert;
import po.mvp.AdminPanelPO;
import po.mvp.CreateTestPO;

public class CreateTestBO {

    @Step
    public void createTest(String title, String description) {
        new AdminPanelPO()
                .openConstructor()
                .enterTestName(title)
                .enterTestDescription(description)
                .selectSkill()
                .addFirstQuestionType()
                .enterQuestionText("Чи відчуваєш ти емпатію до інших?")
                .enterYesScore("5")
                .enterNoScore("0")
                .clickCreateTest()
                .verifyTestInDb(title);
    }

}