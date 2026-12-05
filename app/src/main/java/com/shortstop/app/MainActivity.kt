package com.shortstop.app

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.accessibility.AccessibilityManager
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var toggles: Map<BlockTarget, Switch>
    private lateinit var accessWarning: Button
    private lateinit var blockedCount: TextView
    private lateinit var pauseButton: Button
    private val handler = Handler(Looper.getMainLooper())
    private val refreshStatus = object : Runnable {
        override fun run() {
            val count = LocalStatus.blockedToday(this@MainActivity)
            blockedCount.text = resources.getQuantityString(R.plurals.blocked_today, count, count)
            val remaining = LocalStatus.remainingPauseMs(this@MainActivity)
            pauseButton.text = if (remaining > 0) {
                getString(R.string.resume_blocking, (remaining + 59_999) / 60_000)
            } else {
                getString(R.string.pause_blocking)
            }
            handler.postDelayed(this, 1_000)
        }
    }
    private val backgroundColor = 0xFF101419.toInt()
    private val panelColor = 0xFF1A2027.toInt()
    private val borderColor = 0xFF303A43.toInt()
    private val textColor = 0xFFF3F6FA.toInt()
    private val mutedColor = 0xFFAAB5C1.toInt()
    private val mintColor = 0xFFA8E8CC.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        toggles = BlockTarget.entries.associateWith { createSwitch(it.label) }
        val closeToggle = createSwitch(R.string.close_after_blocking).apply {
            isChecked = closeAfterBlocking
            setOnCheckedChangeListener { _, checked -> closeAfterBlocking = checked }
        }

        accessWarning = actionButton(R.string.access_warning).apply {
            setTextColor(0xFFFFC987.toInt())
            visibility = View.GONE
            setOnClickListener { openAccessibilitySettings() }
        }
        blockedCount = TextView(this).apply {
            setTextColor(mutedColor)
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, 0)
        }
        pauseButton = actionButton(R.string.pause_blocking).apply {
            setOnClickListener {
                LocalStatus.togglePause(this@MainActivity)
                updateStatusNow()
            }
        }

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
            addView(accessWarning)
            addView(sectionLabel(R.string.short_form_video))
            addView(card().apply {
                addView(settingRow(R.drawable.ic_youtube, R.string.switch_label, R.string.youtube_summary,
                    toggles.getValue(BlockTarget.YOUTUBE)))
                addDivider()
                addView(settingRow(R.drawable.ic_instagram, R.string.instagram_switch_label,
                    R.string.instagram_summary, toggles.getValue(BlockTarget.INSTAGRAM)))
                addDivider()
                addView(settingRow(R.drawable.ic_facebook, R.string.facebook_switch_label,
                    R.string.facebook_summary, toggles.getValue(BlockTarget.FACEBOOK)))
            })
            addView(sectionLabel(R.string.after_blocking).apply {
                setPadding(0, dp(36), 0, dp(12))
            })
            addView(card().apply {
                addView(settingRow(R.drawable.ic_home, R.string.close_after_blocking,
                    R.string.close_after_blocking_summary, closeToggle))
            })
            addView(blockedCount)
            addView(pauseButton)
        }
        setContentView(ScrollView(this).apply {
            fitsSystemWindows = true
            isFillViewport = true
            setBackgroundColor(backgroundColor)
            addView(controls)
        })
    }

    private fun actionButton(label: Int) = Button(this).apply {
        isAllCaps = false
        setText(label)
        setTextColor(mintColor)
        backgroundTintList = ColorStateList.valueOf(panelColor)
        minimumHeight = dp(48)
    }

    private fun openAccessibilitySettings() {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    private fun updateStatusNow() {
        handler.removeCallbacks(refreshStatus)
        refreshStatus.run()
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(panelColor, 20, borderColor)
    }

    private fun LinearLayout.addDivider() {
        addView(View(this@MainActivity).apply { setBackgroundColor(borderColor) },
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1)).apply {
                marginStart = dp(60)
                marginEnd = dp(16)
            })
    }

    private fun sectionLabel(label: Int) = TextView(this).apply {
        setText(label)
        textSize = 11f
        setTextColor(mintColor)
        setTypeface(typeface, Typeface.BOLD)
        letterSpacing = 0.16f
        setPadding(0, 0, 0, dp(12))
        if (Build.VERSION.SDK_INT >= 28) isAccessibilityHeading = true
    }

    private fun settingRow(icon: Int, title: Int, summary: Int, toggle: Switch) = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(12), dp(10), dp(8), dp(10))
        minimumHeight = dp(76)
        addView(ImageView(this@MainActivity).apply {
            background = rounded(backgroundColor, 11, borderColor)
            setPadding(dp(8), dp(8), dp(8), dp(8))
            imageTintList = ColorStateList.valueOf(mintColor)
            setImageResource(icon)
        }, LinearLayout.LayoutParams(dp(38), dp(38)))
        addView(LinearLayout(this@MainActivity).apply {
            orientation = LinearLayout.VERTICAL
            addView(TextView(this@MainActivity).apply {
                setText(title)
                textSize = 15f
                setTextColor(textColor)
                setTypeface(typeface, Typeface.BOLD)
            })
            addView(TextView(this@MainActivity).apply {
                setText(summary)
                textSize = 12f
                setTextColor(mutedColor)
                setPadding(0, dp(3), 0, 0)
            })
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginStart = dp(11)
            marginEnd = dp(6)
        })
        addView(toggle)
    }

    private fun createSwitch(label: Int) = Switch(this).apply {
        contentDescription = getString(label)
        minHeight = dp(48)
        minWidth = dp(48)
        switchMinWidth = dp(48)
        showText = false
        splitTrack = false
        // Keep Android's matched track and thumb geometry so the thumb isn't clipped.
        trackTintList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(0xFF25735E.toInt(), 0xFF495562.toInt()),
        )
        thumbTintList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(0xFFB6F9DE.toInt(), 0xFFE8EEF4.toInt()),
        )
    }

    private fun rounded(fill: Int, radius: Int, stroke: Int? = null) = GradientDrawable().apply {
        cornerRadius = dp(radius).toFloat()
        setColor(fill)
        if (stroke != null) setStroke(dp(1), stroke)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    override fun onResume() {
        super.onResume()
        accessWarning.visibility = if (hasAccessibilityAccess()) View.GONE else View.VISIBLE
        updateStatusNow()
        toggles.forEach { (target, toggle) ->
            toggle.setOnCheckedChangeListener(null)
            toggle.isChecked = target.isEnabled(this)
            toggle.setOnCheckedChangeListener { _, checked ->
                target.setEnabled(this, checked)
                if (checked && !hasAccessibilityAccess()) {
                    Toast.makeText(this, R.string.enable_access, Toast.LENGTH_LONG).show()
                    openAccessibilitySettings()
                }
            }
        }
    }

    override fun onPause() {
        handler.removeCallbacks(refreshStatus)
        super.onPause()
    }

    private fun hasAccessibilityAccess(): Boolean {
        val ownService = ComponentName(this, ShortsService::class.java)
        return getSystemService(AccessibilityManager::class.java)
            .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any {
                val service = it.resolveInfo.serviceInfo
                ComponentName(service.packageName, service.name) == ownService
            }
    }
}
