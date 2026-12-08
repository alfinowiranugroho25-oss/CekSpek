package com.venoo.cekspek

import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.hardware.Sensor
import android.hardware.SensorManager
import android.nfc.NfcAdapter
import android.opengl.*
import android.os.*
import android.util.DisplayMetrics
import android.view.*
import android.widget.*
import kotlin.math.sqrt

class MainActivity : Activity() {
    private lateinit var prefs: SharedPreferences
    private val lang get() = prefs.getString("lang", "en_us")!!
    private val dark get() = prefs.getBoolean("dark", false)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private val K = "app|device|cpu|gpu|ram|storage|screen|sensor|android|battery|info|settings|credits|version|appname|madeby|language|theme|light|dark|close|cores|freq|total|free|type|res|size|hz|gyro|hw|sw|none|nfc|on|off|fp|yes|no|level|temp|volt|current|cap|tech|health|status|chg|dis|patch|brand|tests|t_gyro|t_touch|t_lat|t_color|t_spk|t_ear|about".split("|")
    private val EN = "SpekKu|Device|CPU|GPU|RAM|Storage|Display|Sensors & Features|Android|Battery|App info|Settings|Credits|Version|App name|Made by|Language|Theme|Light|Dark|Close|Cores|Max freq|Total|Free|Type|Resolution|Size|Refresh rate|Gyroscope|Hardware|Software (virtual)|None|NFC|On|Off|Fingerprint|Yes|No|Level|Temperature|Voltage|Current|Capacity|Technology|Health|Status|Charging|Discharging|Security patch|Brand|Function Tests|Gyro test|Touch & dead zone|Touch latency|Color test|Loudspeaker|Earpiece speaker|SpekKu was founded on 8 December 2026 by Venoo to make checking a phone's specifications easy, without digging through the settings one by one."
    private val L = mapOf(
        "en_us" to EN.split("|"),
        "en_uk" to EN.replace("|Theme|", "|Colour theme|").replace("Color test", "Colour test").split("|"),
        "id" to "SpekKu|Perangkat|CPU|GPU|RAM|Penyimpanan|Layar|Sensor & Fitur|Android|Baterai|Info aplikasi|Pengaturan|Kredit|Versi|Nama aplikasi|Dibuat oleh|Bahasa|Tema|Terang|Gelap|Tutup|Inti|Frek. maks|Total|Sisa|Tipe|Resolusi|Ukuran|Refresh rate|Giroskop|Hardware|Software (virtual)|Tidak ada|NFC|Aktif|Mati|Sidik jari|Ada|Tidak|Level|Suhu|Voltase|Arus|Kapasitas|Teknologi|Kesehatan|Status|Mengisi|Tidak mengisi|Patch keamanan|Merek|Tes Fungsi|Tes gyro|Sentuh & area mati|Respons sentuh|Tes warna|Speaker luar|Speaker atas (telepon)|SpekKu didirikan pada 8 Desember 2026 oleh Venoo untuk mempermudah pengecekan spesifikasi HP tanpa harus mengecek satu per satu di pengaturan.".split("|"),
        "jv" to "SpekKu|Piranti|CPU|GPU|RAM|Panyimpenan|Layar|Sensor lan Fitur|Android|Baterai|Info aplikasi|Setelan|Kredit|Versi|Jeneng aplikasi|Digawe dening|Basa|Tema|Padhang|Peteng|Tutup|Inti|Frek. maks|Total|Turah|Jinis|Resolusi|Ukuran|Refresh rate|Giroskop|Hardware|Software (virtual)|Ora ana|NFC|Urip|Mati|Sidik driji|Ana|Ora|Level|Suhu|Voltase|Arus|Kapasitas|Teknologi|Kesehatan|Status|Ngisi|Ora ngisi|Patch keamanan|Merek|Tes Fungsi|Tes gyro|Demek & area mati|Respon demek|Tes werna|Speaker njaba|Speaker ndhuwur (telpon)|SpekKu diadegake tanggal 8 Desember 2026 dening Venoo kanggo nggampangake ngecek spesifikasi HP tanpa kudu ngecek siji-siji ing setelan.".split("|"))
    private fun t(k: String): String { val i = K.indexOf(k); return (L[lang] ?: L["en_us"]!!).getOrNull(i) ?: L["en_us"]!![i] }

    private val bgTop get() = if (dark) 0xFF1C1C1F.toInt() else 0xFFFFFFFF.toInt()
    private val bgBot get() = if (dark) 0xFF0F0F11.toInt() else 0xFFEEF1EF.toInt()
    private val cardC get() = if (dark) 0xFF232326.toInt() else 0xFFFFFFFF.toInt()
    private val txt get() = if (dark) 0xFFF0F0F0.toInt() else 0xFF1E2522.toInt()
    private val g1 = 0xFF8EE0A0.toInt()
    private val g2 = 0xFF2E9E50.toInt()

    private var battBody: TextView? = null
    private val h = Handler(Looper.getMainLooper())
    private val tick = object : Runnable { override fun run() { battBody?.text = sp(batt()); h.postDelayed(this, 2000) } }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        prefs = getSharedPreferences("cfg", MODE_PRIVATE)
        window.statusBarColor = bgTop; window.navigationBarColor = bgBot
        if (!dark) window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        val root = LinearLayout(this).apply { orientation = 1
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(bgTop, bgBot)) }
        val head = FrameLayout(this).apply { setPadding(dp(16), dp(18), dp(6), dp(10)) }
        head.addView(TextView(this).apply { text = t("app"); textSize = 27f; setTextColor(if (dark) g1 else g2); typeface = Typeface.create("sans-serif-black", Typeface.NORMAL); letterSpacing = 0.02f; gravity = Gravity.CENTER },
            FrameLayout.LayoutParams(-1, -2, Gravity.CENTER))
        head.addView(TextView(this).apply { text = "☰"; textSize = 24f; setTextColor(if (dark) g1 else g2); setPadding(dp(12), 0, dp(12), 0)
            setOnClickListener { showMenu(it) } }, FrameLayout.LayoutParams(-2, -2, Gravity.END or Gravity.CENTER_VERTICAL))
        root.addView(head)
        val col = LinearLayout(this).apply { orientation = 1; setPadding(dp(10), 0, dp(10), dp(16)) }
        root.addView(ScrollView(this).apply { addView(col) }, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        col.addView(card(t("device"), deviceInfo(), true, "📱"))
        col.addView(TextView(this).apply { text = "⚡  " + t("tests"); textSize = 16f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE); gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, dp(14)); background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(g1, g2)).apply { cornerRadius = dp(28).toFloat() }
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(4), dp(6), dp(4), dp(6)) }; setOnClickListener { testMenu() } })
        col.addView(row(card(t("cpu"), cpuInfo(), false, "⚙️", badge(chip[0], chipColor())), gpuCard()))
        col.addView(row(card(t("ram"), ramInfo(), false, "🧩"), card(t("storage"), storageInfo(), false, "💾")))
        col.addView(card(t("screen"), screenInfo(), false, "🖥️", PhoneSize(this, inches(), if (dark) g1 else g2, resources.displayMetrics.density)))
        col.addView(card(t("sensor"), sensorInfo(), false, "📡"))
        val bc = card(t("battery"), batt(), false, "🔋"); battBody = bc.getChildAt(1) as TextView
        col.addView(row(card(t("android"), androidInfo(), false, "🤖"), bc, 0.8f, 1.2f))
    }
    override fun onResume() { super.onResume(); h.post(tick) }
    override fun onPause() { super.onPause(); h.removeCallbacks(tick) }

    private fun card(title: String, body: String, hero: Boolean = false, icon: String = "", extra: View? = null) = LinearLayout(this).apply {
        orientation = 1; setPadding(dp(14), dp(12), dp(14), dp(14)); elevation = dp(2).toFloat()
        background = GradientDrawable(GradientDrawable.Orientation.TL_BR, if (hero) intArrayOf(g1, g2) else intArrayOf(cardC, cardC)).apply {
            cornerRadius = dp(16).toFloat(); if (!hero) setStroke(dp(1), if (dark) 0x22FFFFFF else 0x14000000) }
        addView(TextView(context).apply { text = if (icon.isEmpty()) title else "$icon  $title"; textSize = 13f; typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD); letterSpacing = 0.04f; setTextColor(if (hero) Color.WHITE else if (dark) g1 else g2) })
        extra?.let { addView(it) }
        addView(TextView(context).apply { text = sp(body); textSize = if (hero) 15f else 13.5f; setTextColor(if (hero) Color.WHITE else txt); setPadding(0, dp(6), 0, 0); setLineSpacing(0f, 1.15f); typeface = Typeface.create(if (hero) "sans-serif-medium" else "sans-serif", Typeface.NORMAL) })
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(4), dp(5), dp(4), dp(5)) }
    }
    private fun row(a: View, b: View, wa: Float = 1f, wb: Float = 1f) = LinearLayout(this).apply {
        addView(a, LinearLayout.LayoutParams(0, -1, wa).apply { setMargins(dp(4), dp(5), dp(4), dp(5)) })
        addView(b, LinearLayout.LayoutParams(0, -1, wb).apply { setMargins(dp(4), dp(5), dp(4), dp(5)) })
    }

    private fun gb(b: Long) = b / 1073741824.0
    private fun f1(d: Double) = String.format(java.util.Locale.US, "%.1f", d)
    private fun readL(p: String) = try { java.io.File(p).readText().trim().toLong() } catch (e: Exception) { 0L }

    private fun deviceInfo() = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}\n${t("brand")}: ${Build.BRAND} • ${Build.DEVICE}\nBuild: ${Build.DISPLAY}"

    private fun prop(k: String) = try { Class.forName("android.os.SystemProperties").getMethod("get", String::class.java).invoke(null, k) as String } catch (e: Exception) { "" }
    private val DB = "mt6739|MT6739|28;mt6761|Helio A22|12;mt6762|Helio P22 / G25|12;mt6765|Helio G35 / P35|12;mt6768|Helio G80 / P65|12;mt6769|Helio G85 / G88|12;mt6771|Helio P60 / P70|12;mt6779|Helio P90|12;mt6781|Helio G96|12;mt6785|Helio G90T / G95|12;mt6789|Helio G99|6;mt6833|Dimensity 700|7;mt6835|Dimensity 6100+|6;mt6853|Dimensity 720|7;mt6855|Dimensity 7020 / 930|6;mt6873|Dimensity 800|7;mt6877|Dimensity 900 / 1080|6;mt6886|Dimensity 7200|4;mt6893|Dimensity 1200|6;mt6895|Dimensity 8100|5;mt6897|Dimensity 8300|4;mt6983|Dimensity 9000|4;mt6985|Dimensity 9200|4;mt6989|Dimensity 9300|4;mt6991|Dimensity 9400|3;sm8750|Snapdragon 8 Elite|3;sm8650|Snapdragon 8 Gen 3|4;sm8550|Snapdragon 8 Gen 2|4;sm8475|Snapdragon 8+ Gen 1|4;sm8450|Snapdragon 8 Gen 1|4;sm8350|Snapdragon 888|5;sm8250|Snapdragon 865|7;sm8150|Snapdragon 855|7;sm7675|Snapdragon 7+ Gen 3|4;sm7550|Snapdragon 7 Gen 3|4;sm7475|Snapdragon 7+ Gen 2|4;sm7450|Snapdragon 7 Gen 1|4;sm7435|Snapdragon 7s Gen 2|4;sm7325|Snapdragon 778G|6;sm7225|Snapdragon 750G|8;sm7150|Snapdragon 730 / 732G|8;sm7125|Snapdragon 720G|8;sm6450|Snapdragon 6 Gen 1|4;sm6375|Snapdragon 695|6;sm6225|Snapdragon 680|6;sm6150|Snapdragon 675|11;sm6125|Snapdragon 665|11;sm6115|Snapdragon 662|11;sm4450|Snapdragon 4 Gen 2|4;sm4375|Snapdragon 4 Gen 1|6;sm4350|Snapdragon 480|8;sdm660|Snapdragon 660|14;sdm636|Snapdragon 636|14;sdm450|Snapdragon 450|14;sdm439|Snapdragon 439|12;msm8953|Snapdragon 625|14;msm8937|Snapdragon 430|28;pineapple|Snapdragon 8 Gen 3|4;kalama|Snapdragon 8 Gen 2|4;taro|Snapdragon 8 Gen 1|4;kona|Snapdragon 865|7;msmnile|Snapdragon 855|7;ums9230|Unisoc T606 / T612 / T616|12;ums9620|Unisoc T760|6;ums512|Unisoc T610 / T618|12;ums312|Unisoc T310|12;sc9863a|Unisoc SC9863A|28;exynos2200|Exynos 2200|4;s5e9925|Exynos 2200|4;exynos1380|Exynos 1380|5;s5e8835|Exynos 1380|5;exynos1330|Exynos 1330|5;s5e8535|Exynos 1330|5;exynos1280|Exynos 1280|5;s5e8825|Exynos 1280|5;exynos9611|Exynos 9611|10;exynos850|Exynos 850|8;zuma|Google Tensor G3|4;gs201|Google Tensor G2|5;gs101|Google Tensor|5".split(";").map { it.split("|") }
    private val chip: List<String> by lazy {
        val cands = listOf(if (Build.VERSION.SDK_INT >= 31) Build.SOC_MODEL else "", prop("ro.soc.model"), prop("ro.hardware.chipname"), prop("ro.board.platform"), Build.HARDWARE)
            .map { it.lowercase().trim() }.filter { it.isNotEmpty() && it != "unknown" }
        for (c in cands) for (d in DB) if (c.startsWith(d[0])) return@lazy listOf(brandOf(d[0]), d[1], c, d[2])
        val c0 = cands.firstOrNull() ?: "?"; listOf(brandOf(c0), c0.uppercase(), c0, "?")
    }
    private fun brandOf(c: String) = when {
        c.startsWith("mt") -> "MediaTek"
        listOf("sm", "sdm", "msm", "qcom", "kalama", "pineapple", "taro", "kona").any { c.startsWith(it) } -> "Qualcomm"
        c.startsWith("ums") || c.startsWith("sc") -> "Unisoc"
        c.startsWith("exynos") || c.startsWith("s5e") -> "Samsung"
        c.startsWith("gs") || c.startsWith("zuma") -> "Google"
        else -> "CPU" }
    private fun chipColor() = when (chip[0]) { "MediaTek" -> 0xFFE89B0C; "Qualcomm" -> 0xFFD9232D; "Unisoc" -> 0xFF7B3FE4; "Samsung" -> 0xFF1F5FD6; "Google" -> 0xFF4285F4; else -> 0xFF2E9E50 }.toInt()
    private fun cpuInfo(): String {
        val n = Runtime.getRuntime().availableProcessors()
        val mx = (0 until n).maxOfOrNull { readL("/sys/devices/system/cpu/cpu$it/cpufreq/cpuinfo_max_freq") } ?: 0L
        return "${chip[1]}\n${chip[2].uppercase()} • ${chip[3]} nm\n${t("cores")}: $n • ${if (mx > 0) f1(mx / 1e6) + " GHz" else "-"}\n${Build.SUPPORTED_ABIS[0]}"
    }
    private fun gpuCard(): View {
        val g = gpuInfo(); val r = g.lowercase()
        val b = when { "adreno" in r -> "Adreno" to 0xFFD9232D.toInt(); "mali" in r -> "Arm Mali" to 0xFF0091BD.toInt()
            "powervr" in r -> "PowerVR" to 0xFF6E2C8F.toInt(); "xclipse" in r -> "Xclipse" to 0xFF1F5FD6.toInt(); else -> null }
        return card(t("gpu"), g, false, "🎮", b?.let { badge(it.first, it.second) })
    }
    private fun badge(s: String, c: Int) = TextView(this).apply { text = s; textSize = 11f; setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(10), dp(3), dp(10), dp(3)); background = GradientDrawable().apply { setColor(c); cornerRadius = dp(20).toFloat() }
        layoutParams = LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(6) } }
    private fun sp(b: String) = android.text.SpannableString(b).apply { val e = b.indexOf('\n').let { if (it < 0) b.length else it }
        setSpan(android.text.style.RelativeSizeSpan(1.25f), 0, e, 0); setSpan(android.text.style.StyleSpan(Typeface.BOLD), 0, e, 0) }
    @Suppress("DEPRECATION")
    private fun inches(): Double { val m = DisplayMetrics(); windowManager.defaultDisplay.getRealMetrics(m)
        return sqrt(Math.pow(m.widthPixels / m.xdpi.toDouble(), 2.0) + Math.pow(m.heightPixels / m.ydpi.toDouble(), 2.0)) }

    private fun gpuInfo(): String = try {
        val d = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY); val v = IntArray(2); EGL14.eglInitialize(d, v, 0, v, 1)
        val cfg = arrayOfNulls<EGLConfig>(1); val n = IntArray(1)
        EGL14.eglChooseConfig(d, intArrayOf(EGL14.EGL_RENDERABLE_TYPE, 4, EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT, EGL14.EGL_NONE), 0, cfg, 0, 1, n, 0)
        val ctx = EGL14.eglCreateContext(d, cfg[0], EGL14.EGL_NO_CONTEXT, intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE), 0)
        val s = EGL14.eglCreatePbufferSurface(d, cfg[0], intArrayOf(EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE), 0)
        EGL14.eglMakeCurrent(d, s, s, ctx)
        val r = "${GLES20.glGetString(GLES20.GL_RENDERER)}\n${GLES20.glGetString(GLES20.GL_VENDOR)}\n${GLES20.glGetString(GLES20.GL_VERSION)}"
        EGL14.eglMakeCurrent(d, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
        EGL14.eglDestroySurface(d, s); EGL14.eglDestroyContext(d, ctx); EGL14.eglTerminate(d); r
    } catch (e: Exception) { "-" }

    private fun ramInfo(): String {
        val mi = ActivityManager.MemoryInfo(); (getSystemService(ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(mi)
        val real = gb(mi.totalMem); val mk = listOf(1, 2, 3, 4, 6, 8, 12, 16, 18, 24, 32).firstOrNull { it >= real } ?: real.toInt()
        return "$mk GB\n${t("total")}: ${f1(real)} GB\n${t("free")}: ${f1(gb(mi.availMem))} GB"
    }

    private fun storageInfo(): String {
        val st = StatFs(Environment.getDataDirectory().path); val tot = gb(st.totalBytes)
        var mk = 8; while (mk < tot) mk *= 2
        val type = when { java.io.File("/sys/block/sda").exists() -> "UFS"; java.io.File("/sys/block/mmcblk0").exists() -> "eMMC"; else -> "?" }
        return "$mk GB\n${t("free")}: ${f1(gb(st.availableBytes))} GB\n${t("type")}: $type"
    }

    @Suppress("DEPRECATION")
    private fun screenInfo(): String {
        val d = windowManager.defaultDisplay; val m = DisplayMetrics(); d.getRealMetrics(m)
        val inch = sqrt(Math.pow(m.widthPixels / m.xdpi.toDouble(), 2.0) + Math.pow(m.heightPixels / m.ydpi.toDouble(), 2.0))
        val maxHz = d.supportedModes.maxOf { it.refreshRate }
        return "${t("res")}: ${m.widthPixels} × ${m.heightPixels} • ${m.densityDpi} dpi\n${t("size")}: ±${f1(inch)}\"\n${t("hz")}: ${Math.round(maxHz)} Hz (${Math.round(d.refreshRate)} Hz)"
    }

    private fun sensorInfo(): String {
        val g = (getSystemService(SENSOR_SERVICE) as SensorManager).getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val gyro = if (g == null) t("none") else {
            val virt = listOf("virtual", "fusion", "pseudo").any { g.name.lowercase().contains(it) || g.vendor.lowercase().contains(it) }
            "${if (virt) t("sw") else t("hw")} (${g.name})" }
        val nfc = NfcAdapter.getDefaultAdapter(this)
        val nfcS = if (nfc == null) t("none") else "${t("yes")} • ${if (nfc.isEnabled) t("on") else t("off")}"
        val fp = packageManager.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
        return "${t("gyro")}: $gyro\n${t("nfc")}: $nfcS\n${t("fp")}: ${if (fp) t("yes") else t("no")}"
    }

    private fun androidInfo() = "Android ${Build.VERSION.RELEASE}\nAPI ${Build.VERSION.SDK_INT}\n${t("patch")}: ${Build.VERSION.SECURITY_PATCH}"

    private fun cap() = try {
        val pp = Class.forName("com.android.internal.os.PowerProfile").getConstructor(Context::class.java).newInstance(this)
        (pp.javaClass.getMethod("getBatteryCapacity").invoke(pp) as Double).toInt().toString()
    } catch (e: Exception) { "?" }

    private fun batt(): String {
        val i = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return "-"
        val bm = getSystemService(BATTERY_SERVICE) as BatteryManager
        val lvl = i.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) * 100 / i.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val v = i.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) / 1000.0
        val temp = i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10.0
        val chg = i.getIntExtra(BatteryManager.EXTRA_STATUS, 0) == BatteryManager.BATTERY_STATUS_CHARGING
        var ma = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW).toDouble()
        if (Math.abs(ma) > 20000) ma /= 1000.0
        ma = Math.abs(ma) * (if (chg) 1 else -1)
        val w = Math.abs(ma) / 1000.0 * v
        val hl = when (i.getIntExtra(BatteryManager.EXTRA_HEALTH, 1)) { 2 -> "Good"; 3 -> "Overheat"; 4 -> "Dead"; 5 -> "Over voltage"; 6 -> "Failure"; 7 -> "Cold"; else -> "?" }
        return "$lvl% • ${if (chg) t("chg") else t("dis")}\n${t("current")}: ${ma.toInt()} mA • ${f1(w)} W\n${t("volt")}: ${String.format(java.util.Locale.US, "%.2f", v)} V\n${t("temp")}: ${f1(temp)} °C\n${t("cap")}: ${cap()} mAh\n${t("tech")}: ${i.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)}\n${t("health")}: $hl"
    }

    private fun testMenu() {
        ad().setTitle(t("tests")).setItems(arrayOf("🎯  " + t("t_gyro"), "✋  " + t("t_touch"), "⏱  " + t("t_lat"), "🎨  " + t("t_color"), "🔊  " + t("t_spk"), "📞  " + t("t_ear"))) { _, w ->
            when (w) { 0 -> Tests.gyro(this, t("none")); 1 -> Tests.touch(this); 2 -> Tests.latency(this); 3 -> Tests.color(this); 4 -> Tests.play(this, false); else -> Tests.play(this, true) }
        }.show()
    }
    private fun ad() = AlertDialog.Builder(this, if (dark) android.R.style.Theme_Material_Dialog_Alert else android.R.style.Theme_Material_Light_Dialog_Alert)
    private fun dlg(ti: String, m: String) { ad().setTitle(ti).setMessage(m).setPositiveButton(t("close"), null).show() }
    private fun showMenu(a: View) {
        val p = PopupMenu(this, a)
        p.menu.add(0, 1, 0, t("info")); p.menu.add(0, 2, 0, t("settings")); p.menu.add(0, 3, 0, t("credits"))
        p.setOnMenuItemClickListener {
            when (it.itemId) {
                1 -> dlg(t("info"), "${t("appname")}: ${t("app")}\n${t("version")}: ${packageManager.getPackageInfo(packageName, 0).versionName}\n\n${t("about")}")
                2 -> settings()
                else -> dlg(t("credits"), "${t("madeby")}: Venoo")
            }; true }
        p.show()
    }
    private fun settings() {
        ad().setTitle(t("settings")).setItems(arrayOf(t("language"), t("theme"))) { _, w ->
            if (w == 0) {
                val codes = arrayOf("en_us", "en_uk", "id", "jv")
                ad().setTitle(t("language")).setSingleChoiceItems(arrayOf("English (US)", "English (UK)", "Bahasa Indonesia", "Basa Jawa"), codes.indexOf(lang)) { d, c ->
                    prefs.edit().putString("lang", codes[c]).apply(); d.dismiss(); recreate() }.show()
            } else ad().setTitle(t("theme")).setSingleChoiceItems(arrayOf(t("light"), t("dark")), if (dark) 1 else 0) { d, c ->
                prefs.edit().putBoolean("dark", c == 1).apply(); d.dismiss(); recreate() }.show()
        }.show()
    }
}
