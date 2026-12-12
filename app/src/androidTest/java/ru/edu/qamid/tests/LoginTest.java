package ru.edu.qamid.tests;
import android.content.Context;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import java.io.File;
import ru.edu.qamid.pages.LoginScreen;
import ru.edu.qamid.pages.MainScreen;
import ru.edu.qamid.ui.AppActivity;

@LargeTest
@RunWith(AndroidJUnit4.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LoginTest {

    private final LoginScreen loginScreen = new LoginScreen();

    @Before
    public void setUp() {
        clearAppState();
        ActivityScenario.launch(AppActivity.class);
        loginScreen.checkLoginScreenDisplayed();
    }

    @Test
    public void testInvalidLogin() {
        loginScreen.enterLogin(User.INVALID_LOGIN);
        loginScreen.enterPassword(User.VALID_PASSWORD);
        loginScreen.tapSignIn();
        loginScreen.checkErrorShown("Something went wrong. Try again later");
    }

    @Test
    public void testInvalidPassword() {
        loginScreen.enterLogin(User.VALID_LOGIN);
        loginScreen.enterPassword(User.INVALID_PASSWORD);
        loginScreen.tapSignIn();
        loginScreen.checkErrorShown("Something went wrong. Try again later");
    }

    @Test
    public void testEmptyFields() {
        loginScreen.tapSignIn();
        loginScreen.checkErrorShown("Login and password cannot be empty");
    }

    @Test
    public void testValidLogin() {
        loginScreen.enterLogin(User.VALID_LOGIN);
        loginScreen.enterPassword(User.VALID_PASSWORD);
        loginScreen.tapSignIn();
        MainScreen.checkMainScreenOpened();
    }

    private void clearAppState() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        File prefsDir = new File(context.getApplicationInfo().dataDir, "shared_prefs");
        File[] prefsFiles = prefsDir.listFiles();
        if (prefsFiles != null) {
            for (File file : prefsFiles) {
                file.delete();
            }
        }
        File filesDir = context.getFilesDir();
        File[] files = filesDir.listFiles();
        if (files != null) {
            for (File file : files) {
                file.delete();
            }
        }
    }
}
