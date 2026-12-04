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

package org.isoron.uhabits

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.preference.PreferenceManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.isoron.platform.time.computeToday
import org.isoron.platform.time.setToday
import org.isoron.uhabits.core.database.UnsupportedDatabaseVersionException
import org.isoron.uhabits.core.models.TestProfile
import org.isoron.uhabits.core.reminders.ReminderScheduler
import org.isoron.uhabits.core.ui.NotificationTray
import org.isoron.uhabits.inject.HabitsApplicationComponent
import org.isoron.uhabits.inject.create
import org.isoron.uhabits.notifications.HabitCheckInManager
import org.isoron.uhabits.utils.DatabaseUtils
import org.isoron.uhabits.utils.DeveloperProfile
import org.isoron.uhabits.widgets.WidgetUpdater
import java.io.File

// Start the database and shared services used by Flow
class HabitsApplication : Application() {

    private lateinit var context: Context
    private lateinit var widgetUpdater: WidgetUpdater
    private lateinit var reminderScheduler: ReminderScheduler
    private lateinit var notificationTray: NotificationTray
    lateinit var checkInManager: HabitCheckInManager
        private set
    private val profileScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        context = this

        if (isTestMode() && !DeveloperProfile.isEnabled(this)) {
            val db = DatabaseUtils.getDatabaseFile(context)
            if (db.exists()) db.delete()
        }

        initializeProfile()
    }

    private fun initializeProfile() {
        try {
            DatabaseUtils.initializeDatabase(context)
        } catch (e: UnsupportedDatabaseVersionException) {
            val db = DatabaseUtils.getDatabaseFile(context)
            db.renameTo(File(db.absolutePath + ".invalid"))
            DatabaseUtils.initializeDatabase(context)
        }

        val db = DatabaseUtils.getDatabaseFile(this)
        HabitsApplication.component = HabitsApplicationComponent::class.create(
            appContext = context,
            dbFile = db
        )

        val prefs = component.preferences
        prefs.lastAppVersion = BuildConfig.VERSION_CODE

        // Set the tracking date before rebuilding any derived habit data
        setToday(computeToday(component.preferences.midnightDelayHours, 0))

        val habitList = component.habitList
        if (DeveloperProfile.isEnabled(this)) TestProfile.populate(component.modelFactory, habitList)
        for (h in habitList) h.recompute()

        widgetUpdater = component.widgetUpdater.apply {
            if (!DeveloperProfile.isEnabled(this@HabitsApplication)) {
                startListening()
                scheduleStartDayWidgetUpdate()
            }
        }

        reminderScheduler = component.reminderScheduler
        if (!DeveloperProfile.isEnabled(this)) reminderScheduler.startListening()

        notificationTray = component.notificationTray
        if (!DeveloperProfile.isEnabled(this)) notificationTray.startListening()

        // Daily check ins listen to the same completed commands as widgets and reminders
        checkInManager = HabitCheckInManager(this, habitList, component.commandRunner)
        checkInManager.start()

        val taskRunner = component.taskRunner
        taskRunner.execute {
            if (!DeveloperProfile.isEnabled(this)) reminderScheduler.scheduleAll()
            widgetUpdater.updateWidgets()
        }
    }

    fun switchTestProfile(activity: Activity, enabled: Boolean, onFinished: () -> Unit) {
        profileScope.launch {
            component.taskRunner.await()
            reminderScheduler.stopListening()
            widgetUpdater.stopListening()
            notificationTray.stopListening()
            checkInManager.stop()
            PreferenceManager.getDefaultSharedPreferences(this@HabitsApplication)
                .edit().putBoolean(DeveloperProfile.KEY, enabled).commit()
            DatabaseUtils.closeDatabase()
            initializeProfile()
            onFinished()
            val intent = packageManager.getLaunchIntentForPackage(packageName)!!
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            activity.startActivity(intent)
        }
    }

    override fun onTerminate() {
        reminderScheduler.stopListening()
        widgetUpdater.stopListening()
        notificationTray.stopListening()
        checkInManager.stop()
        super.onTerminate()
    }

    val component: HabitsApplicationComponent
        get() = HabitsApplication.component

    companion object {
        lateinit var component: HabitsApplicationComponent

        fun isTestMode(): Boolean {
            return try {
                Class.forName("org.isoron.uhabits.BaseAndroidTest")
                true
            } catch (e: ClassNotFoundException) {
                false
            }
        }
    }
}
