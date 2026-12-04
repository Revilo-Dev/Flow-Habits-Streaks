<h1 align="center">Flow - Habits & Streaks</h1>


Flow is a modern habit tracker designed to help you build and maintain positive habits, stay consistent, and work toward your long-term goals.

Track your progress with streaks, detailed statistics, and visual insights that show how your habits develop over time. Flow features a clean, customizable interface with additional appearance options and an Android-focused design.

Flow is completely ad-free and open source.

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=org.isoron.uhabits&utm_source=global_co&utm_medium=prtnr&utm_content=Mar2515&utm_campaign=PartBadge&pcampaignid=MKT-AC-global-none-all-co-pr-py-PartBadges-Oct1515-1"><img alt="Get it on Google Play" src="https://play.google.com/intl/en_us/badges/images/generic/en_badge_web_generic.png" height="80px"/></a>
  <a href="https://f-droid.org/app/org.isoron.uhabits"><img alt="Get it on F-Droid" src="https://f-droid.org/badge/get-it-on.png" height="80px"/></a>
</p>

## Screenshots

[![Main screen][screen1th]][screen1]
[![Edit habit][screen2th]][screen2]
[![Habit strength][screen3th]][screen3]
[![Habit history and streaks][screen4th]][screen4]
[![Widgets][screen5th]][screen5]
[![Night mode][screen6th]][screen6]

## Features

* **Beautiful, minimalistic and lightweight interface.** Loop has an elegant and minimalistic interface that is very easy to use, even for first-time users. Highly optimized for speed, the app works well even on older phones.

* **Habit score.** Loop has an advanced formula for calculating the strength of your habits. Every repetition makes your habit stronger and every missed day makes it weaker. A few missed days after a long streak, however, will not completely destroy your progress, unlike many other don't-break-the-chain apps.

* **Flexible schedules.** In addition to daily habits, Loop supports habits with more complex schedules, such as 3 times per week or every other day.

* **Reminders.** Schedule notifications to remind you of your habits. Each habit can have its own reminder, at a chosen time of the day. Easily check or dismiss your habit directly from the notification.

* **Widgets.** Be reminded of your habits whenever you unlock your phone. Colorful widgets allow you to track your habits directly from your home screen, without even opening the app.

* **Take control of your data.** If you want to further analyze your data, or move it to another service, Loop allows you to export it to spreadsheets (CSV) or to a database file (SQLite). For power users, checkmarks can be added through other apps, such as Tasker.

* **No limitations.** Track as many habits as you wish. Loop imposes no artificial limits on how many habits you can have. All features are available to all users. There are no in-app purchases.

* **Completely ad-free and open source.** There are no advertisements, annoying notifications or intrusive permissions in this app, and there will never be. The app is completely open-source (GPLv3).

* **Works offline and respects your privacy.** Loop doesn't require an Internet connection or online account registration. Your confidential data is never sent to anyone. Neither the developers nor any third-parties have access to it.

Each habit editor has **Count skips towards weekly streak** and **Count skips
towards daily streak** switches. The first fills skipped days
in that habit's seven-day streak display; the second adds skipped days to its
streak length and marks counted skips in its streak card. Both default to off.
Skips still bridge streaks when counting is off. The daily switch also lets that
habit qualify on skipped dates in the combined Perfect Streak. Scores and
completion totals remain unchanged. Tap the habit streak card to view its calendar.
Both settings are included in database backups and habit CSV metadata.
Each habit also has **Include in Perfect Streak**, enabled by default for both new
and existing habits. Turn it off to exclude that habit from the home Perfect Streak
and its calendar and totals. Its own streak, normal completion totals, reminders,
and check-ins keep working. If every habit is excluded, no perfect days are earned.
The choice survives editing, backups, imports, and activity recreation, and is
included in habit CSV metadata.
Under **Settings > Habits**, **Count skips towards perfect streak** applies globally
to the home perfect-streak card and the Perfect streaks page. It defaults to off.
When enabled, all skipped habits qualify for a perfect day. Otherwise each habit
uses its own daily skip-counting setting. Unanswered habits are ignored, including
dates before a habit started. A day with no answers earns no perfect day. Explicit
misses and numerical entries outside their targets still prevent a perfect day.
It does not change individual streak rules, completion totals, or scores.
To reopen a collapsed header, scroll back to the first item, then pull down again.
Back and toolbar actions gain their background and the top edge fades once the
content scrolls beneath them.

Open **Settings** from the Home toolbar. Tap **New habit** at the bottom centre
to open the habit type dialog. The bottom-corner search button expands into a
search field, and closing it animates back to the search button and clears the filter.
Timeline weekday labels stay pinned while the habit list scrolls. Habit names use
smaller single-line text, with long names shortened on screen.

The entry sheet shows **Done**, **Skip** when enabled, and **Missed**. Each action
saves immediately. **Cancel** discards the draft. Numerical habits show **Save** and
**Zero** in place of Done and Missed. Under **Settings → Appearance**, choose bottom
or centre placement. Draft text and the selected date survive activity recreation.

Appearance also includes the device accent on Android 12 and later, separate
light and dark Flow accent choices, and controls for blur, blur intensity, and
glass opacity. The accent applies to app controls independently of habit colours.
Turn off **Use colour theming** to restore the default Flow colours. Streak cards
always retain their own blue and purple palette. Back and action controls, overflow
menus, Settings dropdowns, and entry sheets have a half-dp white border at 15% opacity.
Glass defaults to 85% opacity. Existing opacity settings are raised by about 30%
once on upgrade, then remain adjustable in Appearance. Overflow menus use a compact
196 dp layout with white text in dark mode and 52 dp minimum row heights. They open
along the top of the action pill and shrink back on dismissal. Dialogs and floating controls use
a thin white highlight that fades down the edge.
Toolbar glass samples the content behind it, with a software blur fallback on
older Android versions. The intensity changes how much the sampled content is
blurred across the full control. Dropdowns use an opaque surface with a soft shadow.
Settings includes clearance below its last card so the bottom fade does not cover it.

Tap the home perfect-streak card to open **Perfect Streak**. Its compact header shows
the streak card below the title. Its **Streak totals** card shows the current
and longest perfect streaks, total perfect days, a perfect-day calendar, previous
streaks, and a completion chart using the same cards as habit details. Solid
cards sit above a blended purple and aqua backdrop. The completed perfect-streak
card shows a blue-violet glow behind it. Score and frequency cards are
omitted. Swipe the calendar to browse history. Tap an active
habit summary to open its normal detail page.
All active habits with **Include in Perfect Streak** enabled contribute, regardless of home search or filters. Skips retain
their individual habit rules and qualify when the habit daily switch or global skip switch is on. The calendar position,
chart grouping, and page scroll position survive screen recreation. Card heading
icons consistently match the habit colour.

Calendars on detail pages are read only. Use the calendar **Edit** button to change
habit entries. The calendar key is omitted.

In **About**, tap the version number five times to open **Developer settings**.
**Enable test profile** switches to a separate database with 15 sample habits and
recent answers, skips, notes, gaps, and numerical measurements. Turning it off
returns to your original habits. Test edits persist across profile switches.
Automatic backups, widgets, reminders, and daily check-ins are paused in the test
profile so sample data does not replace normal backup or widget content.

Settings and About link to the Flow Play listing, this fork's GitHub source, and
the Flow privacy policy. Feedback opens an email to `revilo2.dev@gmail.com`.
The Help translate action has been removed; upstream translator credits remain.

**Settings > Nowbar > Appear now** starts a check-in when you have unfinished
habits. Flow requests a promoted live notification on Android 16 and later.
The device decides whether to display it in Now Bar, based on device support and
notification settings.

## Installing

Flow requires Android 7.0 (API 24) or later.

To build Flow from source, see the [build instructions](docs/BUILD.md).
Debug builds install as **Flow Test** (`dev.revilodev.flow.debug`) alongside the
release app (`dev.revilodev.flow`), with separate habits and settings. Select the
`debug` build variant for local testing. If Android Studio asks to uninstall an
existing app because its signature differs, cancel and check the selected variant;
uninstalling removes that app's data.

## Contributing

Loop is an open source project developed entirely by volunteers. If you would
like to contribute to the project, you are very welcome. There are many ways to
contribute, even if you are not a software developer.

* **Report bugs, suggest features.** The easiest way to contribute is to simply
  use the app and let us know if you find any problems or have any suggestions
  to improve it. To report a problem, please [create a new bug report](https://github.com/iSoron/uhabits/issues/new/choose).
  To request a new feature or vote on existing feature requests, please visit
  our [GitHub Discussions page](https://github.com/iSoron/uhabits/discussions/categories/feature-requests).
  If you would like to receive the newest versions of the app
  earlier than everyone else, [join our open beta on Google Play][beta].

* **Spread the word.** If you like the app, share it with your family, friends
  and colleagues. You can also rate and review the app on Google Play Store, to help
  other users find it more easily.

* **Translate the app into your own language.** If you are not a native English
  speaker, and would like to see the app translated into your own language,
  please join our [open translation project][poedit]. If the translation
  is already completed, you are also very welcome to join and proofread it.

* **Write some code.** If you are an Android developer, you are very welcome to
  contribute with code. Please see the [guidelines](https://github.com/iSoron/uhabits/blob/dev/docs/GUIDELINES.md).

## License

<img align="right" alt="GPL v3" src="https://www.gnu.org/graphics/gplv3-88x31.png">

  Copyright (C) 2016-2025 Álinson Santos Xavier <isoron@gmail.com>

  Loop Habit Tracker is free software: you can redistribute it and/or modify
  it under the terms of the GNU General Public License as published by the
  Free Software Foundation, either version 3 of the License, or (at your
  option) any later version.

  Loop Habit Tracker is distributed in the hope that it will be useful, but
  WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
  or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for
  more details.

  You should have received a copy of the GNU General Public License along
  with this program. If not, see <https://www.gnu.org/licenses/>.

[screen1]: screenshots/1.png
[screen2]: screenshots/2.png
[screen3]: screenshots/3.png
[screen4]: screenshots/4.png
[screen5]: screenshots/5.png
[screen6]: screenshots/6.png
[screen1th]: screenshots/1.thumb.png
[screen2th]: screenshots/2.thumb.png
[screen3th]: screenshots/3.thumb.png
[screen4th]: screenshots/4.thumb.png
[screen5th]: screenshots/5.thumb.png
[screen6th]: screenshots/6.thumb.png
[poedit]: https://translate.loophabits.org
[playstore]: https://play.google.com/store/apps/details?id=org.isoron.uhabits
[releases]: https://github.com/iSoron/uhabits/releases
[fdroid]: https://f-droid.org/app/org.isoron.uhabits
[build]: https://github.com/iSoron/uhabits/blob/dev/docs/BUILD.md
[beta]: https://play.google.com/apps/testing/org.isoron.uhabits
