package com.shortstop.app

import android.app.Activity
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.text.format.DateFormat
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

internal fun Activity.chooseBlockingSchedule() {
    val targets = BlockTarget.entries
    AlertDialog.Builder(this)
        .setTitle(R.string.blocking_schedules)
        .setItems(targets.map { getString(it.label) }.toTypedArray()) { _, index ->
            editBlockingSchedule(targets[index])
        }
        .setNegativeButton(android.R.string.cancel, null)
        .show()
}

private fun Activity.editBlockingSchedule(target: BlockTarget) {
    val existing = target.schedule(this)
    var start = existing.startMinute
    var end = existing.endMinute
    val is24Hour = DateFormat.is24HourFormat(this)
    val locale = Locale.getDefault()
    val formatter = DateTimeFormatter.ofPattern(if (is24Hour) "HH:mm" else "h:mm a", locale)
    fun time(minute: Int) = LocalTime.of(minute / 60, minute % 60).format(formatter)
    val scheduleToggle = Switch(this).apply {
        setText(R.string.use_schedule)
        isChecked = existing.enabled
    }
    val days = DayOfWeek.entries.associateWith { day ->
        CheckBox(this).apply {
            text = day.getDisplayName(TextStyle.FULL, locale)
            isChecked = existing.startsOn(day)
        }
    }
    val startButton = Button(this).apply {
        text = getString(R.string.schedule_start_at, time(start))
        setOnClickListener {
            TimePickerDialog(this@editBlockingSchedule, { _, hour, minute ->
                start = hour * 60 + minute
                text = getString(R.string.schedule_start_at, time(start))
            }, start / 60, start % 60, is24Hour).show()
        }
    }
    val endButton = Button(this).apply {
        text = getString(R.string.schedule_end_at, time(end))
        setOnClickListener {
            TimePickerDialog(this@editBlockingSchedule, { _, hour, minute ->
                end = hour * 60 + minute
                text = getString(R.string.schedule_end_at, time(end))
            }, end / 60, end % 60, is24Hour).show()
        }
    }
    val error = TextView(this).apply { accessibilityLiveRegion = TextView.ACCESSIBILITY_LIVE_REGION_POLITE }
    fun updateControls() {
        days.values.forEach { it.isEnabled = scheduleToggle.isChecked }
        startButton.isEnabled = scheduleToggle.isChecked
        endButton.isEnabled = scheduleToggle.isChecked
        error.text = ""
    }
    scheduleToggle.setOnCheckedChangeListener { _, _ -> updateControls() }
    updateControls()
    val content = LinearLayout(this).apply {
        val padding = (24 * resources.displayMetrics.density).toInt()
        orientation = LinearLayout.VERTICAL
        setPadding(padding, 0, padding, 0)
        addView(scheduleToggle)
        addView(TextView(this@editBlockingSchedule).apply { setText(R.string.schedule_details) })
        days.values.forEach { addView(it) }
        addView(startButton)
        addView(endButton)
        addView(error)
    }
    val dialog = AlertDialog.Builder(this)
        .setTitle(target.label)
        .setView(ScrollView(this).apply { addView(content) })
        .setPositiveButton(R.string.schedule_save, null)
        .setNegativeButton(android.R.string.cancel, null)
        .show()
    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
        val dayMask = days.entries.fold(0) { mask, (day, checkbox) ->
            if (checkbox.isChecked) mask or (1 shl (day.value - 1)) else mask
        }
        if (scheduleToggle.isChecked && (dayMask == 0 || start == end)) {
            error.setText(if (dayMask == 0) R.string.schedule_missing_days else R.string.schedule_equal_times)
        } else {
            target.setSchedule(this, WeeklySchedule(scheduleToggle.isChecked, dayMask, start, end))
            dialog.dismiss()
        }
    }
}
