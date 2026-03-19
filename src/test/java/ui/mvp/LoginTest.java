package ui.mvp;

import bo.mvp.LoginBO;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import ui.TestListener;

@Listeners({TestListener.class})
public class LoginTest {

    @Test
    public void successfulLoginTest() {
        new LoginBO()
                .login("razdva@test.com", "1111")
                .verifyLogOutButton()
                .verifyMyEmail();
    }

}
