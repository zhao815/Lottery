// SPDX-License-Identifier: GPL-3.0-or-later

package com.example.lottery.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class NoticeItem(val title: String, val body: String)

private val notices = listOf(
    NoticeItem(
        "这是什么",
        "一个自己用的彩票历史数据工具：看开奖记录、看统计、抽一组号码。仅供个人娱乐与数据学习。"
    ),
    NoticeItem(
        "数据从哪来",
        "开奖数据来自开源项目 ai-caipiao（GitHub，MIT 许可），它每天从官方开奖公告同步最近 150 期。"
            + "本应用不做数据推测，只读取与展示。"
    ),
    NoticeItem(
        "统计是什么",
        "出现次数、冷热号、遗漏、和值，都是对历史开奖的计数与排序，只描述过去。"
            + "每期开奖是独立随机事件，历史数据里没有下一期的信息。"
    ),
    NoticeItem(
        "选号是什么",
        "随机、热号、冷号、遗漏四种方式，候选池来自真实统计，抽取是随机的。"
            + "任何选法都无法提高中奖概率。"
    ),
    NoticeItem(
        "免责",
        "本应用不做号码推荐，不售彩票，不构成任何投注建议。请理性看待，量力而行。"
    )
)

@Composable
fun FirstRunNotice(onAccept: () -> Unit) {
    AlertDialog(
        onDismissRequest = { },
        title = { Text("使用前说明") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                notices.forEach { item ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            item.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            item.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "许可",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "本应用以 GPL-3.0 开源。开奖数据遵循 MIT 许可，版权归 AI-CaiPiao（2026）。完整声明见项目内 LICENSE 与 THIRD_PARTY_NOTICES.md。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(Modifier.height(8.dp)) { }
            }
        },
        confirmButton = {
            TextButton(onClick = onAccept) {
                Text("我知道了，开始使用")
            }
        }
    )
}
