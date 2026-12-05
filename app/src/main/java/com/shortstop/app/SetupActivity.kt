package com.shortstop.app

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class SetupActivity : Activity() {
    private lateinit var accessButton: Button
    private lateinit var testButton: Button
    private lateinit var result: TextView
    private var resultText = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val padding = (24 * resources.displayMetrics.density).toInt()
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, padding, padding, padding)
        }
        content.addView(TextView(this).apply {
            setText(R.string.setup_title)
            textSize = 24f
        })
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
        result = TextView(this).apply { accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE }
        content.addView(result)
        showResult(savedInstanceState?.getInt("result") ?: 0)
        content.addView(Button(this).apply {
            setText(R.string.setup_dashboard)
            setOnClickListener { finish() }
        })
        setContentView(ScrollView(this).apply {
            fitsSystemWindows = true
            addView(content, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        })
    }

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
