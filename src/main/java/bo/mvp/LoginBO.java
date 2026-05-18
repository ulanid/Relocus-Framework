package bo.mvp;

import io.qameta.allure.Step;
import po.mvp.HomePO;
import po.mvp.LoginPO;

public class LoginBO {

    @Step
    public HomePO login(String username, String password) {
        return new LoginPO()
                .enterUsername(username)
                .enterPassword(password)
                .clickLogIn();
    }
}