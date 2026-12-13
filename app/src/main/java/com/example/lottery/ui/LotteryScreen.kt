// SPDX-License-Identifier: GPL-3.0-or-later

package com.example.lottery.ui

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lottery.data.BallTone
import com.example.lottery.data.Draw
import com.example.lottery.data.LotteryPicker
import com.example.lottery.data.LotteryRepository
import com.example.lottery.data.LotteryStats
import com.example.lottery.data.LotteryType
import com.example.lottery.data.NumberStat
import com.example.lottery.data.PickStrategy
import com.example.lottery.data.RefreshResult
import kotlinx.coroutines.launch

private val RedBall = Color(0xFFC62828)
private val BlueBall = Color(0xFF1565C0)
private val NeutralBall = Color(0xFF455A64)

@Composable
private fun Ball(
    number: Int,
    tone: BallTone,
    modifier: Modifier = Modifier,
    pad: Boolean = true
) {
    val (bg, fg) = when (tone) {
        BallTone.RED -> Pair(RedBall, Color.White)
        BallTone.BLUE -> Pair(BlueBall, Color.White)
        BallTone.NEUTRAL -> Pair(NeutralBall, Color.White)
    }
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (pad) number.toString().padStart(2, '0') else number.toString(),
            color = fg,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LotteryApp(repository: LotteryRepository) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("lottery_prefs", Context.MODE_PRIVATE) }

    var showNotice by remember { mutableStateOf(!prefs.getBoolean("notice_accepted_v1", false)) }
    var currentKey by rememberSaveable { mutableStateOf(LotteryType.SSQ.key) }
    val current = LotteryType.fromKey(currentKey)
    var draws by remember(currentKey) { mutableStateOf(repository.loadCached(current)) }
    var tab by rememberSaveable { mutableStateOf(0) }
    var menuExpanded by remember { mutableStateOf(false) }
    var refreshing by remember { mutableStateOf(false) }

    fun switchType(type: LotteryType) {
        currentKey = type.key
        menuExpanded = false
    }

    fun doRefresh() {
        scope.launch {
            refreshing = true
            when (val result = repository.refresh(current)) {
                is RefreshResult.Success -> {
                    draws = repository.loadCached(current)
                    snackbarHostState.showSnackbar("已更新 ${result.count} 期")
                }
                is RefreshResult.Failure -> {
                    snackbarHostState.showSnackbar("更新失败：${result.message}，继续使用本地数据")
                }
            }
            refreshing = false
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Box {
                        OutlinedButton(onClick = { menuExpanded = true }) {
                            Text(current.displayName)
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            LotteryType.entries.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type.displayName) },
                                    onClick = { switchType(type) }
                                )
                            }
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showNotice = true }) {
                        Icon(Icons.Default.Info, contentDescription = "使用说明")
                    }
                    IconButton(onClick = { doRefresh() }, enabled = !refreshing) {
                        if (refreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "更新数据")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                    label = { Text("开奖") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                    label = { Text("统计") }
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Icon(Icons.Default.Star, contentDescription = null) },
                    label = { Text("选号") }
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (tab) {
                0 -> HistoryTab(draws, current)
                1 -> StatsTab(draws, current)
                2 -> PickTab(current, draws)
            }
        }
    }

    if (showNotice) {
        FirstRunNotice {
            prefs.edit().putBoolean("notice_accepted_v1", true).apply()
            showNotice = false
        }
    }
}

@Composable
private fun ChipButton(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .border(
                1.dp,
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistoryTab(draws: List<Draw>, type: LotteryType) {
    if (draws.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("暂无数据")
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        items(draws, key = { it.issue }) { draw ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("第 ${draw.issue} 期", style = MaterialTheme.typography.labelLarge)
                        Text(
                            draw.date,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        draw.front.forEach { Ball(it, type.frontTone, pad = !type.repeatable) }
                        if (type.backCount > 0 && draw.back.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(width = 1.dp, height = 22.dp)
                                    .background(
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                        RoundedCornerShape(0.5.dp)
                                    )
                            )
                            draw.back.forEach { Ball(it, type.backTone, pad = !type.repeatable) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
private fun StatChip(stat: NumberStat, type: LotteryType, unit: String, useOmission: Boolean) {
    val value = if (useOmission) stat.omission else stat.count
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Ball(stat.number, type.frontTone, modifier = Modifier.size(26.dp), pad = !type.repeatable)
        Text("$value $unit", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun StatRow(items: List<NumberStat>, type: LotteryType, unit: String, useOmission: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { stat ->
                    Box(modifier = Modifier.weight(1f)) {
                        StatChip(stat, type, unit, useOmission)
                    }
                }
            }
        }
    }
}

@Composable
private fun SumChart(sums: List<Int>, modifier: Modifier = Modifier) {
    if (sums.isEmpty()) return
    val barColor = MaterialTheme.colorScheme.primary
    val max = sums.max()
    val min = sums.min()
    val span = (max - min).coerceAtLeast(1)

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            val n = sums.size
            val slot = size.width / n
            val barWidth = (slot * 0.7f).coerceAtLeast(1f)
            val radius = CornerRadius(barWidth / 2f, barWidth / 2f)
            sums.forEachIndexed { index, sum ->
                // 纵轴按本窗口的最小-最大和值缩放，保留 12% 底部余量，避免看成一条平线
                val ratio = 0.12f + 0.88f * ((sum - min).toFloat() / span)
                val barHeight = size.height * ratio
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(index * slot + (slot - barWidth) / 2f, size.height - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = radius
                )
            }
        }
    }
}

@Composable
private fun StatsTab(draws: List<Draw>, type: LotteryType) {
    var window by remember { mutableStateOf(100) }
    val recent = remember(draws, window) { draws.take(window) }

    if (recent.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("暂无数据") }
        return
    }

    val stats = remember(recent, type) { LotteryStats.frontStats(recent, type) }
    val hot = remember(stats) { stats.sortedByDescending { it.count }.take(6) }
    val cold = remember(stats) { stats.sortedBy { it.count }.take(6) }
    val missing = remember(stats) { stats.sortedByDescending { it.omission }.take(8) }
    val sums = remember(recent) { recent.map { it.sum } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(50, 100, 150).forEach { w ->
                    ChipButton(
                        text = "${w}期",
                        selected = window == w,
                        modifier = Modifier.weight(1f),
                        onClick = { window = w }
                    )
                }
            }
        }
        item { SectionTitle("和值走势（近 ${recent.size} 期）") }
        item { SumChart(sums, Modifier.fillMaxWidth().height(140.dp)) }
        item {
            Text(
                "每根柱子是一期的号码总和，纵轴按本窗口最小～最大和值缩放。它只反映历史，不含下期信息。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        item { SectionTitle("热号（近 ${recent.size} 期出现最多）") }
        item { StatRow(hot, type, "次") }
        item { SectionTitle("冷号（近 ${recent.size} 期出现最少）") }
        item { StatRow(cold, type, "次") }
        item { SectionTitle("遗漏最久（距上次出现）") }
        item { StatRow(missing, type, "期", useOmission = true) }
        item {
            Text(
                "统计基于最近 ${recent.size} 期，仅供参考。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PickTab(type: LotteryType, draws: List<Draw>) {
    var strategy by remember { mutableStateOf(PickStrategy.RANDOM) }
    var result by remember { mutableStateOf<Pair<LotteryType, Pair<List<Int>, List<Int>>>?>(null) }
    val visibleResult = result?.takeIf { it.first == type }?.second

    val hint = when (strategy) {
        PickStrategy.RANDOM -> "从全部号码里随机抽"
        PickStrategy.HOT -> "从最近出现次数最多的号码里抽"
        PickStrategy.COLD -> "从最近出现次数最少的号码里抽"
        PickStrategy.MISSING -> "从最久没开出的号码里抽"
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("${type.displayName} · 选号", style = MaterialTheme.typography.titleMedium)

        Text("选号方式", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PickStrategy.entries.forEach { s ->
                ChipButton(
                    text = s.label,
                    selected = strategy == s,
                    modifier = Modifier.weight(1f),
                    onClick = { strategy = s }
                )
            }
        }
        Text(
            hint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Button(
            onClick = { result = Pair(type, LotteryPicker.pick(type, draws, strategy)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("选一组")
        }

        visibleResult?.let { (front, back) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("${type.frontLabel}（${type.frontCount} 个）",
                        style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        front.forEach { Ball(it, type.frontTone, pad = !type.repeatable) }
                    }
                    if (back.isNotEmpty()) {
                        Spacer(Modifier.height(16.dp))
                        Text("${type.backLabel}（${type.backCount} 个）",
                            style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            back.forEach { Ball(it, type.backTone, pad = !type.repeatable) }
                        }
                    }
                }
            }
        }

        Text(
            "说明：热号/冷号/遗漏都是按最近 ${draws.size} 期真实统计结果挑选候选，再从中随机抽取。" +
                "开奖是独立随机事件，任何选法都无法提高中奖概率，仅供娱乐。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Start
        )
    }
}
