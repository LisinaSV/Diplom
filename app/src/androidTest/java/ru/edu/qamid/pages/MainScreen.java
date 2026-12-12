package ru.edu.qamid.pages;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
public final class MainScreen {

    private MainScreen() {
    }

    public static final String APP_BAR_TITLE_TEXT = "First Moscow";

    public static void checkMainScreenOpened() {
        onView(withId(ru.edu.qamid.R.id.custom_app_bar_title_text_view))
                .check(matches(withText(APP_BAR_TITLE_TEXT)));
    }
}
