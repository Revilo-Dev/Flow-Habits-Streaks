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
package org.isoron.uhabits.activities.settings

import android.Manifest.permission.POST_NOTIFICATIONS
import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.TimePickerDialog
import android.app.backup.BackupManager
import android.content.Intent
import android.content.SharedPreferences
import android.content.SharedPreferences.OnSharedPreferenceChangeListener
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.Settings
import android.text.format.DateFormat
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.content.ContextCompat.checkSelfPermission
import androidx.core.view.children
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceGroupAdapter
import androidx.preference.SeekBarPreference
import androidx.preference.SwitchPreferenceCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import org.isoron.platform.time.DayOfWeek
import org.isoron.platform.time.JavaLocalDateFormatter
import org.isoron.uhabits.HabitsApplication
import org.isoron.uhabits.R
import org.isoron.uhabits.activities.about.AboutActivity
import org.isoron.uhabits.activities.habits.list.RESULT_BUG_REPORT
import org.isoron.uhabits.activities.habits.list.RESULT_EXPORT_CSV
import org.isoron.uhabits.activities.habits.list.RESULT_EXPORT_DB
import org.isoron.uhabits.activities.habits.list.RESULT_IMPORT_DATA
import org.isoron.uhabits.activities.habits.list.RESULT_REPAIR_DB
import org.isoron.uhabits.core.preferences.Preferences
import org.isoron.uhabits.core.ui.NotificationTray
import org.isoron.uhabits.notifications.AndroidNotificationTray.Companion.createAndroidNotificationChannel
import org.isoron.uhabits.notifications.HabitCheckInManager
import org.isoron.uhabits.notifications.RingtoneManager
import org.isoron.uhabits.utils.DeveloperProfile
import org.isoron.uhabits.utils.FlowAccent
import org.isoron.uhabits.utils.FlowBlurSettings
import org.isoron.uhabits.utils.StyledResources
import org.isoron.uhabits.utils.addFlowScrollFades
import org.isoron.uhabits.utils.applyFlowContentInsets
import org.isoron.uhabits.utils.startActivitySafely
import org.isoron.uhabits.widgets.WidgetUpdater
import java.util.Calendar
import java.util.Locale

class SettingsFragment : PreferenceFragmentCompat(), OnSharedPreferenceChangeListener {
    private var sharedPrefs: SharedPreferences? = null
    private var ringtoneManager: RingtoneManager? = null
    private lateinit var prefs: Preferences
    private var widgetUpdater: WidgetUpdater? = null
    private val requestCheckInPermission = registerForActivityResult(RequestPermission()) { granted ->
        if (granted) showCheckIn() else showCheckInNotificationSettings()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (requestCode) {
            RINGTONE_REQUEST_CODE -> {
                ringtoneManager!!.update(data)
                updateRingtoneDescription()
                return
            }
            PUBLIC_BACKUP_REQUEST_CODE -> {
                val uri = data?.data ?: return
                val flags =
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                requireContext().contentResolver.takePersistableUriPermission(uri, flags)
                sharedPrefs?.edit()?.putString("publicBackupFolder", uri.toString())?.apply()
                updatePublicBackupFolderSummary()
                return
            }
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        addPreferencesFromResource(R.xml.preferences)
        val appContext = requireContext().applicationContext
        if (appContext is HabitsApplication) {
            prefs = appContext.component.preferences
            widgetUpdater = appContext.component.widgetUpdater
        }
        setResultOnPreferenceClick("importData", RESULT_IMPORT_DATA)
        setResultOnPreferenceClick("exportCSV", RESULT_EXPORT_CSV)
        setResultOnPreferenceClick("exportDB", RESULT_EXPORT_DB)
        setResultOnPreferenceClick("repairDB", RESULT_REPAIR_DB)
        setResultOnPreferenceClick("bugReport", RESULT_BUG_REPORT)
        findPreference(DeveloperProfile.KEY).setOnPreferenceChangeListener { preference, value ->
            preference.isEnabled = false
            (requireActivity().application as HabitsApplication).switchTestProfile(requireActivity(), value as Boolean) {
                (preference as SwitchPreferenceCompat).isChecked = value
            }
            false
        }
    }

    override fun onCreatePreferences(bundle: Bundle?, s: String?) {
        // NOP
    }

    private fun setupAppearancePreferences() {
        findPreference(FlowAccent.SYSTEM)?.isVisible = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        for ((key, dark) in listOf(FlowAccent.LIGHT to false, FlowAccent.DARK to true)) {
            val preference = findPreference(key) as ListPreference
            preference.entryValues = Array(preference.entries.size) { it.toString() }
            preference.value = FlowAccent.choice(requireContext(), dark).toString()
            preference.summary = preference.entry
            preference.isVisible = !FlowAccent.usesSystem(requireContext())
            preference.setOnPreferenceChangeListener { _, value ->
                val selected = (value as String).toInt()
                FlowAccent.select(requireContext(), dark, selected)
                preference.summary = preference.entries[selected]
                true
            }
        }
        val opacity = findPreference(FlowBlurSettings.OPACITY) as SeekBarPreference
        opacity.setOnPreferenceChangeListener { _, value ->
            val requested = value as Int
            val step = ((requested + 2) / 5) * 5
            if (step == requested) {
                true
            } else {
                opacity.value = step
                false
            }
        }
    }

    override fun onPause() {
        sharedPrefs!!.unregisterOnSharedPreferenceChangeListener(this)
        super.onPause()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val sr = StyledResources(requireContext())
        view.setBackgroundColor(sr.getColor(R.attr.flowBackgroundColor))
        super.onViewCreated(view, savedInstanceState)
        setupAppearancePreferences()
        view.post {
            val list = listView
            val host = activity ?: return@post
            val container = host.findViewById<CoordinatorLayout>(R.id.container) ?: return@post
            container.addFlowScrollFades(list)
        }
    }

    override fun onCreateRecyclerView(
        inflater: LayoutInflater?,
        parent: ViewGroup?,
        savedInstanceState: Bundle?
    ): RecyclerView? {
        return super.onCreateRecyclerView(inflater, parent, savedInstanceState).also { list ->
            val horizontalPadding = resources.getDimensionPixelSize(R.dimen.flow_body_padding)
            val bottomSpace = resources.getDimensionPixelSize(R.dimen.flow_scroll_edge_fade_size)
            list.setPadding(horizontalPadding, 0, horizontalPadding, bottomSpace)
            list.clipToPadding = false
            list.itemAnimator = null
            list.addItemDecoration(FlowPreferenceCardDecoration(requireContext()))
            list.applyFlowContentInsets(includeBottom = true)
        }
    }

    override fun onPreferenceTreeClick(preference: Preference): Boolean {
        val key = preference.key ?: return false
        when (key) {
            "about" -> {
                startActivity(Intent(requireContext(), AboutActivity::class.java))
                return true
            }
            "reminderSound" -> {
                showRingtonePicker()
                return true
            }
            "reminderCustomize" -> {
                createAndroidNotificationChannel(requireContext())
                val intent = Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                intent.putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().packageName)
                intent.putExtra(Settings.EXTRA_CHANNEL_ID, NotificationTray.REMINDERS_CHANNEL_ID)
                startActivity(intent)
                return true
            }
            "rateApp" -> {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.playStoreURL)))
                activity?.startActivitySafely(intent)
                return true
            }
            "publicBackupFolder" -> {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
                intent.addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                )
                startActivityForResult(intent, PUBLIC_BACKUP_REQUEST_CODE)
                return true
            }
            "nowbarTime" -> {
                val minuteOfDay = sharedPrefs!!.getInt(
                    HabitCheckInManager.KEY_TIME,
                    HabitCheckInManager.DEFAULT_TIME
                )
                TimePickerDialog(
                    requireContext(),
                    { _, hour, minute ->
                        sharedPrefs!!.edit()
                            .putInt(HabitCheckInManager.KEY_TIME, hour * 60 + minute)
                            .apply()
                    },
                    minuteOfDay / 60,
                    minuteOfDay % 60,
                    DateFormat.is24HourFormat(requireContext())
                ).show()
                return true
            }
            "nowbarAppearNow" -> {
                if (Build.VERSION.SDK_INT >= 33 &&
                    checkSelfPermission(requireContext(), POST_NOTIFICATIONS) != PERMISSION_GRANTED
                ) {
                    requestCheckInPermission.launch(POST_NOTIFICATIONS)
                } else {
                    showCheckIn()
                }
                return true
            }
        }
        return super.onPreferenceTreeClick(preference)
    }

    private fun showCheckIn() {
        val context = requireContext()
        val manager = (context.applicationContext as HabitsApplication).checkInManager
        if (!manager.canPost()) {
            showCheckInNotificationSettings()
            return
        }
        when (manager.showNow()) {
            HabitCheckInManager.StartResult.NO_HABITS ->
                Snackbar.make(requireView(), R.string.flow_checkin_no_habits, Snackbar.LENGTH_LONG).show()
            HabitCheckInManager.StartResult.COMPLETED ->
                Snackbar.make(requireView(), R.string.flow_checkin_complete, Snackbar.LENGTH_LONG).show()
            HabitCheckInManager.StartResult.IN_PROGRESS -> {
                val notifications = context.getSystemService(NotificationManager::class.java)
                if (Build.VERSION.SDK_INT >= 36 && !notifications.canPostPromotedNotifications()) {
                    showCheckInNotificationSettings(promoted = true)
                }
            }
            HabitCheckInManager.StartResult.DISABLED -> Unit
        }
    }

    private fun showCheckInNotificationSettings(promoted: Boolean = false) {
        val host = activity ?: return
        val root = view ?: return
        val notificationSettings = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, host.packageName)
        val settings = if (promoted) {
            Intent(Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, host.packageName)
                .takeIf { it.resolveActivity(host.packageManager) != null } ?: notificationSettings
        } else {
            notificationSettings
        }
        val message = if (promoted) R.string.flow_checkin_live_disabled else R.string.flow_checkin_notifications_disabled
        Snackbar.make(root, message, Snackbar.LENGTH_LONG)
            .setAction(R.string.settings) { host.startActivitySafely(settings) }
            .show()
    }

    override fun onResume() {
        super.onResume()
        ringtoneManager = RingtoneManager(requireActivity())
        sharedPrefs = preferenceManager.sharedPreferences
        sharedPrefs!!.registerOnSharedPreferenceChangeListener(this)
        val developerOnly = requireActivity().intent.getBooleanExtra("developerSettings", false)
        (findPreference("devCategory") as PreferenceCategory).isVisible = prefs.isDeveloper
        if (developerOnly) {
            for (index in 0 until preferenceScreen.preferenceCount) {
                val category = preferenceScreen.getPreference(index)
                category.isVisible = category.key == "devCategory"
            }
        }
        updateWeekdayPreference()
        updatePublicBackupFolderSummary()
        updateNowbarPreferences()

        findPreference("reminderSound").isVisible = false
    }

    private fun updateWeekdayPreference() {
        val weekdayPref = findPreference("pref_first_weekday") as ListPreference
        val currentFirstWeekday = prefs.firstWeekday.daysSinceSunday + 1
        val dayNames = JavaLocalDateFormatter(Locale.getDefault()).longWeekdayNames(DayOfWeek.SATURDAY)
        val dayValues = arrayOf("7", "1", "2", "3", "4", "5", "6")
        weekdayPref.entries = dayNames
        weekdayPref.entryValues = dayValues
        weekdayPref.setDefaultValue(currentFirstWeekday.toString())
        weekdayPref.summary = dayNames[currentFirstWeekday % 7]
    }

    override fun onSharedPreferenceChanged(
        sharedPreferences: SharedPreferences,
        key: String?
    ) {
        if (key == "pref_widget_opacity" && widgetUpdater != null) {
            Log.d("SettingsFragment", "updating widgets")
            widgetUpdater!!.updateWidgets()
        }
        if (key == HabitCheckInManager.KEY_ENABLED || key == HabitCheckInManager.KEY_TIME) {
            updateNowbarPreferences()
            (requireContext().applicationContext as HabitsApplication).checkInManager.configure()
        }
        BackupManager.dataChanged(requireContext().packageName)
        updateWeekdayPreference()
        if (FlowAccent.isAccentKey(key)) requireActivity().recreate()
    }

    private fun updateNowbarPreferences() {
        val enabled = sharedPrefs!!.getBoolean(HabitCheckInManager.KEY_ENABLED, false)
        findPreference("nowbarTime")?.isVisible = enabled
        findPreference("nowbarAppearNow")?.isVisible = enabled
        val minuteOfDay = sharedPrefs!!.getInt(
            HabitCheckInManager.KEY_TIME,
            HabitCheckInManager.DEFAULT_TIME
        )
        val time = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, minuteOfDay / 60)
            set(Calendar.MINUTE, minuteOfDay % 60)
        }
        findPreference("nowbarTime")?.summary =
            DateFormat.getTimeFormat(requireContext()).format(time.time)
    }

    private fun setResultOnPreferenceClick(key: String, result: Int) {
        val pref = findPreference(key)
        pref.onPreferenceClickListener =
            Preference.OnPreferenceClickListener {
                requireActivity().setResult(result)
                requireActivity().finish()
                true
            }
    }

    private fun showRingtonePicker() {
        val existingRingtoneUri = ringtoneManager!!.getURI()
        val defaultRingtoneUri = Settings.System.DEFAULT_NOTIFICATION_URI
        val intent = Intent(android.media.RingtoneManager.ACTION_RINGTONE_PICKER)
        intent.putExtra(
            android.media.RingtoneManager.EXTRA_RINGTONE_TYPE,
            android.media.RingtoneManager.TYPE_NOTIFICATION
        )
        intent.putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
        intent.putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
        intent.putExtra(
            android.media.RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI,
            defaultRingtoneUri
        )
        intent.putExtra(
            android.media.RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
            existingRingtoneUri
        )
        startActivityForResult(intent, RINGTONE_REQUEST_CODE)
    }

    private fun updateRingtoneDescription() {
        val ringtoneName = ringtoneManager!!.getName() ?: return
        val ringtonePreference = findPreference("reminderSound")
        ringtonePreference.summary = ringtoneName
    }

    private fun updatePublicBackupFolderSummary() {
        val pref = findPreference("publicBackupFolder")
        val uriString = sharedPrefs?.getString("publicBackupFolder", null)
        if (uriString == null) {
            pref.summary = getString(R.string.no_public_backup_folder_selected)
            return
        }
        val uri = Uri.parse(uriString)
        val path = fullPathFor(uri)
        pref.summary = path ?: uriString
    }

    private fun fullPathFor(uri: Uri): String? {
        return when (uri.scheme) {
            "content" -> {
                val docId = DocumentsContract.getTreeDocumentId(uri)
                val (type, rel) = docId.split(":", limit = 2).let {
                    it[0] to it.getOrElse(1) { "" }
                }
                val base = if (type.equals("primary", true)) {
                    Environment.getExternalStorageDirectory().absolutePath
                } else {
                    "/storage/$type"
                }
                if (rel.isEmpty()) base else "$base/$rel"
            }
            "file" -> java.io.File(uri.path!!).absolutePath
            else -> null
        }
    }

    companion object {
        private const val RINGTONE_REQUEST_CODE = 1
        private const val PUBLIC_BACKUP_REQUEST_CODE = 2
    }
}

@SuppressLint("RestrictedApi")
private class FlowPreferenceCardDecoration(context: android.content.Context) :
    RecyclerView.ItemDecoration() {
    private val surfacePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = StyledResources(context).getColor(R.attr.flowSurfaceColor)
    }
    private val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = StyledResources(context).getColor(R.attr.flowDividerColor)
        strokeWidth = context.resources.getDimension(R.dimen.flow_divider_size)
    }
    private val radius = context.resources.getDimension(R.dimen.flow_card_radius)
    private val dividerInset = context.resources.getDimension(R.dimen.flow_divider_inset)
    private val rect = RectF()

    override fun onDraw(canvas: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        val adapter = parent.adapter as? PreferenceGroupAdapter ?: return
        parent.children.forEach { child ->
            val position = parent.getChildAdapterPosition(child)
            if (position == RecyclerView.NO_POSITION) return@forEach
            if (adapter.getItem(position) is PreferenceCategory) return@forEach

            val isFirst = position == 0 || adapter.getItem(position - 1) is PreferenceCategory
            val isLast = position == adapter.itemCount - 1 ||
                adapter.getItem(position + 1) is PreferenceCategory
            rect.set(
                parent.paddingLeft.toFloat(),
                child.top.toFloat(),
                (parent.width - parent.paddingRight).toFloat(),
                child.bottom.toFloat()
            )
            canvas.drawRoundRect(rect, radius, radius, surfacePaint)
            if (!isFirst) {
                canvas.drawRect(rect.left, rect.top, rect.right, rect.centerY(), surfacePaint)
                canvas.drawLine(
                    rect.left + dividerInset,
                    rect.top,
                    rect.right - dividerInset,
                    rect.top,
                    dividerPaint
                )
            }
            if (!isLast) {
                canvas.drawRect(rect.left, rect.centerY(), rect.right, rect.bottom, surfacePaint)
            }
        }
    }
}
