package ru.edu.qamid.pages;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.anyOf;

import static ru.edu.qamid.pages.MainScreen.waitForView;

import android.view.View;
import android.widget.TextView;

import androidx.test.espresso.PerformException;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;

import org.hamcrest.Matcher;

import java.util.ArrayList;
import java.util.List;

import ru.edu.qamid.R;

public class NewsScreen {

    private final int allNewsId = R.id.all_news_text_view;
    private final int sortButtonId = R.id.news_sort_button;
    private final int editButtonId = R.id.news_edit_button;
    private final int filterButtonId = R.id.news_filter_button;
    private final int addNewsId = R.id.add_news_image_view;

    private final int categoryFieldId = R.id.news_category_auto_complete;
    private final int titleFieldId = R.id.news_title_edit_text;
    private final int dateFieldId = R.id.news_publish_date_edit_text;
    private final int timeFieldId = R.id.news_publish_time_edit_text;
    private final int descriptionFieldId = R.id.news_description_edit_text;
    private final int saveButtonId = R.id.news_save_button;
    private final int cancelButtonId = R.id.news_cancel_button;

    private final int filterCategoryId = R.id.filter_news_category_auto_complete;
    private final int filterDateStartId = R.id.filter_news_date_start_edit_text;
    private final int filterDateEndId = R.id.filter_news_date_end_edit_text;
    private final int filterApplyButtonId = R.id.filter_news_apply_button;
    private final int filterCancelButtonId = R.id.filter_news_cancel_button;

    private final int newsItemDateId = R.id.news_item_date_text_view;
    private final int newsItemTitleId = R.id.news_item_title_text_view;
    private final int panelPubDateId = R.id.news_item_publication_date_text_view;

    public void openNewsList() {
        onView(isRoot()).perform(waitForView(
                allOf(withId(allNewsId), isDisplayed()), 15000));
        onView(withId(allNewsId)).perform(click());
        onView(isRoot()).perform(waitForView(
                allOf(withId(sortButtonId), isDisplayed()), 15000));
    }

    public void tapSortButton() {
        onView(withId(sortButtonId)).perform(click());
    }

    public void openControlPanel() {
        onView(isRoot()).perform(waitForView(
                allOf(withId(editButtonId), isDisplayed()), 15000));
        try {
            onView(withId(editButtonId)).perform(click());
        } catch (Exception e) {
            throw new AssertionError("EDIT BUTTON not clickable", e);
        }
        assertControlPanelOpen();
    }

    public void assertControlPanelOpen() {
        try {
            onView(isRoot()).perform(waitForView(
                    allOf(withId(addNewsId), isDisplayed()), 15000));
        } catch (PerformException e) {
            throw new AssertionError("CONTROL PANEL not open", e);
        }
    }

    public void openCreateForm() {
        try {
            onView(withId(addNewsId)).perform(click());
        } catch (Exception e) {
            throw new AssertionError("ADD NEWS button not clickable", e);
        }
        assertNewsFormOpen();
    }

    public void assertNewsFormOpen() {
        try {
            onView(isRoot()).perform(waitForView(
                    allOf(withId(saveButtonId), isDisplayed()), 15000));
        } catch (PerformException e) {
            throw new AssertionError("NEWS FORM not open", e);
        }
    }

    public void assertFormClosed() {
        try {
            onView(isRoot()).perform(waitForView(
                    allOf(withId(saveButtonId), isDisplayed()), 2000));
            throw new AssertionError("FORM still open after cancel: SAVE is visible");
        } catch (PerformException e) {
        }
    }

    public void fillNewsForm(String category, String title, String date,
                             String time, String description) {
        if (category != null) {
            onView(withId(categoryFieldId)).perform(replaceText(category));
        }
        if (title != null) {
            onView(withId(titleFieldId)).perform(replaceText(title));
        }
        if (date != null) {
            onView(withId(dateFieldId)).perform(replaceText(date));
        }
        if (time != null) {
            onView(withId(timeFieldId)).perform(replaceText(time));
        }
        if (description != null) {
            onView(withId(descriptionFieldId)).perform(replaceText(description));
        }
        closeSoftKeyboard();
    }

    public void clearCategory() {
        onView(withId(categoryFieldId)).perform(clearText());
        closeSoftKeyboard();
    }

    public void clearTitle() {
        onView(withId(titleFieldId)).perform(clearText());
        closeSoftKeyboard();
    }

    public void clearDate() {
        onView(withId(dateFieldId)).perform(clearText());
        closeSoftKeyboard();
    }

    public void clearTime() {
        onView(withId(timeFieldId)).perform(clearText());
        closeSoftKeyboard();
    }

    public void clearDescription() {
        onView(withId(descriptionFieldId)).perform(clearText());
        closeSoftKeyboard();
    }

    public void tapSaveButton() {
        try {
            onView(withId(saveButtonId)).perform(click());
        } catch (Exception e) {
            throw new AssertionError("SAVE button not clickable", e);
        }
    }

    public void tapCancelButton() {
        try {
            onView(withId(cancelButtonId)).perform(click());
        } catch (Exception e) {
            throw new AssertionError("CANCEL button not clickable", e);
        }
    }

    public void confirmCancelDialog() {
        try {
            onView(withId(android.R.id.button1)).perform(click());
        } catch (Exception e) {
            throw new AssertionError("OK button in cancel dialog not clickable", e);
        }
    }

    public void openFilter() {
        onView(isRoot()).perform(waitForView(
                allOf(withId(filterButtonId), isDisplayed()), 15000));
        try {
            onView(withId(filterButtonId)).perform(click());
        } catch (Exception e) {
            throw new AssertionError("FILTER BUTTON not clickable", e);
        }
        assertFilterOpen();
    }

    public void assertFilterOpen() {
        try {
            onView(isRoot()).perform(waitForView(
                    allOf(withId(filterApplyButtonId), isDisplayed()), 15000));
        } catch (PerformException e) {
            throw new AssertionError("FILTER SCREEN not open", e);
        }
    }

    public void setFilterCategory(String category) {
        onView(withId(filterCategoryId)).perform(replaceText(category));
        closeSoftKeyboard();
    }

    public void clearFilterCategory() {
        onView(withId(filterCategoryId)).perform(clearText());
        closeSoftKeyboard();
    }

    public void setFilterDateRange(String start, String end) {
        if (start != null) {
            onView(withId(filterDateStartId)).perform(replaceText(start));
        }
        if (end != null) {
            onView(withId(filterDateEndId)).perform(replaceText(end));
        }
        closeSoftKeyboard();
    }

    public void clearFilterDates() {
        onView(withId(filterDateStartId)).perform(clearText());
        onView(withId(filterDateEndId)).perform(clearText());
        closeSoftKeyboard();
    }

    public void applyFilter() {
        try {
            onView(withId(filterApplyButtonId)).perform(click());
        } catch (Exception e) {
            throw new AssertionError("FILTER button not clickable", e);
        }
        assertFilterClosed();
    }

    public void assertFilterClosed() {
        try {
            onView(isRoot()).perform(waitForView(
                    allOf(anyOf(withId(addNewsId), withId(sortButtonId)),
                            isDisplayed()), 15000));
        } catch (PerformException e) {
            throw new AssertionError("FILTER screen still open after apply", e);
        }
    }

    public void cancelFilter() {
        try {
            onView(withId(filterCancelButtonId)).perform(click());
        } catch (Exception e) {
            throw new AssertionError("CANCEL button not clickable", e);
        }
        assertFilterClosed();
    }

    public List<String> getVisibleDates() {
        return collectTexts(newsItemDateId);
    }

    public List<String> getVisibleTitles() {
        return collectTexts(newsItemTitleId);
    }

    public List<String> getVisiblePublicationDates() {
        List<String> panelDates = collectTexts(panelPubDateId);
        if (panelDates.isEmpty()) {
            return collectTexts(newsItemDateId);
        }
        return panelDates;
    }

    private List<String> collectTexts(final int viewId) {
        final List<String> result = new ArrayList<>();
        onView(isRoot()).perform(new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isRoot();
            }

            @Override
            public String getDescription() {
                return "collect texts of views with id " + viewId;
            }

            @Override
            public void perform(UiController uiController, View view) {
                uiController.loopMainThreadUntilIdle();
                for (View child : androidx.test.espresso.util.TreeIterables
                        .breadthFirstViewTraversal(view)) {
                    if (child instanceof TextView && child.getId() == viewId) {
                        result.add(((TextView) child).getText().toString());
                    }
                }
            }
        });
        return result;
    }
}
