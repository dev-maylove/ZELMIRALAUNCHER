package com.zelmira.launchertv

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.*

class MainActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var clock: TextView
    private lateinit var dateLine: TextView
    private lateinit var appsGrid: GridLayout
    private val appItems = mutableListOf<AppItem>()
    private val tick = object : Runnable {
        override fun run() {
            val now = java.util.Date()
            clock.text = java.text.SimpleDateFormat("HH:mm", java.util.Locale("id", "ID")).format(now)
            dateLine.text = java.text.SimpleDateFormat("EEEE, d MMMM yyyy", java.util.Locale("id", "ID")).format(now)
            handler.postDelayed(this, 1000)
        }
    }

    data class AppItem(val label: String, val packageName: String, val icon: android.graphics.drawable.Drawable)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        buildScreen()
        handler.post(tick)
        loadApps()
    }

    private fun glass(radius: Float = 24f, fill: Int = 0x77303A49): GradientDrawable =
        GradientDrawable().apply {
            cornerRadius = radius
            setColor(fill)
            setStroke(1, 0x66D9C18A)
        }

    private fun label(text: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }

    private fun buildScreen() {
        val root = FrameLayout(this)
        val wallpaper = ImageView(this).apply {
            setImageResource(R.drawable.wallpaper)
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "Wallpaper ZELMIRA"
        }
        root.addView(wallpaper, FrameLayout.LayoutParams(-1, -1))

        val shade = View(this).apply { setBackgroundColor(0x18000000) }
        root.addView(shade, FrameLayout.LayoutParams(-1, -1))

        val body = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(18), dp(14), dp(18), dp(14))
        }
        root.addView(body, FrameLayout.LayoutParams(-1, -1))

        val rail = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = glass(28f, 0x66303A49)
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        val railParams = LinearLayout.LayoutParams(dp(54), -1).apply { rightMargin = dp(12) }
        body.addView(rail, railParams)
        listOf("⌂", "▣", "▶", "⚙").forEachIndexed { i, glyph ->
            val item = TextView(this).apply {
                text = glyph
                textSize = 25f
                gravity = Gravity.CENTER
                setTextColor(if (i == 0) 0xFFE4C98A.toInt() else Color.WHITE)
                isFocusable = true
                background = focusBackground()
                contentDescription = listOf("Beranda", "Aplikasi", "Media", "Pengaturan")[i]
            }
            rail.addView(item, LinearLayout.LayoutParams(-1, 0, 1f))
            if (i == 3) item.setOnClickListener { showSettings() }
        }

        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        body.addView(content, LinearLayout.LayoutParams(0, -1, 1f))

        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        content.addView(top, LinearLayout.LayoutParams(-1, 0, 0.43f))
        val security = panel("ZELMIRA", "PREMIUM TV EXPERIENCE", 0.22f)
        top.addView(security, LinearLayout.LayoutParams(0, -1, 0.23f).apply { rightMargin = dp(10) })

        val center = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = glass(28f, 0x77303A49)
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }
        top.addView(center, LinearLayout.LayoutParams(0, -1, 0.52f).apply { rightMargin = dp(10) })
        clock = label("--:--", 48f, Color.WHITE, false).apply { gravity = Gravity.CENTER }
        dateLine = label("Memuat tanggal…", 15f, 0xFFE5EDF5.toInt()).apply { gravity = Gravity.CENTER }
        center.addView(clock, LinearLayout.LayoutParams(-1, 0, 2f))
        center.addView(dateLine, LinearLayout.LayoutParams(-1, 0, 1f))

        val calendar = panel("KALENDER", "Agenda dan tanggal hari ini", 0.25f)
        top.addView(calendar, LinearLayout.LayoutParams(0, -1, 0.25f))

        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        content.addView(bottom, LinearLayout.LayoutParams(-1, 0, 0.57f).apply { topMargin = dp(10) })

        val appsPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = glass(24f, 0x77303A49)
            setPadding(dp(14), dp(10), dp(14), dp(12))
        }
        bottom.addView(appsPanel, LinearLayout.LayoutParams(0, -1, 0.57f).apply { rightMargin = dp(10) })
        appsPanel.addView(label("APLIKASI FAVORIT", 15f, 0xFFEAD8AE.toInt(), true), LinearLayout.LayoutParams(-1, dp(28)))
        appsGrid = GridLayout(this).apply {
            columnCount = 4
            rowCount = 3
            useDefaultMargins = false
            alignmentMode = GridLayout.ALIGN_BOUNDS
        }
        appsPanel.addView(appsGrid, LinearLayout.LayoutParams(-1, 0, 1f))

        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = glass(24f, 0x77303A49)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        bottom.addView(info, LinearLayout.LayoutParams(0, -1, 0.43f))
        info.addView(label("CUACA", 15f, 0xFFEAD8AE.toInt(), true), LinearLayout.LayoutParams(-1, dp(28)))
        val weather = label("Informasi cuaca\n\nHubungkan layanan cuaca untuk menampilkan kondisi terkini.", 18f, Color.WHITE)
        weather.gravity = Gravity.CENTER
        info.addView(weather, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun panel(title: String, detail: String, weight: Float): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = glass(24f, 0x77303A49)
            setPadding(dp(10), dp(8), dp(10), dp(8))
            addView(label(title, 14f, Color.WHITE, true).apply { gravity = Gravity.CENTER })
            addView(label(detail, 12f, 0xFFE2EAF2.toInt()).apply { gravity = Gravity.CENTER })
        }

    private fun focusBackground() = android.graphics.drawable.StateListDrawable().apply {
        addState(intArrayOf(android.R.attr.state_focused), GradientDrawable().apply {
            cornerRadius = dp(12).toFloat(); setColor(0x887DB7D8.toInt()); setStroke(dp(2), 0xFFE9D7A8.toInt())
        })
        addState(intArrayOf(), GradientDrawable().apply { cornerRadius = dp(12).toFloat(); setColor(0x22000000) })
    }

    private fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val pm = packageManager
        val results = pm.queryIntentActivities(intent, 0)
        val seen = hashSetOf<String>()
        results.forEach { r ->
            val pkg = r.activityInfo.packageName
            if (pkg != packageName && seen.add(pkg)) {
                appItems.add(AppItem(r.loadLabel(pm).toString(), pkg, r.loadIcon(pm)))
            }
        }
        if (appItems.isEmpty()) {
            val fallback = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            pm.queryIntentActivities(fallback, 0).forEach { r ->
                val pkg = r.activityInfo.packageName
                if (pkg != packageName && seen.add(pkg)) appItems.add(AppItem(r.loadLabel(pm).toString(), pkg, r.loadIcon(pm)))
            }
        }
        appItems.sortBy { it.label.lowercase() }
        appsGrid.removeAllViews()
        appItems.take(12).forEach { app ->
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = focusBackground()
                isFocusable = true
                isClickable = true
                setPadding(dp(4), dp(5), dp(4), dp(5))
                contentDescription = "Buka ${app.label}"
                addView(ImageView(this@MainActivity).apply {
                    setImageDrawable(app.icon)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }, LinearLayout.LayoutParams(dp(38), dp(38)))
                addView(TextView(this@MainActivity).apply {
                    text = app.label
                    textSize = 11f
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                    maxLines = 1
                    ellipsize = android.text.TextUtils.TruncateAt.END
                }, LinearLayout.LayoutParams(-1, dp(24)))
                setOnClickListener {
                    try { startActivity(pm.getLaunchIntentForPackage(app.packageName)) }
                    catch (_: Exception) { Toast.makeText(this@MainActivity, "Aplikasi tidak dapat dibuka", Toast.LENGTH_SHORT).show() }
                }
            }
            val lp = GridLayout.LayoutParams().apply {
                width = 0; height = 0
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(4), dp(4), dp(4), dp(4))
            }
            appsGrid.addView(tile, lp)
        }
        if (appItems.isEmpty()) {
            appsGrid.addView(label("Belum ada aplikasi yang terdeteksi", 16f))
        } else if (appsGrid.childCount > 0) {
            appsGrid.getChildAt(0).requestFocus()
        }
    }

    private fun showSettings() {
        AlertDialog.Builder(this)
            .setTitle("ZELMIRA LAUNCHER TV")
            .setItems(arrayOf("Muat ulang aplikasi", "Tentang")) { _, which ->
                if (which == 0) { appItems.clear(); loadApps() }
                else AlertDialog.Builder(this).setMessage("ZELMIRA LAUNCHER TV\nLauncher Android TV dengan wallpaper pribadi.").setPositiveButton("OK", null).show()
            }.show()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onResume() { super.onResume(); handler.removeCallbacks(tick); handler.post(tick) }
    override fun onPause() { handler.removeCallbacks(tick); super.onPause() }
    override fun onDestroy() { handler.removeCallbacks(tick); super.onDestroy() }
}
