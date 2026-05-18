package ui.mvp;

import bo.mvp.AddCharacteristicBO;
import bo.mvp.LoginBO;
import bo.mvp.LogoutBO;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import ui.TestListener;
import util.MongoCleanup;

@Listeners({TestListener.class})
public class AddCharacteristicTest {

    private static final String TEST_TITLE = "Auto_Characteristic_Test";

    @BeforeClass
    public void setup() {
        MongoCleanup.deleteCharacteristicByTitle(TEST_TITLE);
        new LogoutBO().logout();
        new LoginBO().login("razdva@test.com", "1111");
    }

    @Test
    public void addCharacteristicTest() {
        new AddCharacteristicBO()
                .addCharacteristic(TEST_TITLE);
    }

    @AfterClass
    public void cleanup() {}
}