package bo.mvp;

import io.qameta.allure.Step;
import po.mvp.HomePO;
import po.mvp.RegistrationPO;
import util.PropertyReader;

import static driver.DriverProvider.getDriver;

public class RegistrationBO {

    @Step
    public HomePO register(String firstName, String lastName, String email,
                           String password, String gender, String year, String direction) {
        new LogoutBO().logout();
        getDriver().get(PropertyReader.getProperty("base_url"));
        return new RegistrationPO()
                .clickRegisterNavButton()
                .enterFirstName(firstName)
                .enterLastName(lastName)
                .enterEmail(email)
                .enterPassword(password)
                .enterConfirmPassword(password)
                .selectGender(gender)
                .selectYear(year)
                .selectDirection(direction)
                .clickRegisterButton();
    }
}