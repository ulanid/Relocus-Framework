package bo.mvp;

import io.qameta.allure.Step;
import po.mvp.HomePO;

public class LogoutBO {

    @Step
    public void logout() {
        new HomePO().logout();
    }
}