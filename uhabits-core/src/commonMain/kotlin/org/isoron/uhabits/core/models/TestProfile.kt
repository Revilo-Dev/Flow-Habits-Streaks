package org.isoron.uhabits.core.models

import org.isoron.platform.time.getToday

object TestProfile {
    fun populate(factory: ModelFactory, habits: HabitList) {
        if (habits.any()) return
        val names = listOf(
            "Morning walk", "Read a book", "Meditate", "Drink water", "Stretch",
            "Practice guitar", "Write a journal", "Learn a language", "Exercise", "Eat vegetables",
            "Sleep on time", "Limit screen time", "Take vitamins", "Plan tomorrow", "A long habit name for testing"
        )
        val today = getToday()
        names.forEachIndexed { index, name ->
            val habit = factory.buildHabit().apply {
                this.name = name
                color = PaletteColor(index % 20)
                skipsCountTowardsStreaks = index % 3 == 0
                skipsCountTowardsWeeklyStreak = index % 3 == 0
                if (index == 3 || index == 11) {
                    type = HabitType.NUMERICAL
                    targetValue = if (index == 3) 8.0 else 2.0
                    targetType = if (index == 3) NumericalHabitType.AT_LEAST else NumericalHabitType.AT_MOST
                    unit = if (index == 3) "glasses" else "hours"
                }
            }
            habits.add(habit)
            for (offset in 0 until 45 - index * 2) {
                if ((offset + index) % 13 == 0) continue
                val value = when {
                    (offset + index) % 11 == 0 -> Entry.SKIP
                    habit.isNumerical -> if (index == 3) (6 + offset % 5) * 1000 else offset % 4 * 1000
                    offset in 0..4 -> Entry.YES_MANUAL
                    (offset + index) % 7 == 0 -> Entry.NO
                    else -> Entry.YES_MANUAL
                }
                val note = if (offset % 9 == 0) "Test note for $name" else ""
                habit.originalEntries.add(Entry(today.minus(offset), value, note))
            }
            habit.recompute()
        }
    }
}
