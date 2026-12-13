// SPDX-License-Identifier: GPL-3.0-or-later

package com.example.lottery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.lottery.data.LotteryRepository
import com.example.lottery.ui.LotteryApp
import com.example.lottery.ui.theme.LotteryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = LotteryRepository(this)
        setContent {
            LotteryTheme {
                LotteryApp(repository)
            }
        }
    }
}
