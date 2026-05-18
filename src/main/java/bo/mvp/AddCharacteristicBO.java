package bo.mvp;

import io.qameta.allure.Step;
import org.testng.Assert;
import po.mvp.AddCharacteristicPO;
import po.mvp.AdminPanelPO;

public class AddCharacteristicBO {

    @Step
    public void addCharacteristic(String title) {
        new AdminPanelPO()
                .openAdminPanel()
                .goToCharacteristics()
                .clickAddCharacteristic()
                .enterTitle(title)
                .clickSave()
                .verifyCharacteristicInDb(title);
    }

}