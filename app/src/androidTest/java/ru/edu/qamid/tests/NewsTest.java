package ru.edu.qamid.tests;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.test.core.app.ActivityScenario;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import ru.edu.qamid.pages.MainScreen;
import ru.edu.qamid.pages.NewsScreen;
import ru.edu.qamid.ui.AppActivity;

public class NewsTest {

    private final MainScreen mainScreen = new MainScreen();
    private final NewsScreen newsScreen = new NewsScreen();

    @Before
    public void setUp() {
        ActivityScenario.launch(AppActivity.class);

        if (!mainScreen.waitAppReady()) {
            mainScreen.tapLogin("login2");
            mainScreen.tapPassword("password2");
            mainScreen.tapEnterButton();
        }

        newsScreen.openNewsList();
    }

    private long dateValue(String date) {
        String[] p = date.split("\\.");
        return Long.parseLong(p[2] + p[1] + p[0]);
    }

    @Test
    public void testNewsSortedNewestFirst() {
        List<String> dates = newsScreen.getVisibleDates();
        assertTrue("No visible news cards", dates.size() > 1);
        for (int i = 1; i < dates.size(); i++) {
            assertTrue("Order is not newest-first: " + dates,
                    dateValue(dates.get(i - 1)) >= dateValue(dates.get(i)));
        }
    }

    @Test
    public void testNewsSortToggleReverses() {
        List<String> before = newsScreen.getVisibleDates();
        assertTrue("No visible news cards", before.size() > 1);

        newsScreen.tapSortButton();

        List<String> after = newsScreen.getVisibleDates();
        assertTrue("No visible news cards after sort", after.size() > 1);
        for (int i = 1; i < after.size(); i++) {
            assertTrue("Order is not oldest-first after sort: " + after,
                    dateValue(after.get(i - 1)) <= dateValue(after.get(i)));
        }
    }

    @Test
    public void testSaveEmptyForm() {
        newsScreen.openControlPanel();
        newsScreen.openCreateForm();
        newsScreen.clearCategory();
        newsScreen.clearTitle();
        newsScreen.clearDate();
        newsScreen.clearTime();
        newsScreen.clearDescription();
        newsScreen.tapSaveButton();
        newsScreen.assertNewsFormOpen();
    }

    @Test
    public void testEditEmptyTitle() {
        newsScreen.openControlPanel();
        newsScreen.openCreateForm();
        newsScreen.clearTitle();
        newsScreen.tapSaveButton();
        newsScreen.assertNewsFormOpen();
    }

    @Test
    public void testCancelCreation() {
        newsScreen.openControlPanel();
        newsScreen.openCreateForm();
        newsScreen.tapCancelButton();
        newsScreen.confirmCancelDialog();
        newsScreen.assertFormClosed();
    }

    @Test
    public void testCreateNewsNoCategory() {
        newsScreen.openControlPanel();
        newsScreen.openCreateForm();
        newsScreen.clearCategory();
        newsScreen.tapSaveButton();
        newsScreen.assertNewsFormOpen();
    }

    @Test
    public void testCreateNewsNoDate() {
        newsScreen.openControlPanel();
        newsScreen.openCreateForm();
        newsScreen.clearDate();
        newsScreen.clearTime();
        newsScreen.tapSaveButton();
        newsScreen.assertNewsFormOpen();
    }

    @Test
    public void testFilterByCategory() {
        newsScreen.openControlPanel();
        List<String> before = newsScreen.getVisiblePublicationDates();

        newsScreen.openFilter();
        newsScreen.setFilterCategory("Объявление");
        newsScreen.applyFilter();

        List<String> after = newsScreen.getVisiblePublicationDates();
        assertTrue("Filtered list has more items than full list",
                after.size() <= before.size());
    }

    @Test
    public void testFilterByDatePeriod() {
        newsScreen.openControlPanel();

        newsScreen.openFilter();
        newsScreen.setFilterDateRange("01.12.2026", "31.12.2026");
        newsScreen.applyFilter();

        List<String> dates = newsScreen.getVisiblePublicationDates();
        assertTrue("Filtered list is empty for period 01.12.2026-31.12.2026",
                dates.size() > 0);
        long start = dateValue("01.12.2026");
        long end = dateValue("31.12.2026");
        for (String d : dates) {
            long v = dateValue(d);
            assertTrue("News date " + d + " is outside filter period",
                    v >= start && v <= end);
        }
    }

    @Test
    public void testFilterStartAfterEnd() {
        newsScreen.openControlPanel();

        newsScreen.openFilter();
        newsScreen.setFilterDateRange("31.12.2026", "01.12.2026");
        newsScreen.applyFilter();

        List<String> dates = newsScreen.getVisiblePublicationDates();
        assertFalse("Start-after-end filter shows news outside period: " + dates,
                dates.size() > 0);
    }

    @Test
    public void testFilterEmptyShowsAll() {
        newsScreen.openControlPanel();
        List<String> before = newsScreen.getVisiblePublicationDates();
        assertTrue("No news on control panel before filter", before.size() > 0);

        newsScreen.openFilter();
        newsScreen.applyFilter();

        List<String> after = newsScreen.getVisiblePublicationDates();
        assertTrue("Empty filter shows no news", after.size() > 0);
    }

    @Test
    public void testFilterCancel() {
        newsScreen.openControlPanel();

        newsScreen.openFilter();
        newsScreen.setFilterDateRange("01.12.2026", "31.12.2026");
        newsScreen.cancelFilter();

        List<String> dates = newsScreen.getVisiblePublicationDates();
        assertTrue("News list disappeared after filter cancel", dates.size() > 0);
    }
}
