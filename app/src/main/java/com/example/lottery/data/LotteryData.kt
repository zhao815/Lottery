// SPDX-License-Identifier: GPL-3.0-or-later

package com.example.lottery.data

enum class BallTone { RED, BLUE, NEUTRAL }

enum class LotteryType(
    val key: String,
    val displayName: String,
    val asset: String,
    val remoteUrls: List<String>,
    val frontCount: Int,
    val backCount: Int,
    val frontMin: Int,
    val frontMax: Int,
    val backMin: Int,
    val backMax: Int,
    val frontLabel: String,
    val backLabel: String,
    val frontTone: BallTone,
    val backTone: BallTone,
    val repeatable: Boolean = false,
) {
    SSQ(
        "ssq", "双色球", "ssq.csv",
        listOf(
            "https://raw.githubusercontent.com/ai-caipiao/ai-caipiao/main/data/ssq.csv",
            "https://gh-proxy.com/https://raw.githubusercontent.com/ai-caipiao/ai-caipiao/main/data/ssq.csv",
            "https://cdn.jsdelivr.net/gh/ai-caipiao/ai-caipiao@main/data/ssq.csv"
        ),
        6, 1, 1, 33, 1, 16, "红球", "蓝球", BallTone.RED, BallTone.BLUE
    ),
    DLT(
        "dlt", "大乐透", "dlt.csv",
        listOf(
            "https://raw.githubusercontent.com/ai-caipiao/ai-caipiao/main/data/dlt.csv",
            "https://gh-proxy.com/https://raw.githubusercontent.com/ai-caipiao/ai-caipiao/main/data/dlt.csv",
            "https://cdn.jsdelivr.net/gh/ai-caipiao/ai-caipiao@main/data/dlt.csv"
        ),
        5, 2, 1, 35, 1, 12, "前区", "后区", BallTone.RED, BallTone.BLUE
    ),
    FC3D(
        "fc3d", "福彩3D", "fc3d.csv",
        listOf(
            "https://raw.githubusercontent.com/ai-caipiao/ai-caipiao/main/data/fc3d.csv",
            "https://gh-proxy.com/https://raw.githubusercontent.com/ai-caipiao/ai-caipiao/main/data/fc3d.csv",
            "https://cdn.jsdelivr.net/gh/ai-caipiao/ai-caipiao@main/data/fc3d.csv"
        ),
        3, 0, 0, 9, 0, 0, "号码", "", BallTone.NEUTRAL, BallTone.NEUTRAL, repeatable = true
    ),
    PL3(
        "pl3", "排列3", "pl3.csv",
        listOf(
            "https://raw.githubusercontent.com/ai-caipiao/ai-caipiao/main/data/pl3.csv",
            "https://gh-proxy.com/https://raw.githubusercontent.com/ai-caipiao/ai-caipiao/main/data/pl3.csv",
            "https://cdn.jsdelivr.net/gh/ai-caipiao/ai-caipiao@main/data/pl3.csv"
        ),
        3, 0, 0, 9, 0, 0, "号码", "", BallTone.NEUTRAL, BallTone.NEUTRAL, repeatable = true
    ),
    PL5(
        "pl5", "排列5", "pl5.csv",
        listOf(
            "https://raw.githubusercontent.com/ai-caipiao/ai-caipiao/main/data/pl5.csv",
            "https://gh-proxy.com/https://raw.githubusercontent.com/ai-caipiao/ai-caipiao/main/data/pl5.csv",
            "https://cdn.jsdelivr.net/gh/ai-caipiao/ai-caipiao@main/data/pl5.csv"
        ),
        5, 0, 0, 9, 0, 0, "号码", "", BallTone.NEUTRAL, BallTone.NEUTRAL, repeatable = true
    ),
    KL8(
        "kl8", "快乐8", "kl8.csv",
        listOf(
            "https://raw.githubusercontent.com/ai-caipiao/ai-caipiao/main/data/kl8.csv",
            "https://gh-proxy.com/https://raw.githubusercontent.com/ai-caipiao/ai-caipiao/main/data/kl8.csv",
            "https://cdn.jsdelivr.net/gh/ai-caipiao/ai-caipiao@main/data/kl8.csv"
        ),
        20, 0, 1, 80, 0, 0, "号码", "", BallTone.NEUTRAL, BallTone.NEUTRAL
    );

    companion object {
        fun fromKey(key: String): LotteryType = entries.firstOrNull { it.key == key } ?: SSQ
    }
}

data class Draw(
    val issue: String,
    val date: String,
    val front: List<Int>,
    val back: List<Int>,
    val sum: Int,
    val span: Int,
    val oddCount: Int,
)

fun parseCsv(csv: String, type: LotteryType): List<Draw> {
    val rows = csv.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toList()
    if (rows.isEmpty()) return emptyList()
    val need = 2 + type.frontCount + type.backCount
    return rows.drop(1).mapNotNull { line ->
        val parts = line.split(",").map { it.trim() }
        if (parts.size < need) return@mapNotNull null
        val front = parts.subList(2, 2 + type.frontCount)
            .map { it.toIntOrNull() ?: return@mapNotNull null }
        val back = parts.subList(2 + type.frontCount, need)
            .map { it.toIntOrNull() ?: return@mapNotNull null }
        fun num(index: Int): Int = parts.getOrNull(index)?.toIntOrNull() ?: 0
        Draw(
            issue = parts[0],
            date = parts[1],
            front = front,
            back = back,
            sum = num(need),
            span = num(need + 1),
            oddCount = num(need + 2),
        )
    }
}
