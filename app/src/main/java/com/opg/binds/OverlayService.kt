package com.opg.binds

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.*
import kotlin.math.abs

class OverlayService : Service() {

    companion object {
        var isRunning = false
    }

    private lateinit var windowManager: WindowManager
    private lateinit var floatingView: LinearLayout
    private lateinit var panelLayout: LinearLayout
    private var target1View: TextView? = null
    private var target2View: TextView? = null

    private val bindsList = listOf(
        "продажа котиков за тц, не дорого!",
        "продажа котиков у тц, не дорого!",
        "продажа котиков у доди пицца, не дорого!",
        "продажа котиков за доди пицца, не дорого!",
        "продажа котиков у завода, не дорого!",
        "продажа котиков за жигалки, не дорого!",
        "продажа котиков у жигалки, не дорого!",
        "достал оружие из спины и перевел в бг.",
        "Достал оружие из кобуры и перевел в бг."
    )

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val prefs = getSharedPreferences("opg_prefs", Context.MODE_PRIVATE)
        val panelWidthDp = prefs.getFloat("win_size", 260f).toInt()

        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            WindowManager.LayoutParams.TYPE_PHONE

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 200
        }

        floatingView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val toggleBtn = TextView(this).apply {
            text = "OPG"
            setTextColor(Color.WHITE)
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(36, 24, 36, 24)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#FF3B5C"))
                cornerRadius = 50f
            }
        }

        panelLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setPadding(24, 24, 24, 24)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#E6161622"))
                cornerRadius = 36f
                setStroke(3, Color.parseColor("#FF3B5C"))
            }
            layoutParams = LinearLayout.LayoutParams(dpToPx(panelWidthDp), ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        val tabsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 2f
        }
        val tabBindsBtn = createStyledButton("Bind's", "#FF3B5C")
        val tabSettingsBtn = createStyledButton("Setting", "#2B2B3C")
        tabsRow.addView(tabBindsBtn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = 8 })
        tabsRow.addView(tabSettingsBtn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = 8 })

        val bindsScroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(240))
        }
        val bindsContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        var selectedBind = bindsList.first()
        val bindViews = mutableListOf<TextView>()

        bindsList.forEachIndexed { index, bindText ->
            val itemView = TextView(this).apply {
                text = bindText
                setTextColor(Color.WHITE)
                textSize = 13f
                setPadding(20, 16, 20, 16)
                background = GradientDrawable().apply {
                    setColor(if (index == 0) Color.parseColor("#44FF3B5C") else Color.parseColor("#22FFFFFF"))
                    cornerRadius = 20f
                }
                setOnClickListener {
                    selectedBind = bindText
                    bindViews.forEach { v ->
                        (v.background as GradientDrawable).setColor(Color.parseColor("#22FFFFFF"))
                    }
                    (background as GradientDrawable).setColor(Color.parseColor("#44FF3B5C"))
                }
            }
            bindViews.add(itemView)
            bindsContainer.addView(itemView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 10
            })
        }
        bindsScroll.addView(bindsContainer)

        val yeBtn = createStyledButton("Ye", "#00C853").apply {
            setOnClickListener {
                val x1 = prefs.getFloat("t1_x", 0f)
                val y1 = prefs.getFloat("t1_y", 0f)
                val x2 = prefs.getFloat("t2_x", 0f)
                val y2 = prefs.getFloat("t2_y", 0f)
                val delay = prefs.getFloat("click_delay", 150f).toLong()
                AutoClickService.instance?.executeBind(selectedBind, x1, y1, x2, y2, delay)
            }
        }

        val bindsPage = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(bindsScroll)
            addView(yeBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 16 })
        }

        val settingsPage = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }
                val setup1Btn = createStyledButton("Настроить (1 - Ввод)", "#2B2B3C").apply {
            setOnClickListener { showTargetCircle(1, layoutType) }
        }
        val setup2Btn = createStyledButton("Настроить (2 - Отпр.)", "#2B2B3C").apply {
            setOnClickListener { showTargetCircle(2, layoutType) }
        }
        val okBtn = createStyledButton("OK (Сохранить и скрыть)", "#00C853").apply {
            setOnClickListener {
                hideAndSaveTargets()
                Toast.makeText(this@OverlayService, "Точки сохранены!", Toast.LENGTH_SHORT).show()
            }
        }

        settingsPage.addView(setup1Btn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 16 })
        settingsPage.addView(setup2Btn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 12 })
        settingsPage.addView(okBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 20 })

        tabBindsBtn.setOnClickListener {
            bindsPage.visibility = View.VISIBLE
            settingsPage.visibility = View.GONE
            (tabBindsBtn.background as GradientDrawable).setColor(Color.parseColor("#FF3B5C"))
            (tabSettingsBtn.background as GradientDrawable).setColor(Color.parseColor("#2B2B3C"))
        }
        tabSettingsBtn.setOnClickListener {
            bindsPage.visibility = View.GONE
            settingsPage.visibility = View.VISIBLE
            (tabSettingsBtn.background as GradientDrawable).setColor(Color.parseColor("#FF3B5C"))
            (tabBindsBtn.background as GradientDrawable).setColor(Color.parseColor("#2B2B3C"))
        }

        panelLayout.addView(tabsRow)
        panelLayout.addView(bindsPage)
        panelLayout.addView(settingsPage)

        floatingView.addView(toggleBtn)
        floatingView.addView(panelLayout)

        makeDraggable(toggleBtn, params) {
            panelLayout.visibility = if (panelLayout.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }

        windowManager.addView(floatingView, params)
    }

    private fun showTargetCircle(index: Int, layoutType: Int) {
        if (index == 1 && target1View != null) return
        if (index == 2 && target2View != null) return

        val prefs = getSharedPreferences("opg_prefs", Context.MODE_PRIVATE)
        val circle = TextView(this).apply {
            text = "$index"
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            textSize = 16f
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#CCFF0000"))
                setStroke(4, Color.WHITE)
            }
        }

        val tParams = WindowManager.LayoutParams(
            dpToPx(44), dpToPx(44), layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = prefs.getFloat("t${index}_x", (200 + index * 100).toFloat()).toInt()
            y = prefs.getFloat("t${index}_y", 400f).toInt()
        }

        makeDraggable(circle, tParams, null)
        windowManager.addView(circle, tParams)
        if (index == 1) target1View = circle else target2View = circle
    }

    private fun hideAndSaveTargets() {
        val prefs = getSharedPreferences("opg_prefs", Context.MODE_PRIVATE).edit()
        target1View?.let {
            val loc = IntArray(2)
            it.getLocationOnScreen(loc)
            prefs.putFloat("t1_x", loc.first() + it.width / 2f)
            prefs.putFloat("t1_y", loc.last() + it.height / 2f)
            windowManager.removeView(it)
            target1View = null
        }
        target2View?.let {
            val loc = IntArray(2)
            it.getLocationOnScreen(loc)
            prefs.putFloat("t2_x", loc.first() + it.width / 2f)
            prefs.putFloat("t2_y", loc.last() + it.height / 2f)
            windowManager.removeView(it)
            target2View = null
        }
        prefs.apply()
    }

    private fun makeDraggable(view: View, params: WindowManager.LayoutParams, onClick: (() -> Unit)?) {
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - initialTouchX).toInt()
                    params.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager.updateViewLayout(if (view.parent == floatingView) floatingView else view, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (abs(event.rawX - initialTouchX) < 10 && abs(event.rawY - initialTouchY) < 10) {
                        onClick?.invoke()
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun createStyledButton(label: String, hexColor: String): TextView {
        return TextView(this).apply {
            text = label
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            textSize = 14f
            setPadding(16, 20, 16, 20)
            background = GradientDrawable().apply {
                setColor(Color.parseColor(hexColor))
                cornerRadius = 22f
            }
        }
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        hideAndSaveTargets()
        if (::floatingView.isInitialized) windowManager.removeView(floatingView)
    }
}
