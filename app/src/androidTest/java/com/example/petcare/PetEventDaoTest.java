package com.example.petcare;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/**
 * Тесты PetEventDao на базе данных в памяти.
 * Каждый тест получает чистую базу, реальные данные приложения не затрагиваются.
 */
@RunWith(AndroidJUnit4.class)
public class PetEventDaoTest {

    private PetCareDatabase database;
    private PetEventDao dao;

    @Before
    public void createDatabase() {
        Context context = ApplicationProvider.getApplicationContext();

        database = Room.inMemoryDatabaseBuilder(context, PetCareDatabase.class)
                .allowMainThreadQueries()
                .build();

        dao = database.petEventDao();
    }

    @After
    public void closeDatabase() {
        database.close();
    }

    private PetEventEntity event(
            String category,
            String title,
            String description,
            long time
    ) {
        PetEventEntity event = new PetEventEntity();
        event.category = category;
        event.title = title;
        event.description = description;
        event.eventTimeMillis = time;
        return event;
    }

    @Test
    public void insert_returnsId_andGetByIdReturnsSameData() {
        long id = dao.insert(event("Кормление", "Завтрак", "Сухой корм", 1000L));

        assertTrue(id > 0);

        PetEventEntity stored = dao.getById(id);

        assertNotNull(stored);
        assertEquals(id, stored.id);
        assertEquals("Кормление", stored.category);
        assertEquals("Завтрак", stored.title);
        assertEquals("Сухой корм", stored.description);
        assertEquals(1000L, stored.eventTimeMillis);
    }

    @Test
    public void insert_allowsNullDescription() {
        long id = dao.insert(event("Заметка", "Без описания", null, 1000L));

        assertNull(dao.getById(id).description);
    }

    @Test
    public void getById_unknownId_returnsNull() {
        assertNull(dao.getById(9999L));
    }

    @Test
    public void update_changesExistingRecord_withoutCreatingDuplicate() {
        long id = dao.insert(event("Кормление", "20 gram", "wiskas", 1000L));

        PetEventEntity changed = dao.getById(id);
        changed.title = "25 gram";
        changed.description = "новое описание";

        int updatedRows = dao.update(changed);

        assertEquals(1, updatedRows);
        assertEquals(1, dao.getAll().size());
        assertEquals("25 gram", dao.getById(id).title);
        assertEquals("новое описание", dao.getById(id).description);
    }

    @Test
    public void update_unknownId_returnsZero_andDoesNotInsert() {
        PetEventEntity missing = event("Уход", "Нет такой записи", "", 1000L);
        missing.id = 9999L;

        assertEquals(0, dao.update(missing));
        assertTrue(dao.getAll().isEmpty());
    }

    @Test
    public void deleteById_removesOnlySelectedRecord() {
        long first = dao.insert(event("Уход", "Первая", "", 1000L));
        long second = dao.insert(event("Уход", "Вторая", "", 2000L));

        assertEquals(1, dao.deleteById(first));

        assertNull(dao.getById(first));
        assertNotNull(dao.getById(second));
        assertEquals(1, dao.getAll().size());
    }

    @Test
    public void deleteById_unknownId_returnsZero() {
        dao.insert(event("Уход", "Запись", "", 1000L));

        assertEquals(0, dao.deleteById(9999L));
        assertEquals(1, dao.getAll().size());
    }

    @Test
    public void getAll_emptyDatabase_returnsEmptyList() {
        assertTrue(dao.getAll().isEmpty());
    }

    @Test
    public void getAll_sortsByTimeDescending() {
        dao.insert(event("Уход", "Старая", "", 1000L));
        dao.insert(event("Уход", "Новая", "", 3000L));
        dao.insert(event("Уход", "Средняя", "", 2000L));

        List<PetEventEntity> events = dao.getAll();

        assertEquals("Новая", events.get(0).title);
        assertEquals("Средняя", events.get(1).title);
        assertEquals("Старая", events.get(2).title);
    }

    @Test
    public void getAll_sameTime_sortsByIdDescending() {
        dao.insert(event("Уход", "Первая", "", 1000L));
        dao.insert(event("Уход", "Вторая", "", 1000L));

        List<PetEventEntity> events = dao.getAll();

        assertEquals("Вторая", events.get(0).title);
        assertEquals("Первая", events.get(1).title);
    }

    @Test
    public void countBetween_includesStart_excludesEnd() {
        dao.insert(event("Уход", "До периода", "", 999L));
        dao.insert(event("Уход", "Начало периода", "", 1000L));
        dao.insert(event("Уход", "Середина", "", 1500L));
        dao.insert(event("Уход", "Конец периода", "", 2000L));

        assertEquals(2, dao.countBetween(1000L, 2000L));
    }

    @Test
    public void countBetween_noEvents_returnsZero() {
        assertEquals(0, dao.countBetween(0L, Long.MAX_VALUE));
    }

    @Test
    public void getLastAdded_usesIdOrder_notEventDate() {
        dao.insert(event("Уход", "Событие с поздней датой", "", 5000L));
        dao.insert(event("Уход", "Добавлено последним, дата в прошлом", "", 100L));

        PetEventEntity last = dao.getLastAdded();

        assertNotNull(last);
        assertEquals("Добавлено последним, дата в прошлом", last.title);
    }

    @Test
    public void getLastAdded_afterDeletingLast_returnsPrevious() {
        dao.insert(event("Уход", "Первая", "", 1000L));
        long lastId = dao.insert(event("Уход", "Вторая", "", 2000L));

        dao.deleteById(lastId);

        assertEquals("Первая", dao.getLastAdded().title);
    }

    @Test
    public void getLastAdded_emptyDatabase_returnsNull() {
        assertNull(dao.getLastAdded());
    }
}
