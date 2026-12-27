package ru.edu.qamid.pages;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withClassName;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withParent;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.is;

import android.os.SystemClock;
import android.view.View;
import android.view.ViewConfiguration;
import androidx.test.espresso.NoMatchingViewException;
import androidx.test.espresso.PerformException;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.util.HumanReadables;
import androidx.test.espresso.util.TreeIterables;
import org.hamcrest.Matcher;
import java.util.concurrent.TimeoutException;
import ru.edu.qamid.R;

public class MainScreen {

    private final int loginId = R.id.login_edit_text;
    private final int passwordId = R.id.password_edit_text;
    private final int enterButtonId = R.id.enter_button;
    private final int authorizationButtonId = R.id.authorization_image_button;

    public static ViewAction waitForView(final Matcher<View> matcher, final long millis) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isRoot();
            }

            @Override
            public String getDescription() {
                return "wait for view " + matcher + " during " + millis + " millis.";
            }

            @Override
            public void perform(UiController uiController, View view) {
                uiController.loopMainThreadUntilIdle();

                final long startTime = SystemClock.uptimeMillis();
                final long endTime = startTime + millis;
                final long viewTimeoutMs = ViewConfiguration.getLongPressTimeout();

                do {
                    for (View child : TreeIterables.breadthFirstViewTraversal(view)) {
                        if (matcher.matches(child)) {
                            return;
                        }
                    }
                    uiController.loopMainThreadForAtLeast(viewTimeoutMs);
                } while (SystemClock.uptimeMillis() < endTime);

                throw new PerformException.Builder()
                        .withActionDescription(this.getDescription())
                        .withViewDescription(HumanReadables.describe(view))
                        .withCause(new TimeoutException())
                        .build();
            }
        };
    }

    public void tapLogin(String login) {
        onView(withId(loginId)).perform(replaceText(login), closeSoftKeyboard());
    }

    public void tapPassword(String password) {
        onView(withId(passwordId)).perform(replaceText(password), closeSoftKeyboard());
    }

    public void tapEnterButton() {
        onView(withId(enterButtonId)).perform(click());
    }

    public void waitLoginScreen() {
        onView(isRoot()).perform(waitForView(withId(enterButtonId), 15000));
    }

    public boolean waitAppReady() {
        try {
            onView(isRoot()).perform(waitForView(
                    allOf(withId(enterButtonId), isDisplayed()), 15000));
            return false;
        } catch (PerformException e) {
        }

        onView(isRoot()).perform(waitForView(
                allOf(withId(authorizationButtonId), isDisplayed()), 15000));
        return true;
    }

    public void openMenu() {
        onView(withId(authorizationButtonId)).perform(click());
    }

    public void tapLogOut() {
        onView(isRoot()).perform(waitForView(
                allOf(isAssignableFrom(android.widget.TextView.class),
                        withText("Log out")), 5000));

        onView(allOf(withText("Log out"),
                withParent(withParent(withClassName(
                        is("android.widget.LinearLayout"))))))
                .perform(click());
    }

    public void checkLoginScreenVisible() {
        onView(isRoot()).perform(waitForView(withId(enterButtonId), 5000));
        onView(withId(enterButtonId)).check(matches(isDisplayed()));
    }

    public void checkLoginScreenInvisible() {
        onView(isRoot()).perform(waitForView(
                allOf(withId(authorizationButtonId), isDisplayed()), 15000));

        try {
            onView(withId(enterButtonId)).check(matches(isDisplayed()));
            throw new AssertionError("Login screen is still visible after successful login");
        } catch (NoMatchingViewException e) {
        }
    }
}
