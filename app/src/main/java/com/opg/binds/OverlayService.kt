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
