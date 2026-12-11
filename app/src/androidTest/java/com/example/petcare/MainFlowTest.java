package com.example.petcare;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

import android.content.Context;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/**
 * Сквозные тесты основных сценариев PetCare.
 * Тесты используют базу приложения на эмуляторе, поэтому создают события
 * с уникальным префиксом и после выполнения удаляют только их.
 */
@RunWith(AndroidJUnit4.class)
public class MainFlowTest {

    private static final String TEST_PREFIX = "UI-тест ";

    private interface Check {
        void run();
    }

    /** Повторяет проверку до 5 секунд: данные грузятся в фоновом потоке. */
    private static void eventually(Check check) {
        long deadline = System.currentTimeMillis() + 5000L;

        while (true) {
            try {
                check.run();
                return;
            } catch (Throwable error) {
                if (System.currentTimeMillis() > deadline) {
                    throw error;
                }

                try {
                    Thread.sleep(200L);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new AssertionError(interrupted);
                }
            }
        }
    }

    /**
     * Запись должна пропасть с экрана. Если журнал стал пустым, RecyclerView
     * скрывается (GONE), и старые карточки могут оставаться в иерархии
     * невидимыми, поэтому допускается и отсутствие, и невидимость.
     */
    private static void assertNotVisible(String text) {
        try {
            onView(withText(text)).check(doesNotExist());
        } catch (Throwable absentCheckFailed) {
            onView(withText(text)).check(matches(not(isDisplayed())));
        }
    }

    @After
    public void deleteTestEvents() {
        Context context = ApplicationProvider.getApplicationContext();
        PetEventDao dao = PetCareDatabase.getInstance(context).petEventDao();

        List<PetEventEntity> events = dao.getAll();

        for (PetEventEntity event : events) {
            if (event.title != null && event.title.startsWith(TEST_PREFIX)) {
                dao.deleteById(event.id);
            }
        }
    }

    private void selectCategory(String category) {
        onView(withId(R.id.spinnerEventType)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is(category)))
                .perform(click());
    }

    @Test
    public void mainScreen_showsMainElements() {
        try (ActivityScenario<MainActivity> scenario =
                     ActivityScenario.launch(MainActivity.class)) {

            onView(withId(R.id.textPetName)).check(matches(isDisplayed()));
            onView(withId(R.id.buttonOpenProfile)).check(matches(isDisplayed()));
            onView(withId(R.id.textTodayCount)).perform(scrollTo())
                    .check(matches(isDisplayed()));
            onView(withId(R.id.buttonQuickAddEvent)).perform(scrollTo())
                    .check(matches(isDisplayed()));
            onView(withId(R.id.buttonOpenEvents)).perform(scrollTo())
                    .check(matches(isDisplayed()));
        }
    }

    @Test
    public void mainScreen_openJournal() {
        try (ActivityScenario<MainActivity> scenario =
                     ActivityScenario.launch(MainActivity.class)) {

            onView(withId(R.id.buttonOpenEvents)).perform(scrollTo(), click());

            onView(withId(R.id.buttonAddEvent)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void mainScreen_quickAddOpensEmptyForm() {
        try (ActivityScenario<MainActivity> scenario =
                     ActivityScenario.launch(MainActivity.class)) {

            onView(withId(R.id.buttonQuickAddEvent)).perform(scrollTo(), click());

            onView(withId(R.id.editEventTitle)).check(matches(isDisplayed()));
            onView(withId(R.id.buttonSaveEvent)).check(matches(withText("Сохранить")));
        }
    }

    @Test
    public void addForm_emptyTitle_showsError() {
        try (ActivityScenario<MainActivity> scenario =
                     ActivityScenario.launch(MainActivity.class)) {

            onView(withId(R.id.buttonQuickAddEvent)).perform(scrollTo(), click());

            selectCategory("Кормление");

            onView(withId(R.id.buttonSaveEvent)).perform(scrollTo(), click());

            onView(withId(R.id.editEventTitle))
                    .check(matches(hasErrorText("Введите название события")));
        }
    }

    @Test
    public void journal_addViewAndDeleteEvent() {
        String title = TEST_PREFIX + System.currentTimeMillis();

        try (ActivityScenario<MainActivity> scenario =
                     ActivityScenario.launch(MainActivity.class)) {

            // Журнал -> форма добавления
            onView(withId(R.id.buttonOpenEvents)).perform(scrollTo(), click());
            onView(withId(R.id.buttonAddEvent)).perform(click());

            selectCategory("Кормление");

            onView(withId(R.id.editEventTitle))
                    .perform(replaceText(title), closeSoftKeyboard());

            onView(withId(R.id.buttonSaveEvent)).perform(scrollTo(), click());

            // Событие появилось в журнале
            eventually(() ->
                    onView(withText(title)).check(matches(isDisplayed())));

            // Подробности
            onView(withText(title)).perform(click());
            onView(withId(R.id.textDetailsTitle)).check(matches(withText(title)));

            // Отмена удаления оставляет запись
            onView(withId(R.id.buttonDetailsDelete)).perform(scrollTo(), click());
            onView(withText("Отмена")).inRoot(isDialog()).perform(click());
            onView(withId(R.id.textDetailsTitle)).check(matches(withText(title)));

            // Подтверждённое удаление
            onView(withId(R.id.buttonDetailsDelete)).perform(scrollTo(), click());
            onView(withText("Удалить")).inRoot(isDialog()).perform(click());

            // Возврат в журнал: записи больше нет
            eventually(() -> assertNotVisible(title));
        }
    }
}