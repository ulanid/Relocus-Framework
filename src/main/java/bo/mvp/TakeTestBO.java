package bo.mvp;

import io.qameta.allure.Step;
import org.testng.Assert;
import po.mvp.TakeTestPO;

public class TakeTestBO {

    private static final String FEEDBACK_MESSAGE = "Auto_Feedback_Test";

    @Step
    public void takeTest(String testTitle) {
        new TakeTestPO()
                .searchTest(testTitle)
                .clickStartTest(testTitle)
                .clickStartTestDescription()
                .clickYes()
                .clickFinishTest()
                .enterFeedback(FEEDBACK_MESSAGE)
                .clickSubmitFeedback()
                .verifyFeedbackVisible(FEEDBACK_MESSAGE);
    }
}