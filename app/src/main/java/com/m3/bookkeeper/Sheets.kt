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
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.ui.input.pointer.pointerInput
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

@Composable
fun AccountList(
    accounts: List<Account>,
    onDelete: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 96.dp)
    ) {
        if (accounts.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(top = 60.dp), contentAlignment = Alignment.Center) {
                    Text("还没有账户，点下方 + 添加", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(accounts, key = { it.id }) { account ->
                AccountRow(account = account, onDelete = { onDelete(account.id) })
            }
        }
    }
}

@Composable
fun AccountRow(account: Account, onDelete: () -> Unit) {
    val brandPainter = accountBrandPainter(account)
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.size(44.dp)) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (brandPainter != null) {
                        Icon(brandPainter, contentDescription = account.type, modifier = Modifier.size(24.dp), tint = Color.Unspecified)
                    } else if (account.type == "yangchengtong") {
                        Icon(Icons.Filled.DirectionsBus, contentDescription = "羊城通", modifier = Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    } else {
                        Icon(Icons.Filled.AccountBalanceWallet, contentDescription = "银行卡", modifier = Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(account.displayName(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = "删除", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun AccountSheet(onDismiss: () -> Unit, onSave: (Account) -> Unit) {
    val sheetState = rememberModalBottomSheetState()
    var type by remember { mutableStateOf("bank") }
    var bank by remember { mutableStateOf(Banks.first()) }
    var last4 by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.padding(24.dp).fillMaxWidth()) {
            Text("添加账户", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(selected = type == "bank", onClick = { type = "bank" }, label = { Text("银行卡") })
                FilterChip(selected = type == "wechat", onClick = { type = "wechat" }, label = { Text("微信零钱") })
                FilterChip(selected = type == "alipay", onClick = { type = "alipay" }, label = { Text("支付宝余额") })
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(selected = type == "digitalrmb", onClick = { type = "digitalrmb" }, label = { Text("数字人民币") })
                FilterChip(selected = type == "yangchengtong", onClick = { type = "yangchengtong" }, label = { Text("羊城通") })
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(selected = type == "paypal", onClick = { type = "paypal" }, label = { Text("PayPal") })
                FilterChip(selected = type == "venmo", onClick = { type = "venmo" }, label = { Text("Venmo") })
                FilterChip(selected = type == "cashapp", onClick = { type = "cashapp" }, label = { Text("Cash App") })
                FilterChip(selected = type == "wise", onClick = { type = "wise" }, label = { Text("Wise") })
            }

            Spacer(Modifier.height(20.dp))

            if (type == "bank") {
                Text("选择银行", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Banks.chunked(3).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        rowItems.forEach { b ->
                            FilterChip(
                                selected = bank == b,
                                onClick = { bank = b },
                                label = { Text(b) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = last4,
                    onValueChange = { last4 = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text("银行卡尾号（后 4 位）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = {
                        Text(
                            when (type) {
                                "wechat" -> "微信零钱名称"
                                "alipay" -> "支付宝余额名称"
                                "digitalrmb" -> "数字人民币钱包名称"
                                "yangchengtong" -> "羊城通卡名"
                                "paypal" -> "PayPal 账户名"
                                "venmo" -> "Venmo 账户名"
                                "cashapp" -> "Cash App 账户名"
                                "wise" -> "Wise 账户名"
                                else -> "账户名"
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    val valid = when (type) {
                        "bank" -> last4.length == 4
                        else -> name.isNotBlank()
                    }
                    if (valid) {
                        onSave(
                            Account(
                                id = System.currentTimeMillis(),
                                name = name.trim(),
                                type = type,
                                bank = bank,
                                last4 = last4,
                                currency = "CNY"
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("保存账户")
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

// ---------- 常用商品 ----------
fun FreqItem.toEntry(accounts: List<Account>): Entry = Entry(
    id = System.currentTimeMillis(),
    category = category,
    product = name,
    buyer = "",
    accountId = accounts.firstOrNull()?.id?.toString() ?: "",
    currency = currency,
    amount = amount,
    isIncome = isIncome,
    note = note,
    date = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date()),
    ym = currentYm()
)

@Composable
fun FreqList(
    freqItems: List<FreqItem>,
    onDelete: (Long) -> Unit,
    onRecord: (FreqItem) -> Unit,
    onEdit: (FreqItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 96.dp)
    ) {
        if (freqItems.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(top = 80.dp), contentAlignment = Alignment.Center) {
                    Text(
                        "还没有常用商品，点下方 + 添加\n记账时点一下就能直接记",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            item {
                Text(
                    "点卡片直接记一笔",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(freqItems, key = { it.id }) { item ->
                FreqRow(
                    item = item,
                    onRecord = { onRecord(item) },
                    onDelete = { onDelete(item.id) },
                    onEdit = { onEdit(item) }
                )
            }
        }
    }
}

@Composable
fun FreqRow(item: FreqItem, onRecord: () -> Unit, onDelete: () -> Unit, onEdit: () -> Unit) {
    val icon = categoryIcon(item.category, item.isIncome)
    val subtitle = buildList {
        add(item.category)
        if (item.note.isNotBlank()) add(item.note)
    }.joinToString(" · ")
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onRecord() }
            .pointerInput(item.id) { detectTapGestures(onLongPress = { onEdit() }) }
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        contentDescription = item.category,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                (if (item.isIncome) "+" else "-") + currencySymbol(item.currency) + "%.2f".format(item.amount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (item.isIncome) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = "删除", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun FreqSheet(initial: FreqItem? = null, onDismiss: () -> Unit, onSave: (FreqItem) -> Unit) {
    val sheetState = rememberModalBottomSheetState()
    var isIncome by remember { mutableStateOf(initial?.isIncome ?: false) }
    var amountText by remember { mutableStateOf(initial?.amount?.toString() ?: "") }
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    val categories = if (isIncome) IncomeCategories else ExpenseCategories
    var category by remember { mutableStateOf(initial?.category ?: categories.first().name) }
    var currency by remember { mutableStateOf(initial?.currency ?: "CNY") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text(if (initial != null) "编辑常用商品" else "添加常用商品", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                "金额、分类先存好，支付方式记账时再选",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(selected = !isIncome, onClick = { isIncome = false; category = ExpenseCategories.first().name }, label = { Text("支出") })
                FilterChip(selected = isIncome, onClick = { isIncome = true; category = IncomeCategories.first().name }, label = { Text("收入") })
            }

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("商品名称（如：午餐、地铁）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("金额") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            categories.chunked(3).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    rowItems.forEach { info ->
                        FilterChip(
                            selected = category == info.name,
                            onClick = { category = info.name },
                            label = { Text(info.name) },
                            leadingIcon = { Icon(info.icon, contentDescription = info.name, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Text("币种", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Currencies.chunked(3).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    rowItems.forEach { c ->
                        FilterChip(
                            selected = currency == c.code,
                            onClick = { currency = c.code },
                            label = { Text("${c.symbol} ${c.label}") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("备注（可选）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    if (amount > 0 && name.isNotBlank()) {
                        onSave(
                            FreqItem(
                                id = initial?.id ?: System.currentTimeMillis(),
                                name = name.trim(),
                                category = category,
                                currency = currency,
                                amount = amount,
                                isIncome = isIncome,
                                note = note.trim()
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("保存常用商品")
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

// ---------- 付款方式（紧凑下拉，默认第一个账户） ----------
@Composable
private fun AccountDropdown(
    accounts: List<Account>,
    accountId: String,
    onSelect: (String) -> Unit
) {
    if (accounts.isEmpty()) {
        Text(
            "还没有账户，先到「账户」页添加",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
        return
    }
    var expanded by remember { mutableStateOf(false) }
    val selected = accounts.firstOrNull { it.id.toString() == accountId } ?: accounts.first()
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected.displayName(),
            onValueChange = {},
            readOnly = true,
            label = { Text("付款方式") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            accounts.forEach { acc ->
                DropdownMenuItem(
                    text = { Text(acc.displayName()) },
                    onClick = { onSelect(acc.id.toString()); expanded = false }
                )
            }
        }
    }
}

// ---------- 记一笔 ----------
@Composable
fun EntrySheet(accounts: List<Account>, freqItems: List<FreqItem>, onDismiss: () -> Unit, onSave: (Entry) -> Unit) {
    val sheetState = rememberModalBottomSheetState()
    var selectedFreq by remember { mutableStateOf<FreqItem?>(null) }
    var isIncome by remember { mutableStateOf(false) }
    var amountText by remember { mutableStateOf("") }
    var product by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val categories = if (isIncome) IncomeCategories else ExpenseCategories
    var category by remember { mutableStateOf(categories.first().name) }
    var accountId by remember { mutableStateOf(accounts.firstOrNull()?.id?.toString() ?: "") }
    var currency by remember { mutableStateOf("CNY") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text("记一笔", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(20.dp))

            if (freqItems.isNotEmpty()) {
                var freqExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = freqExpanded,
                    onExpandedChange = { freqExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedFreq?.name ?: "选择常用商品（可选）",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("常用商品") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = freqExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = freqExpanded,
                        onDismissRequest = { freqExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("手动填写") },
                            onClick = { selectedFreq = null; freqExpanded = false }
                        )
                        freqItems.forEach { item ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(item.name, style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            "${item.category} · " + (if (item.isIncome) "+" else "-") +
                                                currencySymbol(item.currency) + "%.2f".format(item.amount),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                onClick = { selectedFreq = item; freqExpanded = false }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            val f = selectedFreq
            if (f != null) {
                // 选中常用商品：其余记账项隐藏，只保留付款方式
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        categoryIcon(f.category, f.isIncome),
                        contentDescription = f.category,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(f.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                        Text(
                            "${f.category} · " + (if (f.isIncome) "+" else "-") +
                                currencySymbol(f.currency) + "%.2f".format(f.amount),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))

                AccountDropdown(accounts, accountId) { accountId = it }

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (accounts.isNotEmpty()) {
                            onSave(
                                Entry(
                                    id = System.currentTimeMillis(),
                                    category = f.category,
                                    product = f.name,
                                    buyer = "",
                                    accountId = accountId,
                                    currency = f.currency,
                                    amount = f.amount,
                                    isIncome = f.isIncome,
                                    note = f.note,
                                    date = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date()),
                                    ym = currentYm()
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("保存")
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilterChip(selected = !isIncome, onClick = { isIncome = false; category = ExpenseCategories.first().name }, label = { Text("支出") })
                    FilterChip(selected = isIncome, onClick = { isIncome = true; category = IncomeCategories.first().name }, label = { Text("收入") })
                }

                Spacer(Modifier.height(20.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("金额") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(20.dp))

                categories.chunked(3).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        rowItems.forEach { info ->
                            FilterChip(
                                selected = category == info.name,
                                onClick = { category = info.name },
                                label = { Text(info.name) },
                                leadingIcon = { Icon(info.icon, contentDescription = info.name, modifier = Modifier.size(18.dp)) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                OutlinedTextField(
                    value = product,
                    onValueChange = { product = it },
                    label = { Text(if (isIncome) "收入项目" else "购买商品") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(20.dp))

                AccountDropdown(accounts, accountId) { accountId = it }

                Spacer(Modifier.height(20.dp))

                Text("币种", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Currencies.chunked(3).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        rowItems.forEach { c ->
                            FilterChip(
                                selected = currency == c.code,
                                onClick = { currency = c.code },
                                label = { Text("${c.symbol} ${c.label}") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("备注（可选）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = {
                        val amount = amountText.toDoubleOrNull() ?: 0.0
                        if (amount > 0) {
                            onSave(
                                Entry(
                                    id = System.currentTimeMillis(),
                                    category = category,
                                    product = product.trim(),
                                    buyer = "",
                                    accountId = accountId,
                                    currency = currency,
                                    amount = amount,
                                    isIncome = isIncome,
                                    note = note.trim(),
                                    date = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date()),
                                    ym = currentYm()
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("保存")
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
