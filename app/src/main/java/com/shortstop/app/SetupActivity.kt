package com.shortstop.app

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.widget.Toolbar

internal const val SETUP_SHOW_BACK = "com.shortstop.app.setup.SHOW_BACK"

class SetupActivity : Activity() {
    private lateinit var accessButton: Button
    private lateinit var testButton: Button
    private lateinit var result: TextView
    private var resultText = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val padding = dp(24)
        val toolbar = Toolbar(this).apply {
            setTitle(R.string.setup_title)
            minimumHeight = dp(56)
            if (intent.getBooleanExtra(SETUP_SHOW_BACK, false)) {
                setNavigationIcon(R.drawable.ic_back)
                setNavigationContentDescription(R.string.setup_back)
                setNavigationOnClickListener { finish() }
            }
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, dp(8), padding, padding)
        }
        content.addView(TextView(this).apply { setText(R.string.setup_disclosure) })
        accessButton = Button(this).apply {
            setOnClickListener { openAccessibilitySettings() }
        }
        content.addView(accessButton)
        content.addView(TextView(this).apply { setText(R.string.setup_test_details) })
        testButton = Button(this).apply {
            setText(R.string.setup_test)
            setOnClickListener { chooseTestTarget() }
        }
        content.addView(testButton)
        val continueButton = Button(this).apply {
            setText(R.string.setup_continue)
            isAllCaps = false
            textSize = 18f
            minimumHeight = dp(68)
            minimumWidth = dp(272)
            setOnClickListener { finish() }
        }
        content.addView(continueButton, LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            topMargin = dp(24)
        })
        result = TextView(this).apply { accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE }
        content.addView(result, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
            topMargin = dp(12)
        })
        showResult(savedInstanceState?.getInt("result") ?: 0)
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            addView(toolbar, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
            addView(ScrollView(this@SetupActivity).apply {
                addView(content, MATCH_PARENT, WRAP_CONTENT)
            }, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
        })
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onResume() {
        super.onResume()
        val granted = hasAccessibilityAccess()
        accessButton.isEnabled = !granted
        accessButton.setText(if (granted) R.string.setup_access_enabled else R.string.setup_enable_access)
        testButton.isEnabled = granted
        when (BlockerTest.finish()) {
            BlockerTest.Result.PASSED -> showResult(R.string.setup_test_passed)
            BlockerTest.Result.NOT_OBSERVED -> showResult(R.string.setup_test_not_observed)
            null -> Unit
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("result", resultText)
        super.onSaveInstanceState(outState)
    }

    private fun showResult(message: Int) {
        resultText = message
        result.visibility = if (message == 0) View.GONE else View.VISIBLE
        if (message != 0) result.setText(message)
    }

    private fun chooseTestTarget() {
        val targets = BlockTarget.entries
        AlertDialog.Builder(this)
            .setTitle(R.string.setup_test)
            .setItems(targets.map { getString(it.label) }.toTypedArray()) { _, index ->
                val target = targets[index]
                AlertDialog.Builder(this)
                    .setMessage(target.testInstruction)
                    .setPositiveButton(R.string.setup_open_app) { _, _ -> launchTest(target) }
                    .setNegativeButton(android.R.string.cancel, null)
                    .show()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun launchTest(target: BlockTarget) {
        for (packageName in target.packageNames) {
            val intent = packageManager.getLaunchIntentForPackage(packageName) ?: continue
            BlockerTest.start(target, packageName)
            try {
                startActivity(intent)
                return
            } catch (_: ActivityNotFoundException) {
                BlockerTest.finish()
            } catch (_: SecurityException) {
                BlockerTest.finish()
            }
        }
        Toast.makeText(this, R.string.setup_app_unavailable, Toast.LENGTH_LONG).show()
    }
}
