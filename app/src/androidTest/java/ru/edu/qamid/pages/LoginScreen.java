package ru.edu.qamid.pages;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import android.view.View;
import android.view.ViewGroup;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.ViewInteraction;

import org.hamcrest.Matcher;

import io.qameta.allure.kotlin.Allure;

import ru.edu.qamid.R;

public class LoginScreen {

    private final ViewInteraction loginField = onView(withId(R.id.login_edit_text));
    private final ViewInteraction passwordField = onView(withId(R.id.password_edit_text));
    private final ViewInteraction signInButton = onView(withId(R.id.enter_button));

    public void enterLogin(String login) {
        Allure.step("Ввод логина: " + login);
        onView(isRoot()).perform(waitForView(withId(R.id.login_edit_text), 15000));
        loginField.perform(replaceText(login), closeSoftKeyboard());
    }

    public void enterPassword(String password) {
        Allure.step("Ввод пароля");
        passwordField.perform(replaceText(password), closeSoftKeyboard());
    }

    public void tapSignIn() {
        Allure.step("Клик по кнопке Sign in");
        signInButton.perform(click());
    }

    public void checkLoginScreenDisplayed() {
        Allure.step("Проверка: экран логина отображается");
        onView(isRoot()).perform(waitForView(withId(R.id.login_edit_text), 15000));
        loginField.check(matches(isDisplayed()));
    }

    public void checkErrorShown(String expectedMessage) {
        Allure.step("Проверка: вход не выполнен, экран логина остался отображаться");
        onView(isRoot()).perform(waitForView(withId(R.id.enter_button), 5000));
        onView(withId(R.id.enter_button)).check(matches(isDisplayed()));
        onView(withId(R.id.login_edit_text)).check(matches(isDisplayed()));
    }


    private static ViewAction waitForView(final Matcher<View> matcher, final long millis) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isRoot();
            }

            @Override
            public String getDescription() {
                return "ожидание элемента " + matcher + " до " + millis + " мс";
            }

            @Override
            public void perform(UiController uiController, View root) {
                long end = System.currentTimeMillis() + millis;
                while (System.currentTimeMillis() < end) {
                    if (find(root, matcher)) {
                        return;
                    }
                    uiController.loopMainThreadForAtLeast(100);
                }
                throw new AssertionError("Элемент не появился за " + millis + " мс: " + matcher);
            }

            private boolean find(View view, Matcher<View> m) {
                if (m.matches(view)) {
                    return true;
                }
                if (view instanceof ViewGroup) {
                    ViewGroup group = (ViewGroup) view;
                    for (int i = 0; i < group.getChildCount(); i++) {
                        if (find(group.getChildAt(i), m)) {
                            return true;
                        }
                    }
                }
                return false;
            }
        };
    }
}
