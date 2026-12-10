package com.nda.countdown

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("nda", MODE_PRIVATE)
        val d = resources.displayMetrics.density
        fun dp(x: Int) = (x * d).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(64), dp(24), dp(24))
            setBackgroundColor(Color.parseColor("#0E1411"))
        }
        fun text(s: String, size: Float, color: String) = TextView(this).apply {
            this.text = s; textSize = size; setTextColor(Color.parseColor(color))
            setPadding(0, dp(8), 0, dp(8))
        }
        root.addView(text("NDA Countdown", 28f, "#E9EFE4"))
        root.addView(text("Daily dot wallpaper until 19 Sep 2027", 15f, "#7F9086"))

        val home = CheckBox(this).apply {
            text = "Home screen"; isChecked = prefs.getBoolean("home", true)
            setTextColor(Color.parseColor("#E9EFE4"))
        }
        val lock = CheckBox(this).apply {
            text = "Lock screen"; isChecked = prefs.getBoolean("lock", true)
            setTextColor(Color.parseColor("#E9EFE4"))
        }
        root.addView(home); root.addView(lock)

        val status = text("", 14f, "#FF7A2F")

        val start = Button(this).apply { text = "Set wallpaper now + update daily" }
        start.setOnClickListener {
            if (!home.isChecked && !lock.isChecked) { status.text = "Select Home or Lock screen first."; return@setOnClickListener }
            prefs.edit().putBoolean("home", home.isChecked).putBoolean("lock", lock.isChecked).apply()
            status.text = "Setting wallpaper..."
            Thread {
                try {
                    WallpaperSetter.apply(this)
                    Scheduler.start(this)
                    runOnUiThread { status.text = "Done! Wallpaper set. It will refresh every day automatically." }
                } catch (e: Exception) {
                    runOnUiThread { status.text = "Error: " + e.message }
                }
            }.start()
        }
        val stop = Button(this).apply { text = "Stop daily updates" }
        stop.setOnClickListener { Scheduler.stop(this); status.text = "Daily updates stopped." }

        root.addView(start); root.addView(stop); root.addView(status)
        setContentView(root)
    }
}
