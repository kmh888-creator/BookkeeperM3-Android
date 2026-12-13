@file:OptIn(ExperimentalMaterial3Api::class)

package com.m3.bookkeeper

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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

@Composable
fun SummaryCard(income: Double, expense: Double, onClick: () -> Unit = {}) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(20.dp)) {
            Text("本月结余", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "¥ %.2f".format(income - expense),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("收入", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("¥ %.2f".format(income), color = MaterialTheme.colorScheme.tertiary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("支出", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("¥ %.2f".format(expense), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun EntryRow(entry: Entry, account: Account?, readOnly: Boolean = false, onOpen: () -> Unit, onDelete: () -> Unit) {
    val icon = categoryIcon(entry.category, entry.isIncome)
    val title = entry.product.ifBlank { entry.category }
    val accountName = account?.displayName() ?: "现金"
    val subtitleParts = buildList {
        add(entry.category)
        add(accountName)
        if (entry.note.isNotBlank()) add(entry.note)
        add(entry.date)
    }
    Card(modifier = Modifier.fillMaxWidth().clickable { onOpen() }) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        contentDescription = entry.category,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                Text(
                    subtitleParts.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                (if (entry.isIncome) "+" else "-") + currencySymbol(entry.currency) + "%.2f".format(entry.amount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (entry.isIncome) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
            )
            if (!readOnly) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = "删除", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun EntryDetailSheet(entry: Entry, account: Account?, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState()
    val accountName = account?.displayName() ?: "现金"
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.padding(24.dp).fillMaxWidth()) {
            Text(if (entry.isIncome) "收入明细" else "支出明细", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(20.dp))

            DetailRow(if (entry.isIncome) "项目" else "商品", entry.product.ifBlank { "—" })
            DetailRow("分类", entry.category)
            DetailRowAccount("支付方式", account, accountName)
            DetailRow("币种", entry.currency)
            DetailRow(
                "金额",
                (if (entry.isIncome) "+" else "-") + currencySymbol(entry.currency) + "%.2f".format(entry.amount),
                accent = entry.isIncome
            )
            if (entry.note.isNotBlank()) DetailRow("备注", entry.note)
            DetailRow("时间", entry.date)

            Spacer(Modifier.height(24.dp))
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("关闭")
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

// ---------- 账单存档（点本月结余卡进入） ----------
@Composable
fun ArchiveSheet(
    entries: List<Entry>,
    accounts: List<Account>,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accountMap = accounts.associateBy { it.id.toString() }
    var selectedYm by remember { mutableStateOf<String?>(null) }
    var selectedEntry by remember { mutableStateOf<Entry?>(null) }
    val months = entries.groupBy { it.ym }.toSortedMap(compareByDescending { it })
    val nowYm = currentYm()

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            val openEntry = selectedEntry
            val openYm = selectedYm
            when {
                openEntry != null -> EntryDetailContent(
                    entry = openEntry,
                    account = accountMap[openEntry.accountId],
                    onBack = { selectedEntry = null }
                )

                openYm != null -> MonthDetailContent(
                    ym = openYm,
                    monthEntries = entries.filter { it.ym == openYm },
                    accountMap = accountMap,
                    onBack = { selectedYm = null },
                    onOpenEntry = { selectedEntry = it }
                )

                else -> {
                    Text("账单存档", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "点年月查看当月收支，存档只读、不能改动",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                    if (months.isEmpty()) {
                        Box(Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                            Text("还没有任何月份的记录", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        months.forEach { (ym, list) ->
                            ArchiveMonthRow(
                                ym = ym,
                                isCurrent = ym == nowYm,
                                monthEntries = list,
                                onClick = { selectedYm = ym }
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                        Text("关闭")
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun ArchiveMonthRow(ym: String, isCurrent: Boolean, monthEntries: List<Entry>, onClick: () -> Unit) {
    val inc = monthEntries.filter { it.isIncome }.sumOf { it.amount }
    val exp = monthEntries.filter { !it.isIncome }.sumOf { it.amount }
    val sym = currencySymbol(monthEntries.firstOrNull()?.currency ?: "CNY")
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(ymLabel(ym), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                    if (isCurrent) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "本月",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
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

@Composable
private fun MonthDetailContent(
    ym: String,
    monthEntries: List<Entry>,
    accountMap: Map<String, Account>,
    onBack: () -> Unit,
    onOpenEntry: (Entry) -> Unit
) {
    val inc = monthEntries.filter { it.isIncome }.sumOf { it.amount }
    val exp = monthEntries.filter { !it.isIncome }.sumOf { it.amount }
    val sym = currencySymbol(monthEntries.firstOrNull()?.currency ?: "CNY")

    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回存档列表")
        }
        Spacer(Modifier.width(4.dp))
        Text(ymLabel(ym), style = MaterialTheme.typography.titleLarge)
    }
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text("收入", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${sym}%.2f".format(inc), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.tertiary)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("支出", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${sym}%.2f".format(exp), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(
        "结余 ${sym}%.2f".format(inc - exp),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(Modifier.height(16.dp))
    if (monthEntries.isEmpty()) {
        Box(Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
            Text("该月没有记录", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        monthEntries.forEach { entry ->
            EntryRow(
                entry = entry,
                account = accountMap[entry.accountId],
                readOnly = true,
                onOpen = { onOpenEntry(entry) },
                onDelete = {}
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun EntryDetailContent(entry: Entry, account: Account?, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
        }
        Spacer(Modifier.width(4.dp))
        Text(if (entry.isIncome) "收入明细" else "支出明细", style = MaterialTheme.typography.titleLarge)
    }
    Spacer(Modifier.height(12.dp))
    DetailRow(if (entry.isIncome) "项目" else "商品", entry.product.ifBlank { "—" })
    DetailRow("分类", entry.category)
    DetailRowAccount("支付方式", account, account?.displayName() ?: "现金")
    DetailRow("币种", entry.currency)
    DetailRow(
        "金额",
        (if (entry.isIncome) "+" else "-") + currencySymbol(entry.currency) + "%.2f".format(entry.amount),
        accent = entry.isIncome
    )
    if (entry.note.isNotBlank()) DetailRow("备注", entry.note)
    DetailRow("时间", entry.date)
    Spacer(Modifier.height(16.dp))
    Button(onClick = onBack, modifier = Modifier.fillMaxWidth().height(52.dp)) {
        Text("返回")
    }
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun DetailRowAccount(label: String, account: Account?, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically) {
            val painter = account?.let { accountBrandPainter(it) }
            when {
                painter != null -> Icon(painter, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color.Unspecified)
                account?.type == "yangchengtong" -> Icon(Icons.Filled.DirectionsBus, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                else -> Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, accent: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = if (accent) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}

@Composable
private fun StyleRow(selected: Boolean, label: String, desc: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ---------- 统计 ----------
@Composable
fun StatsPanel(entries: List<Entry>) {
    val expenseByCategory = entries.filter { !it.isIncome }
        .groupBy { it.category }
        .mapValues { it.value.sumOf { e -> e.amount } }
    val max = expenseByCategory.values.maxOrNull() ?: 0.0

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text("支出构成", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(16.dp))
                    if (expenseByCategory.isEmpty()) {
                        Text("暂无支出数据", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        expenseByCategory.entries.sortedByDescending { it.value }.forEach { (cat, total) ->
                            val ratio = if (max > 0) (total / max).toFloat() else 0f
                            Column(Modifier.padding(vertical = 6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(cat, style = MaterialTheme.typography.bodyMedium)
                                    Text("¥ %.2f".format(total), style = MaterialTheme.typography.bodyMedium)
                                }
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    Modifier.fillMaxWidth().height(10.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                ) {
                                    Box(
                                        Modifier.fillMaxWidth(ratio).height(10.dp)
                                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------- 账户 ----------

fun categoryIcon(name: String, isIncome: Boolean): ImageVector {
    val source = if (isIncome) IncomeCategories else ExpenseCategories
    return source.firstOrNull { it.name == name }?.icon ?: Icons.Filled.Category
}

// ---------- 设置 ----------
@Composable
fun SettingsScreen(
    themeId: String,
    onThemeChange: (String) -> Unit,
    style: String,
    onStyleChange: (String) -> Unit,
    onExport: () -> Unit,
    onImport: (String) -> Unit
) {
    val context = LocalContext.current
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                onImport(stream.readBytes().toString(Charsets.UTF_8))
            }
        }
    }
    val versionName = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "7.0"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 96.dp)
    ) {
        // 个性化
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("个性化", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "切换应用界面风格与配色",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    // 风格切换：置于个性化最顶端
                    StyleRow(
                        selected = style == STYLE_M3,
                        label = "Material 3",
                        desc = "默认原生 M3 风格",
                        onClick = { onStyleChange(STYLE_M3) }
                    )
                    StyleRow(
                        selected = style == STYLE_MIUIX,
                        label = "MiuiX",
                        desc = "小米 HyperOS 风格",
                        onClick = { onStyleChange(STYLE_MIUIX) }
                    )
                    if (style == STYLE_M3) {
                        Spacer(Modifier.height(12.dp))
                        M3Themes.forEach { t ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { onThemeChange(t.id) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = themeId == t.id, onClick = { onThemeChange(t.id) })
                                Spacer(Modifier.width(12.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = t.lightPrimary,
                                    modifier = Modifier.size(28.dp)
                                ) {}
                                Spacer(Modifier.width(12.dp))
                                Text(t.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            }
                        }
                    } else {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "MiuiX 风格使用自带配色，不再提供 M3 色板",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 数据归档
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("数据归档", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "导出归档可发给另一台设备，在同软件里导入读取",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = onExport, modifier = Modifier.weight(1f)) { Text("导出归档") }
                        Button(
                            onClick = { importer.launch(arrayOf("application/json", "application/octet-stream", "*/*")) },
                            modifier = Modifier.weight(1f)
                        ) { Text("导入归档") }
                    }
                }
            }
        }

        // 关于
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("关于", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("版本", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Text(versionName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://github.com/kmh888-creator/BookkeeperM3-Android")
                                )
                                context.startActivity(intent)
                            }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("GitHub 仓库", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Text(
                            "kmh888-creator/BookkeeperM3-Android",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
