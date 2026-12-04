package org.isoron.uhabits.core.models

import org.isoron.platform.time.getToday
import org.isoron.uhabits.core.models.memory.MemoryModelFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TestProfileTest {
    @Test
    fun createsRecentVariedHistoryWithoutDuplicatingOrReplacingHabits() {
        val factory = MemoryModelFactory()
        val habits = factory.buildHabitList()
        TestProfile.populate(factory, habits)
        val originals = habits.map { it.uuid }
        assertEquals(15, originals.size)
        assertEquals(15, originals.toSet().size)
        assertEquals(2, habits.count { it.isNumerical })
        habits.forEach { habit ->
            val entries = habit.originalEntries.getKnown()
            assertTrue(entries.isNotEmpty())
            assertTrue(entries.all { it.date <= getToday() && it.date >= getToday().minus(44) })
            assertTrue(entries.any { it.value == Entry.SKIP })
            assertTrue(entries.any { it.notes.isNotBlank() })
        }
        TestProfile.populate(factory, habits)
        assertEquals(originals, habits.map { it.uuid })
    }
}
