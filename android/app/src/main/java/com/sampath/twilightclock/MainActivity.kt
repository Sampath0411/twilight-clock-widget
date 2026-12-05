package com.sampath.twilightclock

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var clockView: TwilightClockView

    private val pickPhoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            if (PhotoStore.save(this, uri)) {
                clockView.invalidate()
                refreshWidgets()
                Toast.makeText(this, "Photo set as background", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Could not load that photo", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = FrameLayout(this).apply { setBackgroundColor(Color.rgb(6, 6, 8)) }
        clockView = TwilightClockView(this)
        root.addView(clockView, FrameLayout.LayoutParams(-1, -1))

        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        fun pill(text: String, onClick: () -> Unit) = Button(this).apply {
            this.text = text
            setTextColor(Color.rgb(253, 243, 216))
            setBackgroundColor(0x55262B4D)
            setOnClickListener { onClick() }
        }
        bar.addView(pill("Add photo") { pickPhoto.launch("image/*") })
        bar.addView(pill("Reset sky") {
            PhotoStore.clear(this)
            clockView.invalidate()
            refreshWidgets()
            Toast.makeText(this, "Back to the painted sky", Toast.LENGTH_SHORT).show()
        })
        val barParams = FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply {
            bottomMargin = 36
        }
        root.addView(bar, barParams)

        setContentView(root)
    }

    private fun refreshWidgets() {
        val manager = AppWidgetManager.getInstance(this)
        val ids = manager.getAppWidgetIds(ComponentName(this, TwilightWidgetProvider::class.java))
        if (ids.isNotEmpty()) {
            val intent = Intent(this, TwilightWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            sendBroadcast(intent)
        }
    }
}
