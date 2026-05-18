package ui.mvp;

import bo.mvp.RegistrationBO;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import ui.TestListener;
import util.MongoCleanup;

@Listeners({TestListener.class})
public class RegistrationTest {

    private static final String TEST_EMAIL = "test_reg@test.com";

    @BeforeClass
    public void setup() {
        MongoCleanup.deleteUserByEmail(TEST_EMAIL);
    }

    @Test
    public void successfulRegistrationTest() {
        new RegistrationBO()
                .register(
                        "Тест",
                        "Тестовий",
                        TEST_EMAIL,
                        "1111",
                        "Жіноча",
                        "2021",
                        "Web-Programming"
                )
                .verifyLogOutButton();
    }

    @AfterClass
    public void cleanup() {
        MongoCleanup.deleteUserByEmail(TEST_EMAIL);
    }
}