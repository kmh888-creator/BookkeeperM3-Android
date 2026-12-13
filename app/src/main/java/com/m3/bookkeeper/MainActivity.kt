@file:OptIn(ExperimentalMaterial3Api::class)

package com.m3.bookkeeper

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------- 数据模型 ----------
data class Entry(
    val id: Long,
    val category: String,
    val product: String,
    val buyer: String,
    val accountId: String,
    val currency: String,
    val amount: Double,
    val isIncome: Boolean,
    val note: String,
    val date: String,
    val ym: String
)

data class Account(
    val id: Long,
    val name: String,
    val type: String,      // bank / wechat / alipay
    val bank: String,
    val last4: String,
    val currency: String
)

// 常用商品：一整套记账属性存成模板，记账时一键套用；支付方式记账时再选
data class FreqItem(
    val id: Long,
    val name: String,
    val category: String,
    val currency: String,
    val amount: Double,
    val isIncome: Boolean,
    val note: String
)

data class CategoryInfo(val name: String, val icon: ImageVector)
data class CurrencyInfo(val code: String, val symbol: String, val label: String)

// ---------- Material 3 基准配色 ----------
private val LightColors = lightColorScheme(
    primary = Color(0xFF6750A4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF21005D),
    secondary = Color(0xFF625B71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8DEF8),
    onSecondaryContainer = Color(0xFF1D192B),
    tertiary = Color(0xFF7D5260),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD8E4),
    onTertiaryContainer = Color(0xFF31111D),
    background = Color(0xFFFEF7FF),
    onBackground = Color(0xFF1D1B20),
    surface = Color(0xFFFEF7FF),
    onSurface = Color(0xFF1D1B20),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF79747E),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFCCC2DC),
    onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color(0xFFEFB8C8),
    onTertiary = Color(0xFF492532),
    tertiaryContainer = Color(0xFF633B48),
    onTertiaryContainer = Color(0xFFFFD8E4),
    background = Color(0xFF141218),
    onBackground = Color(0xFFE6E0E9),
    surface = Color(0xFF141218),
    onSurface = Color(0xFFE6E0E9),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF938F99),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

// ---------- 个性化配色（Material 3 色板） ----------
data class M3Theme(
    val id: String,
    val label: String,
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightPrimaryContainer: Color,
    val lightOnPrimaryContainer: Color,
    val lightSecondary: Color,
    val lightSecondaryContainer: Color,
    val lightTertiary: Color,
    val lightTertiaryContainer: Color,
    val lightBackground: Color,
    val lightSurface: Color,
    val lightSurfaceVariant: Color,
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkPrimaryContainer: Color,
    val darkOnPrimaryContainer: Color,
    val darkSecondary: Color,
    val darkSecondaryContainer: Color,
    val darkTertiary: Color,
    val darkTertiaryContainer: Color,
    val darkBackground: Color,
    val darkSurface: Color,
    val darkSurfaceVariant: Color
)

val M3Themes = listOf(
    M3Theme(
        id = "violet", label = "紫罗兰",
        lightPrimary = Color(0xFF6750A4), lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFEADDFF), lightOnPrimaryContainer = Color(0xFF21005D),
        lightSecondary = Color(0xFF625B71), lightSecondaryContainer = Color(0xFFE8DEF8),
        lightTertiary = Color(0xFF7D5260), lightTertiaryContainer = Color(0xFFFFD8E4),
        lightBackground = Color(0xFFFEF7FF), lightSurface = Color(0xFFFEF7FF), lightSurfaceVariant = Color(0xFFE7E0EC),
        darkPrimary = Color(0xFFD0BCFF), darkOnPrimary = Color(0xFF381E72),
        darkPrimaryContainer = Color(0xFF4F378B), darkOnPrimaryContainer = Color(0xFFEADDFF),
        darkSecondary = Color(0xFFCCC2DC), darkSecondaryContainer = Color(0xFF4A4458),
        darkTertiary = Color(0xFFEFB8C8), darkTertiaryContainer = Color(0xFF633B48),
        darkBackground = Color(0xFF141218), darkSurface = Color(0xFF141218), darkSurfaceVariant = Color(0xFF49454F)
    ),
    M3Theme(
        id = "blue", label = "海蓝",
        lightPrimary = Color(0xFF00658F), lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFC4E7FF), lightOnPrimaryContainer = Color(0xFF001E2E),
        lightSecondary = Color(0xFF52606D), lightSecondaryContainer = Color(0xFFD6E4F3),
        lightTertiary = Color(0xFF6A5C7E), lightTertiaryContainer = Color(0xFFEEDDFF),
        lightBackground = Color(0xFFF3F8FC), lightSurface = Color(0xFFF3F8FC), lightSurfaceVariant = Color(0xFFDCE7EE),
        darkPrimary = Color(0xFF80CFFF), darkOnPrimary = Color(0xFF00344B),
        darkPrimaryContainer = Color(0xFF004B6C), darkOnPrimaryContainer = Color(0xFFC4E7FF),
        darkSecondary = Color(0xFFBAD4F0), darkSecondaryContainer = Color(0xFF3B4955),
        darkTertiary = Color(0xFFD6BEFF), darkTertiaryContainer = Color(0xFF514463),
        darkBackground = Color(0xFF0F1418), darkSurface = Color(0xFF0F1418), darkSurfaceVariant = Color(0xFF3B464E)
    ),
    M3Theme(
        id = "teal", label = "青绿",
        lightPrimary = Color(0xFF00696D), lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFF9CF1F3), lightOnPrimaryContainer = Color(0xFF002022),
        lightSecondary = Color(0xFF4A6363), lightSecondaryContainer = Color(0xFFCCE8E7),
        lightTertiary = Color(0xFF4D6176), lightTertiaryContainer = Color(0xFFD3E5FF),
        lightBackground = Color(0xFFF1FBF9), lightSurface = Color(0xFFF1FBF9), lightSurfaceVariant = Color(0xFFD7E9E7),
        darkPrimary = Color(0xFF80D8DC), darkOnPrimary = Color(0xFF003638),
        darkPrimaryContainer = Color(0xFF004F52), darkOnPrimaryContainer = Color(0xFF9CF1F3),
        darkSecondary = Color(0xFFB0CCCB), darkSecondaryContainer = Color(0xFF334B4B),
        darkTertiary = Color(0xFFB3C9E8), darkTertiaryContainer = Color(0xFF35485C),
        darkBackground = Color(0xFF0D1515), darkSurface = Color(0xFF0D1515), darkSurfaceVariant = Color(0xFF354847)
    ),
    M3Theme(
        id = "amber", label = "暖橙",
        lightPrimary = Color(0xFF8C5000), lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFFFDDB9), lightOnPrimaryContainer = Color(0xFF2D1600),
        lightSecondary = Color(0xFF73593A), lightSecondaryContainer = Color(0xFFFFDDB9),
        lightTertiary = Color(0xFF8B5155), lightTertiaryContainer = Color(0xFFFFDAD8),
        lightBackground = Color(0xFFFFF8F2), lightSurface = Color(0xFFFFF8F2), lightSurfaceVariant = Color(0xFFF3E2D2),
        darkPrimary = Color(0xFFFFB973), darkOnPrimary = Color(0xFF4C2800),
        darkPrimaryContainer = Color(0xFF6B3C00), darkOnPrimaryContainer = Color(0xFFFFDDB9),
        darkSecondary = Color(0xFFE2C098), darkSecondaryContainer = Color(0xFF5B4228),
        darkTertiary = Color(0xFFF2B2B5), darkTertiaryContainer = Color(0xFF703B3F),
        darkBackground = Color(0xFF17120B), darkSurface = Color(0xFF17120B), darkSurfaceVariant = Color(0xFF4A3F31)
    )
)

fun schemeFor(themeId: String, dark: Boolean): ColorScheme {
    val t = M3Themes.firstOrNull { it.id == themeId } ?: M3Themes.first()
    return if (dark) DarkColors.copy(
        primary = t.darkPrimary, onPrimary = t.darkOnPrimary,
        primaryContainer = t.darkPrimaryContainer, onPrimaryContainer = t.darkOnPrimaryContainer,
        secondary = t.darkSecondary, secondaryContainer = t.darkSecondaryContainer,
        tertiary = t.darkTertiary, tertiaryContainer = t.darkTertiaryContainer,
        background = t.darkBackground, surface = t.darkSurface, surfaceVariant = t.darkSurfaceVariant
    ) else LightColors.copy(
        primary = t.lightPrimary, onPrimary = t.lightOnPrimary,
        primaryContainer = t.lightPrimaryContainer, onPrimaryContainer = t.lightOnPrimaryContainer,
        secondary = t.lightSecondary, secondaryContainer = t.lightSecondaryContainer,
        tertiary = t.lightTertiary, tertiaryContainer = t.lightTertiaryContainer,
        background = t.lightBackground, surface = t.lightSurface, surfaceVariant = t.lightSurfaceVariant
    )
}

// ---------- MiuiX（小米 HyperOS 观感）配色 ----------
// 注：官方 miuix 库基于 Kotlin 2.0+ Compose Multiplatform，当前离线工程为 Kotlin 1.9.23，
// 暂以同一套 Compose 原语叠加 HyperOS 色板；风格选择本身已持久化。
fun schemeForMiuix(dark: Boolean): ColorScheme = if (dark) darkColorScheme(
    primary = Color(0xFF6AA8FF),
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF1E4A7A),
    onPrimaryContainer = Color(0xFFDCEBFF),
    secondary = Color(0xFFAFC3E0),
    onSecondary = Color(0xFF1C3149),
    secondaryContainer = Color(0xFF35485F),
    onSecondaryContainer = Color(0xFFD8E2F6),
    tertiary = Color(0xFFD7AFC9),
    onTertiary = Color(0xFF49253D),
    tertiaryContainer = Color(0xFF5F3B52),
    onTertiaryContainer = Color(0xFFF3D9EA),
    background = Color(0xFF0E0F12),
    onBackground = Color(0xFFE4E6EB),
    surface = Color(0xFF1C1D21),
    onSurface = Color(0xFFE4E6EB),
    surfaceVariant = Color(0xFF3A3D44),
    onSurfaceVariant = Color(0xFFB0B4BD),
    outline = Color(0xFF8A8E98),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
) else lightColorScheme(
    primary = Color(0xFF1664FF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = Color(0xFF001D3D),
    secondary = Color(0xFF4A5E7D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD8E2F6),
    onSecondaryContainer = Color(0xFF1C3149),
    tertiary = Color(0xFF7C5A6E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF3D9EA),
    onTertiaryContainer = Color(0xFF2E1727),
    background = Color(0xFFF6F7F9),
    onBackground = Color(0xFF1B1C1F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1C1F),
    surfaceVariant = Color(0xFFE8EAEE),
    onSurfaceVariant = Color(0xFF575B63),
    outline = Color(0xFF878B93),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF)
)

// ---------- 分类 / 币种 / 银行 ----------
val ExpenseCategories = listOf(
    CategoryInfo("餐饮", Icons.Filled.Restaurant),
    CategoryInfo("交通", Icons.Filled.DirectionsCar),
    CategoryInfo("购物", Icons.Filled.ShoppingBag),
    CategoryInfo("居住", Icons.Filled.Home),
    CategoryInfo("娱乐", Icons.Filled.SportsEsports),
    CategoryInfo("其他", Icons.Filled.Category)
)
val IncomeCategories = listOf(
    CategoryInfo("工资", Icons.Filled.Payments),
    CategoryInfo("兼职", Icons.AutoMirrored.Filled.TrendingUp),
    CategoryInfo("红包", Icons.Filled.CardGiftcard),
    CategoryInfo("其他", Icons.AutoMirrored.Filled.Label)
)

val Currencies = listOf(
    CurrencyInfo("CNY", "¥", "人民币"),
    CurrencyInfo("USD", "$", "美元"),
    CurrencyInfo("HKD", "HK$", "港币"),
    CurrencyInfo("JPY", "JP¥", "日元"),
    CurrencyInfo("EUR", "€", "欧元")
)

val Banks = listOf(
    "工商银行", "建设银行", "农业银行", "中国银行",
    "招商银行", "交通银行", "邮储银行", "中信银行", "浦发银行", "其他"
)

fun currencySymbol(code: String): String =
    Currencies.firstOrNull { it.code == code }?.symbol ?: "¥"

// 当前系统年月（yyyy-MM），每月结余按此分组重置
fun currentYm(): String = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())

// yyyy-MM 显示为「yyyy年M月」
fun ymLabel(ym: String): String {
    val parts = ym.split("-")
    return if (parts.size == 2) "${parts[0]}年${parts[1].toInt()}月" else ym
}

fun Account.displayName(): String = when (type) {
    "bank" -> if (last4.isNotBlank()) "$bank · 尾号 $last4" else bank
    "wechat" -> name
    "alipay" -> name
    "yangchengtong" -> name.ifBlank { "羊城通" }
    else -> name
}

@Composable
fun accountBrandPainter(account: Account): Painter? = when (account.type) {
    "wechat" -> painterResource(R.drawable.ic_wechat)
    "alipay" -> painterResource(R.drawable.ic_alipay)
    else -> null
}

// ---------- 本地存储 ----------
private const val PREFS = "bookkeeper_prefs"
private const val KEY_ENTRIES = "entries"
private const val KEY_ACCOUNTS = "accounts"
private const val KEY_FREQ = "freq_items"
private const val KEY_THEME = "theme"
private const val KEY_STYLE = "style"
const val STYLE_M3 = "m3"
const val STYLE_MIUIX = "miuix"

private fun loadThemeId(context: Context): String =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_THEME, "violet") ?: "violet"

private fun saveThemeId(context: Context, id: String) =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_THEME, id).apply()

private fun loadStyle(context: Context): String =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_STYLE, STYLE_M3) ?: STYLE_M3

private fun saveStyle(context: Context, style: String) =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_STYLE, style).apply()

private fun loadEntries(context: Context): MutableList<Entry> {
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    val raw = prefs.getString(KEY_ENTRIES, null) ?: return mutableListOf()
    val list = mutableListOf<Entry>()
    val arr = JSONArray(raw)
    val nowYm = currentYm()
    for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        list.add(
            Entry(
                id = o.getLong("id"),
                category = o.optString("category"),
                product = o.optString("product", ""),
                buyer = o.optString("buyer", ""),
                accountId = o.optString("accountId", ""),
                currency = o.optString("currency", "CNY"),
                amount = o.getDouble("amount"),
                isIncome = o.getBoolean("isIncome"),
                note = o.optString("note", ""),
                date = o.optString("date", ""),
                ym = o.optString("ym", nowYm)
            )
        )
    }
    return list
}

private fun saveEntries(context: Context, entries: List<Entry>) {
    val arr = JSONArray()
    entries.forEach { e ->
        arr.put(
            JSONObject().apply {
                put("id", e.id)
                put("category", e.category)
                put("product", e.product)
                put("buyer", e.buyer)
                put("accountId", e.accountId)
                put("currency", e.currency)
                put("amount", e.amount)
                put("isIncome", e.isIncome)
                put("note", e.note)
                put("date", e.date)
                put("ym", e.ym)
            }
        )
    }
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit().putString(KEY_ENTRIES, arr.toString()).apply()
}

private fun loadAccounts(context: Context): MutableList<Account> {
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    val raw = prefs.getString(KEY_ACCOUNTS, null) ?: return mutableListOf()
    val list = mutableListOf<Account>()
    val arr = JSONArray(raw)
    for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        list.add(
            Account(
                id = o.getLong("id"),
                name = o.optString("name", ""),
                type = o.optString("type", "bank"),
                bank = o.optString("bank", ""),
                last4 = o.optString("last4", ""),
                currency = o.optString("currency", "CNY")
            )
        )
    }
    return list
}

private fun saveAccounts(context: Context, accounts: List<Account>) {
    val arr = JSONArray()
    accounts.forEach { a ->
        arr.put(
            JSONObject().apply {
                put("id", a.id)
                put("name", a.name)
                put("type", a.type)
                put("bank", a.bank)
                put("last4", a.last4)
                put("currency", a.currency)
            }
        )
    }
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit().putString(KEY_ACCOUNTS, arr.toString()).apply()
}

private fun loadFreqItems(context: Context): MutableList<FreqItem> {
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    val raw = prefs.getString(KEY_FREQ, null) ?: return mutableListOf()
    val list = mutableListOf<FreqItem>()
    val arr = JSONArray(raw)
    for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        list.add(
            FreqItem(
                id = o.getLong("id"),
                name = o.optString("name", ""),
                category = o.optString("category"),
                currency = o.optString("currency", "CNY"),
                amount = o.getDouble("amount"),
                isIncome = o.getBoolean("isIncome"),
                note = o.optString("note", "")
            )
        )
    }
    return list
}

private fun saveFreqItems(context: Context, items: List<FreqItem>) {
    val arr = JSONArray()
    items.forEach { f ->
        arr.put(
            JSONObject().apply {
                put("id", f.id)
                put("name", f.name)
                put("category", f.category)
                put("currency", f.currency)
                put("amount", f.amount)
                put("isIncome", f.isIncome)
                put("note", f.note)
            }
        )
    }
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit().putString(KEY_FREQ, arr.toString()).apply()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val dark = androidx.compose.foundation.isSystemInDarkTheme()
            val context = LocalContext.current
            var themeId by remember { mutableStateOf(loadThemeId(context)) }
            var style by remember { mutableStateOf(loadStyle(context)) }
            MaterialTheme(colorScheme = if (style == STYLE_MIUIX) schemeForMiuix(dark) else schemeFor(themeId, dark)) {
                AppRoot(
                    themeId = themeId,
                    onThemeChange = { id ->
                        themeId = id
                        saveThemeId(context, id)
                    },
                    style = style,
                    onStyleChange = { s ->
                        style = s
                        saveStyle(context, s)
                    }
                )
            }
        }
    }
}

@Composable
fun AppRoot(
    themeId: String,
    onThemeChange: (String) -> Unit,
    style: String,
    onStyleChange: (String) -> Unit
) {
    val context = LocalContext.current
    val entries = remember { mutableStateListOf<Entry>().apply { addAll(loadEntries(context)) } }
    val accounts = remember { mutableStateListOf<Account>().apply { addAll(loadAccounts(context)) } }
    val freqItems = remember { mutableStateListOf<FreqItem>().apply { addAll(loadFreqItems(context)) } }
    var tab by remember { mutableStateOf(0) }
    var showEntrySheet by remember { mutableStateOf(false) }
    var showAccountSheet by remember { mutableStateOf(false) }
    var showFreqSheet by remember { mutableStateOf(false) }
    var editingFreq by remember { mutableStateOf<FreqItem?>(null) }

    fun persistEntries() = saveEntries(context, entries)
    fun persistAccounts() = saveAccounts(context, accounts)
    fun persistFreq() = saveFreqItems(context, freqItems)

    fun exportArchive() {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        fun raw(key: String) = JSONArray(prefs.getString(key, "[]") ?: "[]")
        val archive = JSONObject().apply {
            put("version", 1)
            put("exportedAt", SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date()))
            put("entries", raw(KEY_ENTRIES))
            put("accounts", raw(KEY_ACCOUNTS))
            put("freqItems", raw(KEY_FREQ))
        }
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.getDefault()).format(Date())
        val file = File(dir, "bookkeeper-$stamp.json")
        file.writeText(archive.toString(), Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "com.m3.bookkeeper.fileprovider", file)
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(share, "导出记账归档"))
    }

    fun importArchive(json: String) {
        val o = JSONObject(json)
        var base = System.currentTimeMillis()
        val entryArr = o.optJSONArray("entries") ?: JSONArray()
        for (i in 0 until entryArr.length()) {
            val e = entryArr.getJSONObject(i)
            entries.add(
                Entry(
                    id = base + i,
                    category = e.optString("category"),
                    product = e.optString("product", ""),
                    buyer = e.optString("buyer", ""),
                    accountId = e.optString("accountId", ""),
                    currency = e.optString("currency", "CNY"),
                    amount = e.getDouble("amount"),
                    isIncome = e.getBoolean("isIncome"),
                    note = e.optString("note", ""),
                    date = e.optString("date", ""),
                    ym = e.optString("ym", currentYm())
                )
            )
        }
        base += 100000
        val accArr = o.optJSONArray("accounts") ?: JSONArray()
        for (i in 0 until accArr.length()) {
            val a = accArr.getJSONObject(i)
            accounts.add(
                Account(
                    id = base + i,
                    name = a.optString("name", ""),
                    type = a.optString("type", "bank"),
                    bank = a.optString("bank", ""),
                    last4 = a.optString("last4", ""),
                    currency = a.optString("currency", "CNY")
                )
            )
        }
        base += 100000
        val fArr = o.optJSONArray("freqItems") ?: JSONArray()
        for (i in 0 until fArr.length()) {
            val f = fArr.getJSONObject(i)
            freqItems.add(
                FreqItem(
                    id = base + i,
                    name = f.optString("name", ""),
                    category = f.optString("category"),
                    currency = f.optString("currency", "CNY"),
                    amount = f.getDouble("amount"),
                    isIncome = f.getBoolean("isIncome"),
                    note = f.optString("note", "")
                )
            )
        }
        persistEntries()
        persistAccounts()
        persistFreq()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        when (tab) {
                            0 -> "记账本"
                            1 -> "收支统计"
                            2 -> "常用商品"
                            3 -> "账户"
                            else -> "设置"
                        }
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            when (tab) {
                0 -> FloatingActionButton(onClick = { showEntrySheet = true }) {
                    Icon(Icons.Outlined.Add, contentDescription = "记一笔")
                }
                2 -> FloatingActionButton(onClick = { showFreqSheet = true }) {
                    Icon(Icons.Outlined.Add, contentDescription = "添加常用商品")
                }
                3 -> FloatingActionButton(onClick = { showAccountSheet = true }) {
                    Icon(Icons.Outlined.Add, contentDescription = "添加账户")
                }
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Filled.Bookmark, contentDescription = "账单") },
                    label = { Text("账单") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Filled.BarChart, contentDescription = "统计") },
                    label = { Text("统计") }
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Icon(Icons.Filled.Star, contentDescription = "常用") },
                    label = { Text("常用") }
                )
                NavigationBarItem(
                    selected = tab == 3,
                    onClick = { tab = 3 },
                    icon = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = "账户") },
                    label = { Text("账户") }
                )
                NavigationBarItem(
                    selected = tab == 4,
                    onClick = { tab = 4 },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = "设置") },
                    label = { Text("设置") }
                )
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (tab) {
                0 -> BillList(entries = entries, accounts = accounts, onDelete = { id ->
                    entries.removeAll { it.id == id }
                    persistEntries()
                })
                1 -> StatsPanel(entries = entries)
                2 -> FreqList(
                    freqItems = freqItems,
                    onDelete = { id ->
                        freqItems.removeAll { it.id == id }
                        persistFreq()
                    },
                    onRecord = { item ->
                        entries.add(0, item.toEntry(accounts))
                        persistEntries()
                    },
                    onEdit = { editingFreq = it }
                )
                3 -> AccountList(
                    accounts = accounts,
                    onDelete = { id ->
                        accounts.removeAll { it.id == id }
                        persistAccounts()
                    }
                )
                4 -> SettingsScreen(
                    themeId = themeId,
                    onThemeChange = onThemeChange,
                    style = style,
                    onStyleChange = onStyleChange,
                    onExport = { exportArchive() },
                    onImport = { importArchive(it) }
                )
            }
        }
    }

    if (showEntrySheet) {
        EntrySheet(
            accounts = accounts,
            freqItems = freqItems,
            onDismiss = { showEntrySheet = false },
            onSave = { entry ->
                entries.add(0, entry)
                persistEntries()
                showEntrySheet = false
            }
        )
    }
    if (showAccountSheet) {
        AccountSheet(
            onDismiss = { showAccountSheet = false },
            onSave = { account ->
                accounts.add(account)
                persistAccounts()
                showAccountSheet = false
            }
        )
    }
    if (showFreqSheet) {
        FreqSheet(
            onDismiss = { showFreqSheet = false },
            onSave = { item ->
                freqItems.add(item)
                persistFreq()
                showFreqSheet = false
            }
        )
    }
    editingFreq?.let { current ->
        FreqSheet(
            initial = current,
            onDismiss = { editingFreq = null },
            onSave = { updated ->
                val idx = freqItems.indexOfFirst { it.id == updated.id }
                if (idx >= 0) freqItems[idx] = updated else freqItems.add(updated)
                persistFreq()
                editingFreq = null
            }
        )
    }
}

// ---------- 账单 ----------
@Composable
fun BillList(entries: List<Entry>, accounts: List<Account>, onDelete: (Long) -> Unit) {
    val accountMap = accounts.associateBy { it.id.toString() }
    val nowYm = currentYm()
    val currentEntries = entries.filter { it.ym == nowYm }
    val history = entries.filter { it.ym != nowYm }
        .groupBy { it.ym }
        .toSortedMap(compareByDescending { it })
    var detail by remember { mutableStateOf<Entry?>(null) }
    var openYm by remember { mutableStateOf<String?>(null) }

    val income = currentEntries.filter { it.isIncome }.sumOf { it.amount }
    val expense = currentEntries.filter { !it.isIncome }.sumOf { it.amount }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 96.dp)
    ) {
        item { SummaryCard(income = income, expense = expense) }

        if (history.isNotEmpty()) {
            item {
                Text(
                    "历史月份",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            history.forEach { (ym, list) ->
                val inc = list.filter { it.isIncome }.sumOf { it.amount }
                val exp = list.filter { !it.isIncome }.sumOf { it.amount }
                val sym = currencySymbol(list.firstOrNull()?.currency ?: "CNY")
                item(key = ym) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openYm = ym }
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(ymLabel(ym), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                                Text(
                                    "收入 ${sym}%.2f · 支出 ${sym}%.2f".format(inc, exp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "结余 ${sym}%.2f".format(inc - exp),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        if (currentEntries.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(top = 60.dp), contentAlignment = Alignment.Center) {
                    Text("本月还没有记录，点下方 + 记一笔", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(currentEntries, key = { it.id }) { entry ->
                EntryRow(
                    entry = entry,
                    account = accountMap[entry.accountId],
                    onOpen = { detail = entry },
                    onDelete = { onDelete(entry.id) }
                )
            }
        }
    }

    detail?.let { current ->
        EntryDetailSheet(
            entry = current,
            account = accountMap[current.accountId],
            onDismiss = { detail = null }
        )
    }

    openYm?.let { ym ->
        MonthDetailSheet(
            ym = ym,
            entries = entries.filter { it.ym == ym },
            accounts = accounts,
            onDismiss = { openYm = null },
            onOpenEntry = { detail = it }
        )
    }
}
