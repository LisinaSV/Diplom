package ru.edu.qamid.tests;

import androidx.test.core.app.ActivityScenario;
import org.junit.Before;
import org.junit.Test;
import ru.edu.qamid.pages.MainScreen;
import ru.edu.qamid.ui.AppActivity;

public class LoginTest {

    private final MainScreen mainScreen = new MainScreen();

    @Before
    public void setUp() {
        ActivityScenario.launch(AppActivity.class);

        if (mainScreen.waitAppReady()) {
            mainScreen.openMenu();
            mainScreen.tapLogOut();
            ActivityScenario.launch(AppActivity.class);
        }

        mainScreen.waitLoginScreen();
    }

    @Test
    public void testValidLogin() {
        mainScreen.tapLogin("login2");
        mainScreen.tapPassword("password2");
        mainScreen.tapEnterButton();
        mainScreen.checkLoginScreenInvisible();
    }

    @Test
    public void testLoginWithWrongPassword() {
        mainScreen.tapLogin("login2");
        mainScreen.tapPassword("wrong_password");
        mainScreen.tapEnterButton();
        mainScreen.checkLoginScreenVisible();
    }

    @Test
    public void testLoginWithEmptyFields() {
        mainScreen.tapEnterButton();
        mainScreen.checkLoginScreenVisible();
    }

    @Test
    public void testLoginWithInvalidLogin() {
        mainScreen.tapLogin("invalid_login");
        mainScreen.tapPassword("password2");
        mainScreen.tapEnterButton();
        mainScreen.checkLoginScreenVisible();
    }

    @Test
    public void testLogout() {
        mainScreen.tapLogin("login2");
        mainScreen.tapPassword("password2");
        mainScreen.tapEnterButton();
        mainScreen.openMenu();
        mainScreen.tapLogOut();
        mainScreen.checkLoginScreenVisible();
    }
}
