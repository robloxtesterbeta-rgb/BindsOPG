package com.opg.binds

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import android.widget.*
import java.io.File
import kotlin.math.abs

class OverlayService : Service() {

    companion object {
        var isRunning = false
    }

    data class BindItem(
        val text: String,
        val weaponSlot: Int = 0
    )

    private lateinit var windowManager: WindowManager
    private lateinit var floatingView: LinearLayout
    private lateinit var panelLayout: LinearLayout

    private var target1View: TextView? = null
    private var target2View: TextView? = null
    private var target3View: TextView? = null
    private var target4View: TextView? = null

    private val gosBinds = listOf(
        BindItem("By 1x1x1x1_Imback666888 and KZ_Kofeechka THANKS YOU."),
        BindItem("/Do Снял БРС-3 с пояса и надел на человека напротив и понес в позе лебедя."),
        BindItem("/Do закинул человека в машину на заднее сиденье."),
        BindItem("/Do швырнул нарушителя в комнату \"Временное задержания преступников\"."),
        BindItem("/Do Положил обратно БРС-3 на пояс."),
        BindItem("/Do ударил дубинкой человека на против"),
        BindItem("/Do ударил человека на против и после чего снял с пояса БРС-3 и надел человека в позе лебедя.")
    )

    private val weaponBinds = listOf(
        BindItem("Достал оружие из кобуры и перевел в бг.", weaponSlot = 3),
        BindItem("достал оружие из спины и перевел в бг.", weaponSlot = 4),
        BindItem("Убрал оружие в кобуру.", weaponSlot = 3),
        BindItem("Убрал оружие за спину.", weaponSlot = 4)
    )

    private val kinologBinds = listOf(
        BindItem("/me надел на руки стерильные резиновые перчатки"),
        BindItem("/me приступил к тщательному визуальному осмотру вещей и содержимого на наличие запрещенных веществ"),
        BindItem("/do В удостоверении написано: МВД России | Кинологическая служба | Звание: Лейтенант полиции"),
        BindItem("/do Перчатки надеты на руки сотрудника."),
        BindItem("/do Сотрудник внимательно проверяет карманы, сумки и скрытые полости."),
        BindItem("/do обнаружил запрещенные вещества при досмотре?"),
        BindItem("Здравия желаю! Лейтенант полиции, кинолог МВД. Проводится проверка, оставайтесь на месте."),
        BindItem("Всего доброго, не нарушайте.")
    )

    private val antiKidsBinds = listOf(
        BindItem("(( Открывай правила проекта, пункт 1.2 — это НРП-аксессуары, а форма и авто системно доступны в раздевалке обычного МВД без набора. Учи правила, прежде чем пугать. ))"),
        BindItem("(( Жду жалобу на форуме, удачи. ))"),
        BindItem("dragon4ikkk1")
    )
    private val ukBinds = listOf(
    BindItem("УК РФ Ст. 105 — Убийство"),
    BindItem("УК РФ Ст. 105 ч.2 — Убийство при отягчающих обстоятельствах"),
    BindItem("УК РФ Ст. 111 — Умышленное причинение тяжкого вреда здоровью"),
    BindItem("УК РФ Ст. 112 — Умышленное причинение средней тяжести вреда здоровью"),
    BindItem("УК РФ Ст. 115 — Умышленное причинение легкого вреда здоровью"),
    BindItem("УК РФ Ст. 116 — Побои"),
    BindItem("УК РФ Ст. 119 — Угроза убийством или причинением тяжкого вреда"),
    BindItem("УК РФ Ст. 122 — Заражение ВИЧ-инфекцией"),
    BindItem("УК РФ Ст. 125 — Оставление в опасности"),
    BindItem("УК РФ Ст. 126 — Похищение человека"),
    BindItem("УК РФ Ст. 127 — Незаконное лишение свободы"),
    BindItem("УК РФ Ст. 158 — Кража"),
    BindItem("УК РФ Ст. 159 — Мошенничество"),
    BindItem("УК РФ Ст. 160 — Присвоение или растрата"),
    BindItem("УК РФ Ст. 161 — Грабеж"),
    BindItem("УК РФ Ст. 162 — Разбой"),
    BindItem("УК РФ Ст. 163 — Вымогательство"),
    BindItem("УК РФ Ст. 166 — Угон транспортного средства"),
    BindItem("УК РФ Ст. 167 — Умышленное уничтожение или повреждение имущества"),
    BindItem("УК РФ Ст. 205 — Террористический акт"),
    BindItem("УК РФ Ст. 206 — Захват заложника"),
    BindItem("УК РФ Ст. 208 — Организация незаконного вооруженного формирования"),
    BindItem("УК РФ Ст. 210 — Организация преступного сообщества (ОПГ)"),
    BindItem("УК РФ Ст. 213 — Хулиганство (с применением оружия)"),
    BindItem("УК РФ Ст. 222 — Незаконное хранение/ношение оружия"),
    BindItem("УК РФ Ст. 222.1 — Незаконное хранение взрывчатых веществ"),
    BindItem("УК РФ Ст. 223 — Незаконное изготовление оружия"),
    BindItem("УК РФ Ст. 226 — Хищение либо вымогательство оружия"),
    BindItem("УК РФ Ст. 228 — Незаконное хранение наркотических средств"),
    BindItem("УК РФ Ст. 228.1 — Сбыт наркотических веществ"),
    BindItem("УК РФ Ст. 228.3 — Незаконное приобретение/хранение прекурсоров"),
    BindItem("УК РФ Ст. 229 — Хищение наркотических средств"),
    BindItem("УК РФ Ст. 238 — Производство/сбыт товаров, не отвечающих требованиям безопасности"),
    BindItem("УК РФ Ст. 264 — Нарушение ПДД лицом, подвергнутым административному наказанию"),
    BindItem("УК РФ Ст. 264.1 — Управление ТС в состоянии опьянения (повторно)"),
    BindItem("УК РФ Ст. 275 — Государственная измена"),
    BindItem("УК РФ Ст. 277 — Посягательство на жизнь государственного деятеля"),
    BindItem("УК РФ Ст. 281 — Диверсия"),
    BindItem("УК РФ Ст. 290 — Получение взятки"),
    BindItem("УК РФ Ст. 291 — Дача взятки"),
    BindItem("УК РФ Ст. 291.1 — Посредничество во взяточничестве"),
    BindItem("УК РФ Ст. 306 — Заведомо ложный донос"),
    BindItem("УК РФ Ст. 307 — Заведомо ложные показания"),
    BindItem("УК РФ Ст. 313 — Побег из места лишения свободы"),
    BindItem("УК РФ Ст. 317 — Посягательство на жизнь сотрудника правоохранительных органов"),
    BindItem("УК РФ Ст. 318 — Применение насилия в отношении представителя власти"),
    BindItem("УК РФ Ст. 319 — Оскорбление представителя власти"),
    BindItem("УК РФ Ст. 328 — Уклонение от прохождения военной службы"),
    BindItem("УК РФ Ст. 330 — Самоуправство"),
    BindItem("УК РФ Ст. 19.3 — Неподчинение законному требованию сотрудника МВД/ФСБ"),
    BindItem("УК РФ Ст. 20.1 — Мелкое хулиганство (если квалифицируется как уголовное)")
)
    private val koapBinds = listOf(
    BindItem("КоАП РФ Ст. 12.1 ч.1 — Управление ТС, не зарегистрированным в установленном порядке"),
    BindItem("КоАП РФ Ст. 12.3 ч.2 — Управление ТС без документов (страховки, прав)"),
    BindItem("КоАП РФ Ст. 12.5 ч.1 — Управление ТС при наличии неисправностей"),
    BindItem("КоАП РФ Ст. 12.5 ч.3.1 — Управление ТС со стеклами, светопропускание которых не соответствует требованиям (тонировка)"),
    BindItem("КоАП РФ Ст. 12.6 — Нарушение правил применения ремней безопасности"),
    BindItem("КоАП РФ Ст. 12.7 ч.1 — Управление ТС без права управления (без ВУ)"),
    BindItem("КоАП РФ Ст. 12.7 ч.3 — Передача управления лицу, не имеющему права управления"),
    BindItem("КоАП РФ Ст. 12.8 ч.1 — Управление ТС в состоянии опьянения"),
    BindItem("КоАП РФ Ст. 12.8 ч.3 — Управление ТС в состоянии опьянения без прав"),
    BindItem("КоАП РФ Ст. 12.9 ч.1 — Превышение скорости на 10-20 км/ч"),
    BindItem("КоАП РФ Ст. 12.9 ч.2 — Превышение скорости на 20-40 км/ч"),
    BindItem("КоАП РФ Ст. 12.9 ч.3 — Превышение скорости на 40-60 км/ч"),
    BindItem("КоАП РФ Ст. 12.9 ч.4 — Превышение скорости на 60 км/ч и более"),
    BindItem("КоАП РФ Ст. 12.10 ч.1 — Пересечение железнодорожного переезда"),
    BindItem("КоАП РФ Ст. 12.11 ч.1 — Движение по автомагистрали на ТС, скорость которого менее 40 км/ч"),
    BindItem("КоАП РФ Ст. 12.12 ч.1 — Проезд на запрещающий сигнал светофора"),
    BindItem("КоАП РФ Ст. 12.12 ч.2 — Невыполнение требования об остановке перед стоп-линией"),
    BindItem("КоАП РФ Ст. 12.13 ч.2 — Невыполнение требования уступить дорогу"),
    BindItem("КоАП РФ Ст. 12.14 ч.1 — Невыполнение требования подать сигнал перед началом движения"),
    BindItem("КоАП РФ Ст. 12.15 ч.1 — Нарушение правил расположения ТС на проезжей части"),
    BindItem("КоАП РФ Ст. 12.15 ч.4 — Выезд на полосу встречного движения"),
    BindItem("КоАП РФ Ст. 12.15 ч.5 — Повторный выезд на встречку"),
    BindItem("КоАП РФ Ст. 12.16 ч.1 — Несоблюдение требований знаков или разметки"),
    BindItem("КоАП РФ Ст. 12.16 ч.3 — Движение во встречном направлении по дороге с односторонним движением"),
    BindItem("КоАП РФ Ст. 12.17 ч.1 — Непредоставление преимущества спецтранспорту"),
    BindItem("КоАП РФ Ст. 12.19 ч.1 — Нарушение правил остановки и стоянки"),
    BindItem("КоАП РФ Ст. 12.19 ч.2 — Нарушение правил остановки в местах для инвалидов"),
    BindItem("КоАП РФ Ст. 12.21 ч.1 — Нарушение правил перевозки грузов"),
    BindItem("КоАП РФ Ст. 12.23 ч.1 — Нарушение правил перевозки людей"),
    BindItem("КоАП РФ Ст. 12.24 ч.1 — Легкий вред здоровью при ДТП"),
    BindItem("КоАП РФ Ст. 12.24 ч.2 — Средний вред здоровью при ДТП"),
    BindItem("КоАП РФ Ст. 12.25 ч.1 — Невыполнение требования об остановке ТС"),
    BindItem("КоАП РФ Ст. 12.25 ч.2 — Невыполнение требования о предоставлении ТС"),
    BindItem("КоАП РФ Ст. 12.26 ч.1 — Отказ от медицинского освидетельствования"),
    BindItem("КоАП РФ Ст. 12.27 ч.1 — Невыполнение обязанностей в связи с ДТП"),
    BindItem("КоАП РФ Ст. 12.27 ч.2 — Оставление места ДТП"),
    BindItem("КоАП РФ Ст. 12.29 ч.1 — Нарушение ПДД пешеходом"),
    BindItem("КоАП РФ Ст. 12.30 ч.1 — Нарушение ПДД пешеходом, создавшее помехи"),
    BindItem("КоАП РФ Ст. 12.31 — Выпуск на линию неисправного ТС"),
    BindItem("КоАП РФ Ст. 12.32 — Допуск к управлению водителя в состоянии опьянения"),
    BindItem("КоАП РФ Ст. 12.33 — Повреждение дорог или технических средств"),
    BindItem("КоАП РФ Ст. 12.35 — Незаконное ограничение прав на управление ТС"),
    BindItem("КоАП РФ Ст. 12.36 — Остановка/стоянка на тротуаре или газоне"),
    BindItem("КоАП РФ Ст. 19.3 — Неповиновение законному распоряжению сотрудника полиции"),
    BindItem("КоАП РФ Ст. 20.1 — Мелкое хулиганство"),
    BindItem("КоАП РФ Ст. 20.2 — Нарушение установленного порядка организации митинга"),
    BindItem("КоАП РФ Ст. 20.20 — Распитие алкоголя в общественных местах"),
    BindItem("КоАП РФ Ст. 20.21 — Появление в общественном месте в состоянии опьянения"),
    BindItem("КоАП РФ Ст. 20.22 — Нахождение несовершеннолетних в состоянии опьянения"),
    BindItem("КоАП РФ Ст. 20.25 — Уклонение от исполнения административного наказания")
)
    override fun onBind(intent: Intent?): IBinder? = null

override fun onCreate() {
    super.onCreate()
    isRunning = true
    windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    val prefs = getSharedPreferences("gos_prefs", Context.MODE_PRIVATE)

    val panelWidthDp = prefs.getFloat("win_size", 290f).toInt()
    val btnSizeDp = prefs.getFloat("btn_size", 52f).toInt()
    val btnShape = prefs.getInt("btn_shape", 0)
    val btnTone = prefs.getFloat("btn_tone", 0.15f)
    val winTone = prefs.getFloat("win_tone", 0.08f)

    val btnBgColor = interpolateGray(btnTone, 240)
    val btnTextColor = if (btnTone > 0.55f) Color.BLACK else Color.WHITE
    val winBgColor = interpolateGray(winTone, 238)
    val winTextColor = if (winTone > 0.55f) Color.BLACK else Color.WHITE
    val cardItemColor = if (winTone > 0.55f) Color.parseColor("#22000000") else Color.parseColor("#22FFFFFF")
    val selectedItemColor = if (winTone > 0.55f) Color.parseColor("#55000000") else Color.parseColor("#55FFFFFF")
    val borderColor = if (winTone > 0.55f) Color.BLACK else Color.WHITE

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
        x = 80
        y = 180
    }

    floatingView = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }

    val btnPx = dpToPx(btnSizeDp)
    val cornerRad = when (btnShape) {
        1 -> btnPx / 2f
        2 -> dpToPx(12).toFloat()
        else -> btnPx / 2f
    }
    val btnWidth = if (btnShape == 0) (btnPx * 1.65f).toInt() else btnPx

    val toggleBtn = TextView(this).apply {
        gravity = Gravity.CENTER
        textSize = 13f
        setTextColor(btnTextColor)
        layoutParams = LinearLayout.LayoutParams(btnWidth, btnPx)

        val customFile = File(filesDir, "custom_btn.png")
        if (customFile.exists()) {
            val bmp = BitmapFactory.decodeFile(customFile.absolutePath)
            if (bmp != null) {
                text = ""
                background = BitmapDrawable(resources, getRoundedBitmap(bmp, btnWidth, btnPx, cornerRad))
            } else {
                text = "ГОС"
                background = makeShapeDrawable(btnBgColor, cornerRad, borderColor)
            }
        } else {
            text = "ГОС"
            background = makeShapeDrawable(btnBgColor, cornerRad, borderColor)
        }
    }

    panelLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        visibility = View.GONE
        setPadding(20, 20, 20, 20)
        background = makeShapeDrawable(winBgColor, 32f, borderColor)
        layoutParams = LinearLayout.LayoutParams(dpToPx(panelWidthDp), ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    val tabsScroll = HorizontalScrollView(this).apply {
        isHorizontalScrollBarEnabled = false
    }
    val tabsRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }

    val tabNames = listOf("ГОС", "Оружие", "Кинолог", "Детишки", "УК РФ", "КоАП", "Setting")
    val tabButtons = mutableListOf<TextView>()

    tabNames.forEachIndexed { idx, name ->
        val tBtn = TextView(this).apply {
            text = name
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(24, 14, 24, 14)
            setTextColor(if (idx == 0) Color.BLACK else Color.WHITE)
            background = GradientDrawable().apply {
                setColor(if (idx == 0) Color.WHITE else Color.parseColor("#2B2B2B"))
                cornerRadius = 20f
            }
        }
        tabButtons.add(tBtn)
        tabsRow.addView(tBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            marginEnd = 8
        })
    }
    tabsScroll.addView(tabsRow)

    val searchBox = EditText(this).apply {
        hint = "Поиск (нарко, оружие, встречка...)"
        setHintTextColor(Color.GRAY)
        setTextColor(winTextColor)
        textSize = 13f
        visibility = View.GONE
        setPadding(20, 14, 20, 14)
        background = GradientDrawable().apply {
            setColor(cardItemColor)
            cornerRadius = 18f
            setStroke(2, Color.GRAY)
        }
    }
        val bindsScroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(220))
        }
        val bindsContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        bindsScroll.addView(bindsContainer)

        var currentCategoryIndex = 0
        var selectedBind: BindItem = gosBinds.first()

        fun renderBindsList(filter: String = "") {
            bindsContainer.removeAllViews()
            val sourceList = when (currentCategoryIndex) {
                0 -> gosBinds
                1 -> weaponBinds
                2 -> kinologBinds
                3 -> antiKidsBinds
                4 -> ukBinds
                5 -> koapBinds
                else -> emptyList()
            }
            val filtered = if (filter.isBlank()) sourceList else sourceList.filter {
                it.text.contains(filter, ignoreCase = true)
            }
            if (filtered.isNotEmpty() && filtered.none { it.text == selectedBind.text }) {
                selectedBind = filtered.first()
            }
            val itemViews = mutableListOf<TextView>()
            filtered.forEach { item ->
                val isSel = item.text == selectedBind.text
                val tv = TextView(this).apply {
                    text = item.text
                    setTextColor(winTextColor)
                    textSize = 12.5f
                    setPadding(18, 14, 18, 14)
                    background = GradientDrawable().apply {
                        setColor(if (isSel) selectedItemColor else cardItemColor)
                        cornerRadius = 18f
                    }
                    setOnClickListener {
                        selectedBind = item
                        itemViews.forEach { v -> (v.background as GradientDrawable).setColor(cardItemColor) }
                        (background as GradientDrawable).setColor(selectedItemColor)
                    }
                }
                itemViews.add(tv)
                bindsContainer.addView(tv, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    topMargin = 8
                })
            }
        }

        searchBox.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                renderBindsList(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        val yeBtn = TextView(this).apply {
            text = "Ye"
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            textSize = 15f
            setPadding(16, 18, 16, 18)
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = 20f
            }
            setOnClickListener {
                val x1 = prefs.getFloat("t1_x", 0f)
                val y1 = prefs.getFloat("t1_y", 0f)
                val x2 = prefs.getFloat("t2_x", 0f)
                val y2 = prefs.getFloat("t2_y", 0f)
                val delay = prefs.getFloat("click_delay", 60f).toLong()

                val extraX = when (selectedBind.weaponSlot) {
                    3 -> prefs.getFloat("t3_x", 0f)
                    4 -> prefs.getFloat("t4_x", 0f)
                    else -> 0f
                }
                val extraY = when (selectedBind.weaponSlot) {
                    3 -> prefs.getFloat("t3_y", 0f)
                    4 -> prefs.getFloat("t4_y", 0f)
                    else -> 0f
                }

                AutoClickService.instance?.executeBind(
                    selectedBind.text, x1, y1, x2, y2, delay, extraX, extraY
                )
            }
        }

        val bindsPage = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(searchBox, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 10 })
            addView(bindsScroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(210)).apply { topMargin = 8 })
            addView(yeBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 12 })
        }

        val settingsPage = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }

        val setup1Btn = createSettingBtn("Настроить 1 (Ввод чата)") { showTargetCircle(1, layoutType) }
        val setup2Btn = createSettingBtn("Настроить 2 (Отправка)") { showTargetCircle(2, layoutType) }
        val setup3Btn = createSettingBtn("Настроить 3 (Кобура)") { showTargetCircle(3, layoutType) }
        val setup4Btn = createSettingBtn("Настроить 4 (Спина)") { showTargetCircle(4, layoutType) }

        val okBtn = TextView(this).apply {
            text = "OK (Сохранить и скрыть)"
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            textSize = 13f
            setPadding(14, 16, 14, 16)
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = 18f
            }
            setOnClickListener {
                hideAndSaveTargets()
                Toast.makeText(this@OverlayService, "Все 4 точки сохранены!", Toast.LENGTH_SHORT).show()
            }
        }

        settingsPage.addView(setup1Btn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 10 })
        settingsPage.addView(setup2Btn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 8 })
        settingsPage.addView(setup3Btn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 8 })
        settingsPage.addView(setup4Btn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 8 })
        settingsPage.addView(okBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = 14 })

        tabButtons.forEachIndexed { idx, btn ->
            btn.setOnClickListener {
                tabButtons.forEach { b ->
                    (b.background as GradientDrawable).setColor(Color.parseColor("#2B2B2B"))
                    b.setTextColor(Color.WHITE)
                }
                (btn.background as GradientDrawable).setColor(Color.WHITE)
                btn.setTextColor(Color.BLACK)

                if (idx == 6) {
                    bindsPage.visibility = View.GONE
                    settingsPage.visibility = View.VISIBLE
                    updatePanelFocusable(params, false)
                } else {
                    settingsPage.visibility = View.GONE
                    bindsPage.visibility = View.VISIBLE
                    currentCategoryIndex = idx
                    searchBox.setText("")
                    val showSearch = (idx == 4 || idx == 5)
                    searchBox.visibility = if (showSearch) View.VISIBLE else View.GONE
                    updatePanelFocusable(params, showSearch)
                    renderBindsList("")
                }
            }
        }

        renderBindsList("")

        panelLayout.addView(tabsScroll)
        panelLayout.addView(bindsPage)
        panelLayout.addView(settingsPage)

        floatingView.addView(toggleBtn)
        floatingView.addView(panelLayout)

        makeDraggable(toggleBtn, params) {
            val opening = panelLayout.visibility != View.VISIBLE
            panelLayout.visibility = if (opening) View.VISIBLE else View.GONE
            if (!opening) updatePanelFocusable(params, false)
        }

        windowManager.addView(floatingView, params)
    }

    private fun updatePanelFocusable(params: WindowManager.LayoutParams, focusable: Boolean) {
        params.flags = if (focusable) {
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
        } else {
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        }
        if (::floatingView.isInitialized) {
            windowManager.updateViewLayout(floatingView, params)
        }
    }

    private fun showTargetCircle(index: Int, layoutType: Int) {
        val existing = when (index) {
            1 -> target1View
            2 -> target2View
            3 -> target3View
            4 -> target4View
            else -> null
        }
        if (existing != null) return

        val prefs = getSharedPreferences("gos_prefs", Context.MODE_PRIVATE)
        val label = when (index) {
            3 -> "3К"
            4 -> "4С"
            else -> "$index"
        }
        val circle = TextView(this).apply {
            text = label
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            textSize = 14f
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#CCFF1744"))
                setStroke(4, Color.WHITE)
            }
        }

        val tParams = WindowManager.LayoutParams(
            dpToPx(44), dpToPx(44), layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = prefs.getFloat("t${index}_x", (150 + index * 70).toFloat()).toInt()
            y = prefs.getFloat("t${index}_y", 380f).toInt()
        }

        makeDraggable(circle, tParams, null)
        windowManager.addView(circle, tParams)
        when (index) {
            1 -> target1View = circle
            2 -> target2View = circle
            3 -> target3View = circle
            4 -> target4View = circle
        }
    }

    private fun hideAndSaveTargets() {
        val prefs = getSharedPreferences("gos_prefs", Context.MODE_PRIVATE).edit()
        listOf(1 to target1View, 2 to target2View, 3 to target3View, 4 to target4View).forEach { (idx, view) ->
            view?.let {
                val loc = IntArray(2)
                it.getLocationOnScreen(loc)
                prefs.putFloat("t${idx}_x", loc.first() + it.width / 2f)
                prefs.putFloat("t${idx}_y", loc.last() + it.height / 2f)
                windowManager.removeView(it)
            }
        }
        target1View = null
        target2View = null
        target3View = null
        target4View = null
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

    private fun createSettingBtn(label: String, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            textSize = 12.5f
            setPadding(14, 14, 14, 14)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#2B2B2B"))
                cornerRadius = 16f
            }
            setOnClickListener { onClick() }
        }
    }

    private fun interpolateGray(tone: Float, alpha: Int): Int {
        val v = (tone.coerceIn(0f, 1f) * 255).toInt()
        return Color.argb(alpha, v, v, v)
    }

    private fun makeShapeDrawable(bgColor: Int, radius: Float, strokeColor: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(bgColor)
            cornerRadius = radius
            setStroke(2, strokeColor)
        }
    }

    private fun getRoundedBitmap(src: Bitmap, targetW: Int, targetH: Int, radius: Float): Bitmap {
        val output = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val shader = BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        val matrix = Matrix()
        val scale = maxOf(targetW.toFloat() / src.width, targetH.toFloat() / src.height)
        matrix.setScale(scale, scale)
        shader.setLocalMatrix(matrix)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader = shader }
        canvas.drawRoundRect(RectF(0f, 0f, targetW.toFloat(), targetH.toFloat()), radius, radius, paint)
        return output
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        hideAndSaveTargets()
        if (::floatingView.isInitialized) windowManager.removeView(floatingView)
    }
}
