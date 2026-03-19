package bo.mvp;

import io.qameta.allure.Step;
import po.mvp.LoginPO;
import po.mvp.HomePO;

public class LoginBO {
    private final LoginPO login = new LoginPO();
    @Step

    public HomePO login(String username, String password) {
        return new LoginPO()
                .enterUsername(username)
                .enterPassword(password)
                .clickLogIn();
    }


}

