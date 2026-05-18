package bo.mvp;

import io.qameta.allure.Step;
import org.testng.Assert;
import po.mvp.AddSkillPO;
import po.mvp.AdminPanelPO;

public class AddSkillBO {

    @Step
    public void addSkill(String skillName, String characteristicName) {
        new AdminPanelPO()
                .openAdminPanel()
                .goToSkills()
                .clickAddSkill()
                .enterSkillName(skillName)
                .selectCharacteristic(characteristicName)
                .clickSave()
                .verifySkillInDb(skillName);
    }
}