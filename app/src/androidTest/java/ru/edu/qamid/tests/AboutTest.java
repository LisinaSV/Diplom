package ru.edu.qamid.tests;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.test.core.app.ActivityScenario;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import ru.edu.qamid.pages.AboutScreen;
import ru.edu.qamid.pages.MainScreen;
import ru.edu.qamid.ui.AppActivity;

public class AboutTest {

    private final MainScreen mainScreen = new MainScreen();
    private final AboutScreen aboutScreen = new AboutScreen();

    @Before
    public void setUp() {
        ActivityScenario.launch(AppActivity.class);

        if (mainScreen.waitAppReady()) {
            mainScreen.openMenu();
            mainScreen.tapLogOut();
            ActivityScenario.launch(AppActivity.class);
        }

        mainScreen.waitLoginScreen();
        mainScreen.tapLogin("login2");
        mainScreen.tapPassword("password2");
        mainScreen.tapEnterButton();
    }

    @Test
    public void testQuotesReopen() {
        aboutScreen.openMenu();
        aboutScreen.openOurMission();
        assertFalse("No quotes on first open",
                aboutScreen.getVisibleQuoteTexts().isEmpty());

        aboutScreen.pressBack();
        aboutScreen.openMenu();
        aboutScreen.openOurMission();
        assertFalse("No quotes after reopen",
                aboutScreen.getVisibleQuoteTexts().isEmpty());
    }

    @Test
    public void testQuotesSwipeBounds() {
        aboutScreen.openMenu();
        aboutScreen.openOurMission();

        List<String> firstPage = aboutScreen.getVisibleQuoteTexts();
        assertFalse("No quotes on first page", firstPage.isEmpty());

        aboutScreen.swipeLeft();
        List<String> secondPage = aboutScreen.getVisibleQuoteTexts();
        assertFalse("No quotes after first swipe", secondPage.isEmpty());

        aboutScreen.swipeLeft();
        aboutScreen.swipeLeft();
        List<String> lastPage = aboutScreen.getVisibleQuoteTexts();
        assertFalse("No quotes at list end", lastPage.isEmpty());

        aboutScreen.swipeRight();
        aboutScreen.swipeRight();
        aboutScreen.swipeRight();
        List<String> backToStart = aboutScreen.getVisibleQuoteTexts();

        assertFalse("Quotes disappeared after return to start",
                backToStart.isEmpty());
        assertTrue("Quotes changed after return to start",
                backToStart.containsAll(firstPage));
    }
}
