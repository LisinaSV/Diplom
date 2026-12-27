package ru.edu.qamid.pages;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.app.UiAutomation;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.TextView;

import androidx.test.espresso.Espresso;
import androidx.test.espresso.PerformException;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.util.HumanReadables;
import androidx.test.espresso.util.TreeIterables;
import androidx.test.platform.app.InstrumentationRegistry;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeoutException;

import ru.edu.qamid.R;

public class AboutScreen {

    private static final int MIN_QUOTE_LENGTH = 20;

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

                final long endTime = SystemClock.uptimeMillis() + millis;
                final long stepMs = ViewConfiguration.getLongPressTimeout();

                do {
                    for (View child : TreeIterables.breadthFirstViewTraversal(view)) {
                        if (matcher.matches(child)) {
                            return;
                        }
                    }
                    uiController.loopMainThreadForAtLeast(stepMs);
                } while (SystemClock.uptimeMillis() < endTime);

                throw new PerformException.Builder()
                        .withActionDescription(this.getDescription())
                        .withViewDescription(HumanReadables.describe(view))
                        .withCause(new TimeoutException())
                        .build();
            }
        };
    }

    public static Matcher<View> isQuoteTextView() {
        return new TypeSafeMatcher<View>() {
            @Override
            protected boolean matchesSafely(View view) {
                if (!(view instanceof TextView)) {
                    return false;
                }
                CharSequence cs = ((TextView) view).getText();
                return cs != null && cs.length() > MIN_QUOTE_LENGTH;
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("TextView with text longer than " + MIN_QUOTE_LENGTH);
            }
        };
    }

    public void openMenu() {
        onView(isRoot()).perform(waitForView(
                allOf(withId(R.id.authorization_image_button), isDisplayed()), 15000));
        try {
            onView(withId(R.id.authorization_image_button)).perform(click());
        } catch (PerformException e) {
            throw new AssertionError("Кнопка меню не кликается. Тексты активного окна: "
                    + getAllDeviceTexts(), e);
        }
    }

    public void openOurMission() {
        try {
            onView(isRoot()).perform(waitForView(
                    allOf(isAssignableFrom(TextView.class), withText("Log out"), isDisplayed()), 1000));
            Espresso.pressBack();
        } catch (PerformException ignored) {
        }

        try {
            onView(isRoot()).perform(waitForView(
                    allOf(withContentDescription("Our Mission"), isDisplayed()), 15000));
        } catch (PerformException e) {
            throw new AssertionError("Карточка 'Our Mission' не найдена на главном экране. "
                    + "Тексты активного окна: " + getAllDeviceTexts(), e);
        }

        onView(withContentDescription("Our Mission")).perform(click());

        try {
            onView(isRoot()).perform(waitForView(
                    allOf(isQuoteTextView(), isDisplayed()), 15000));
        } catch (PerformException e) {
            throw new AssertionError("После клика по карточке цитаты не появились. "
                    + "Тексты активного окна после клика: " + getAllDeviceTexts(), e);
        }
    }

    public List<String> getAllDeviceTexts() {
        final List<String> texts = new ArrayList<>();
        UiAutomation automation = InstrumentationRegistry.getInstrumentation().getUiAutomation();
        AccessibilityNodeInfo root = automation.getRootInActiveWindow();
        if (root != null) {
            traverseAccessibilityNode(root, texts);
        }
        return texts;
    }

    private void traverseAccessibilityNode(AccessibilityNodeInfo node, List<String> texts) {
        CharSequence t = node.getText();
        if (t != null && t.length() > 0) {
            texts.add(t.toString());
        }
        CharSequence desc = node.getContentDescription();
        if (desc != null && desc.length() > 0) {
            texts.add("[desc] " + desc);
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                traverseAccessibilityNode(child, texts);
            }
        }
    }

    public List<String> getVisibleQuoteTexts() {
        final List<String> texts = new ArrayList<>();
        onView(isRoot()).perform(new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isRoot();
            }

            @Override
            public String getDescription() {
                return "collect visible TextView texts";
            }

            @Override
            public void perform(UiController uiController, View view) {
                uiController.loopMainThreadForAtLeast(50);
                for (View child : TreeIterables.breadthFirstViewTraversal(view)) {
                    if (child instanceof TextView && child.isShown()) {
                        CharSequence cs = ((TextView) child).getText();
                        if (cs != null && cs.length() > MIN_QUOTE_LENGTH) {
                            texts.add(cs.toString());
                        }
                    }
                }
            }
        });
        return texts;
    }

    public void pressBack() {
        Espresso.pressBack();
    }

    public void swipeLeft() {
        onView(isRoot()).perform(ViewActions.swipeLeft());
    }

    public void swipeRight() {
        onView(isRoot()).perform(ViewActions.swipeRight());
    }

    private static Matcher<View> allOf(Matcher<View> a, Matcher<View> b) {
        return org.hamcrest.Matchers.allOf(a, b);
    }

    private static Matcher<View> allOf(Matcher<View> a, Matcher<View> b, Matcher<View> c) {
        return org.hamcrest.Matchers.allOf(a, b, c);
    }
}
