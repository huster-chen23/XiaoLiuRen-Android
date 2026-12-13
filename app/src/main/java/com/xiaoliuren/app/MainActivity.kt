package com.xiaoliuren.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.xiaoliuren.app.ui.ChatScreen
import com.xiaoliuren.app.ui.MainViewModel
import com.xiaoliuren.app.ui.theme.XiaoLiuRenTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            XiaoLiuRenTheme {
                ChatScreen(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshCalendar()
    }
}
