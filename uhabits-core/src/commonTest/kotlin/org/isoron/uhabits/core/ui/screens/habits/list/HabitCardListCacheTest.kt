/*
 * Copyright (C) 2016-2025 Álinson Santos Xavier <git@axavier.org>
 *
 * This file is part of Loop Habit Tracker.
 *
 * Loop Habit Tracker is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by the
 * Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 *
 * Loop Habit Tracker is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for
 * more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.isoron.uhabits.core.ui.screens.habits.list

import dev.mokkery.mock
import dev.mokkery.resetCalls
import dev.mokkery.verify
import dev.mokkery.verifyNoMoreCalls
import org.isoron.platform.time.LocalDate
import org.isoron.uhabits.core.BaseUnitTest
import org.isoron.uhabits.core.commands.CreateRepetitionCommand
import org.isoron.uhabits.core.commands.DeleteHabitsCommand
import org.isoron.uhabits.core.models.Entry
import org.isoron.uhabits.core.preferences.MemoryStorage
import org.isoron.uhabits.core.preferences.Preferences
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HabitCardListCacheTest : BaseUnitTest() {
    private lateinit var cache: HabitCardListCache
    private lateinit var listener: HabitCardListCache.Listener
    private lateinit var preferences: Preferences
    var today = LocalDate(2015, 1, 25)

    @BeforeTest
    override fun setUp() {
        super.setUp()
        habitList.removeAll()
        for (i in 0..9) {
            if (i == 3) habitList.add(fixtures.createLongHabit()) else habitList.add(fixtures.createShortHabit())
        }
        preferences = Preferences(MemoryStorage())
        cache = HabitCardListCache(habitList, commandRunner, taskRunner, mock(), preferences)
        cache.setCheckmarkCount(10)
        cache.refreshAllHabits()
        cache.onAttached()
        listener = mock()
        cache.setListener(listener)
    }

    fun tearDown() {
        cache.onDetached()
    }

    @Test
    fun testCommandListener_all() {
        assertEquals(10, cache.habitCount)
        val h = habitList.getByPosition(0)
        commandRunner.run(
            DeleteHabitsCommand(habitList, listOf(h))
        )
        verify { listener.onItemRemoved(0) }
        verify { listener.onRefreshFinished() }
        assertEquals(9, cache.habitCount)
    }

    @Test
    fun testCommandListener_single() {
        val h2 = habitList.getByPosition(2)
        commandRunner.run(CreateRepetitionCommand(habitList, h2, today, Entry.NO, ""))
        verify { listener.onItemChanged(2) }
        verify { listener.onRefreshFinished() }
        verifyNoMoreCalls(listener)
    }

    @Test
    fun testGet() {
        assertEquals(10, cache.habitCount)
        val h = habitList.getByPosition(3)
        val score = h.scores[today].value
        assertEquals(h, cache.getHabitByPosition(3))
        assertEquals(score, cache.getScore(h.id!!))
        val actualCheckmarks = cache.getCheckmarks(h.id!!)

        val expectedCheckmarks = h
            .computedEntries
            .getByInterval(today.minus(9), today)
            .map { it.value }.toIntArray()
        assertContentEquals(expectedCheckmarks, actualCheckmarks)
        assertTrue(cache.getCurrentStreak(h.id!!) > 0)

        val summary = cache.getCompletionSummary()
        assertEquals(10, summary.completed)
        assertEquals(10, summary.total)
        val perfectStreak = cache.getPerfectStreakSummary()
        assertTrue(perfectStreak.todayComplete)
        assertEquals(7, perfectStreak.lastSevenDays.size)
    }

    @Test
    fun testPerfectStreakCountsManualAndAutomaticEntriesButNotSkips() {
        habitList.removeAll()
        val manual = fixtures.createEmptyHabit()
        val automatic = fixtures.createEmptyHabit()
        habitList.add(manual)
        habitList.add(automatic)
        manual.computedEntries.add(Entry(today, Entry.YES_MANUAL))
        automatic.computedEntries.add(Entry(today, Entry.YES_AUTO))

        cache.refreshAllHabits()
        assertTrue(cache.getPerfectStreakSummary().todayComplete)
        assertEquals(1, cache.getPerfectStreakSummary().currentStreak)

        automatic.computedEntries.add(Entry(today, Entry.SKIP))
        cache.refreshAllHabits()
        assertFalse(cache.getPerfectStreakSummary().todayComplete)
        assertEquals(1, cache.getCompletionSummary().completed)

        preferences.skipsCountTowardsPerfectStreak = true
        cache.refreshAllHabits()
        assertTrue(cache.getPerfectStreakSummary().todayComplete)
        assertEquals(1, cache.getPerfectStreakSummary().currentStreak)
        assertEquals(1, cache.getCompletionSummary().completed)
        val progress = StreakProgress.build(habitList, preferences.firstWeekday, true)
        assertEquals(progress.current?.length, cache.getPerfectStreakSummary().currentStreak)

        preferences.skipsCountTowardsPerfectStreak = false
        cache.refreshAllHabits()
        assertFalse(cache.getPerfectStreakSummary().todayComplete)
    }

    @Test
    fun testRemoval() {
        removeHabitAt(0)
        removeHabitAt(3)
        cache.refreshAllHabits()
        verify { listener.onItemRemoved(0) }
        verify { listener.onItemRemoved(3) }
        verify { listener.onRefreshFinished() }
        assertEquals(8, cache.habitCount)
    }

    @Test
    fun perfectStreakExclusionKeepsCompletionTotalsAndDetailInAgreement() {
        habitList.removeAll()
        val included = fixtures.createEmptyHabit()
        val excluded = fixtures.createEmptyHabit().apply { includeInPerfectStreak = false }
        habitList.add(included)
        habitList.add(excluded)
        included.computedEntries.add(Entry(today, Entry.YES_MANUAL))
        excluded.computedEntries.add(Entry(today, Entry.NO))
        cache.refreshAllHabits()
        assertTrue(cache.getPerfectStreakSummary().todayComplete)
        assertEquals(1, cache.getCompletionSummary().completed)
        assertEquals(2, cache.getCompletionSummary().total)
        assertEquals(
            StreakProgress.build(habitList, preferences.firstWeekday).current?.length,
            cache.getPerfectStreakSummary().currentStreak
        )
        included.includeInPerfectStreak = false
        cache.refreshAllHabits()
        assertFalse(cache.getPerfectStreakSummary().todayComplete)
        assertEquals(0, cache.getPerfectStreakSummary().currentStreak)
    }

    @Test
    fun testRefreshWithNoChanges() {
        cache.refreshAllHabits()
        verify { listener.onRefreshFinished() }
        verifyNoMoreCalls(listener)
    }

    @Test
    fun testReorder_onCache() {
        val h2 = cache.getHabitByPosition(2)
        val h3 = cache.getHabitByPosition(3)
        val h7 = cache.getHabitByPosition(7)
        cache.reorder(2, 7)
        assertEquals(h3, cache.getHabitByPosition(2))
        assertEquals(h2, cache.getHabitByPosition(7))
        assertEquals(h7, cache.getHabitByPosition(6))
        verify { listener.onItemMoved(2, 7) }
        verifyNoMoreCalls(listener)
    }

    @Test
    fun testReorder_onList() {
        val h2 = habitList.getByPosition(2)
        val h3 = habitList.getByPosition(3)
        val h7 = habitList.getByPosition(7)
        assertEquals(h2, cache.getHabitByPosition(2))
        assertEquals(h7, cache.getHabitByPosition(7))
        resetCalls(listener)
        habitList.reorder(h2, h7)
        cache.refreshAllHabits()
        assertEquals(h3, cache.getHabitByPosition(2))
        assertEquals(h2, cache.getHabitByPosition(7))
        assertEquals(h7, cache.getHabitByPosition(6))
        verify { listener.onItemMoved(3, 2) }
        verify { listener.onItemMoved(4, 3) }
        verify { listener.onItemMoved(5, 4) }
        verify { listener.onItemMoved(6, 5) }
        verify { listener.onItemMoved(7, 6) }
        verify { listener.onRefreshFinished() }
        verifyNoMoreCalls(listener)
    }

    private fun removeHabitAt(position: Int) {
        val h = habitList.getByPosition(position)
        habitList.remove(h)
    }
}
