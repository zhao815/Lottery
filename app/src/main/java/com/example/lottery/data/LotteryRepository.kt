// SPDX-License-Identifier: GPL-3.0-or-later

package com.example.lottery.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class LotteryRepository(private val context: Context) {

    private fun cacheFile(type: LotteryType) = File(context.filesDir, type.asset)

    fun loadFromAssets(type: LotteryType): List<Draw> {
        val text = context.assets.open(type.asset).bufferedReader().use { it.readText() }
        return parseCsv(text, type)
    }

    fun loadCached(type: LotteryType): List<Draw> {
        val file = cacheFile(type)
        val text = if (file.exists()) {
            file.readText()
        } else {
            context.assets.open(type.asset).bufferedReader().use { it.readText() }
        }
        return parseCsv(text, type)
    }

    suspend fun refresh(type: LotteryType): RefreshResult = withContext(Dispatchers.IO) {
        var lastError = "网络错误"
        for (url in type.remoteUrls) {
            try {
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.connectTimeout = 8000
                connection.readTimeout = 8000
                val text = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
                val draws = parseCsv(text, type)
                if (draws.isNotEmpty()) {
                    cacheFile(type).writeText(text)
                    return@withContext RefreshResult.Success(draws.size)
                }
                lastError = "数据为空"
            } catch (e: Exception) {
                lastError = when (e) {
                    is java.net.UnknownHostException -> "域名解析失败，可能没联网"
                    is java.net.ConnectException -> "连接被服务器拒绝"
                    is java.net.SocketTimeoutException -> "连接超时"
                    is java.io.IOException -> "网络中断"
                    else -> "网络异常"
                }
            }
        }
        RefreshResult.Failure(lastError)
    }
}

sealed class RefreshResult {
    data class Success(val count: Int) : RefreshResult()
    data class Failure(val message: String) : RefreshResult()
}

data class NumberStat(val number: Int, val count: Int, val omission: Int)

object LotteryStats {
    fun statsFor(draws: List<Draw>, min: Int, max: Int, pick: (Draw) -> List<Int>): List<NumberStat> {
        val counts = IntArray(max + 1)
        draws.forEach { draw ->
            pick(draw).forEach { n ->
                if (n in 0..max) counts[n]++
            }
        }
        return (min..max).map { n ->
            var omission = draws.size
            for (i in draws.indices) {
                if (n in pick(draws[i])) {
                    omission = i
                    break
                }
            }
            NumberStat(n, counts[n], omission)
        }
    }

    fun frontStats(draws: List<Draw>, type: LotteryType): List<NumberStat> =
        statsFor(draws, type.frontMin, type.frontMax) { it.front }

    fun backStats(draws: List<Draw>, type: LotteryType): List<NumberStat> =
        if (type.backCount == 0) emptyList()
        else statsFor(draws, type.backMin, type.backMax) { it.back }
}

enum class PickStrategy(val label: String) {
    RANDOM("随机"),
    HOT("热号"),
    COLD("冷号"),
    MISSING("遗漏");

    companion object {
        fun fromLabel(label: String): PickStrategy = entries.first { it.label == label }
    }
}

object LotteryPicker {
    fun randomPick(type: LotteryType): Pair<List<Int>, List<Int>> {
        val front = if (type.repeatable) {
            // 数位型彩种（福彩3D/排列3/排列5）每一位独立、允许重复，不能去重
            List(type.frontCount) { (type.frontMin..type.frontMax).random() }
        } else {
            (type.frontMin..type.frontMax).shuffled().take(type.frontCount).sorted()
        }
        val back = if (type.backCount > 0) {
            (type.backMin..type.backMax).shuffled().take(type.backCount).sorted()
        } else {
            emptyList()
        }
        return Pair(front, back)
    }

    fun pick(type: LotteryType, draws: List<Draw>, strategy: PickStrategy): Pair<List<Int>, List<Int>> {
        if (strategy == PickStrategy.RANDOM || draws.isEmpty()) return randomPick(type)

        fun choose(stats: List<NumberStat>, need: Int, candidatePool: Int, repeatable: Boolean): List<Int> {
            if (stats.isEmpty() || need == 0) return emptyList()
            val ordered = when (strategy) {
                PickStrategy.HOT -> stats.sortedByDescending { it.count }
                PickStrategy.COLD -> stats.sortedBy { it.count }
                PickStrategy.MISSING -> stats.sortedByDescending { it.omission }
                PickStrategy.RANDOM -> stats
            }
            val poolSize = maxOf(need * 2, candidatePool).coerceAtMost(ordered.size)
            val pool = ordered.take(poolSize).map { it.number }
            return if (repeatable) {
                // 数位型彩种从候选池里有放回抽取，允许同一位重复，且保留抽取顺序
                List(need) { pool.random() }
            } else {
                pool.shuffled().take(need).sorted()
            }
        }

        val front = choose(
            LotteryStats.frontStats(draws, type),
            type.frontCount,
            (type.frontMax - type.frontMin + 1) / 3,
            type.repeatable
        )
        val back = choose(
            LotteryStats.backStats(draws, type),
            type.backCount,
            if (type.backCount > 0) (type.backMax - type.backMin + 1) / 2 else 0,
            false
        )
        return Pair(front, back)
    }
}
