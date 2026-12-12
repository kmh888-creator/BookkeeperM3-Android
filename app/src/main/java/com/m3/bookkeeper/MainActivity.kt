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
    val date: String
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

private data class CategoryInfo(val name: String, val icon: ImageVector)
private data class CurrencyInfo(val code: String, val symbol: String, val label: String)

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

// ---------- 分类 / 币种 / 银行 ----------
private val ExpenseCategories = listOf(
    CategoryInfo("餐饮", Icons.Filled.Restaurant),
    CategoryInfo("交通", Icons.Filled.DirectionsCar),
    CategoryInfo("购物", Icons.Filled.ShoppingBag),
    CategoryInfo("居住", Icons.Filled.Home),
    CategoryInfo("娱乐", Icons.Filled.SportsEsports),
    CategoryInfo("其他", Icons.Filled.Category)
)
private val IncomeCategories = listOf(
    CategoryInfo("工资", Icons.Filled.Payments),
    CategoryInfo("兼职", Icons.AutoMirrored.Filled.TrendingUp),
    CategoryInfo("红包", Icons.Filled.CardGiftcard),
    CategoryInfo("其他", Icons.AutoMirrored.Filled.Label)
)

private val Currencies = listOf(
    CurrencyInfo("CNY", "¥", "人民币"),
    CurrencyInfo("USD", "$", "美元"),
    CurrencyInfo("HKD", "HK$", "港币"),
    CurrencyInfo("JPY", "JP¥", "日元"),
    CurrencyInfo("EUR", "€", "欧元")
)

private val Banks = listOf(
    "工商银行", "建设银行", "农业银行", "中国银行",
    "招商银行", "交通银行", "邮储银行", "中信银行", "浦发银行", "其他"
)

fun currencySymbol(code: String): String =
    Currencies.firstOrNull { it.code == code }?.symbol ?: "¥"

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

private fun loadEntries(context: Context): MutableList<Entry> {
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    val raw = prefs.getString(KEY_ENTRIES, null) ?: return mutableListOf()
    val list = mutableListOf<Entry>()
    val arr = JSONArray(raw)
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
                date = o.optString("date", "")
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
            MaterialTheme(colorScheme = if (dark) DarkColors else LightColors) {
                AppRoot()
            }
        }
    }
}
