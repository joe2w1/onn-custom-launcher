package com.joe2w1.onnlauncher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.joe2w1.onnlauncher.ui.home.HomeScreen
import com.joe2w1.onnlauncher.ui.home.HomeViewModel
import com.joe2w1.onnlauncher.ui.theme.LauncherTheme

class MainActivity : ComponentActivity() {
    private val viewModel: HomeViewModel by viewModels { HomeViewModel.Factory }

    /** Bumped when Home is pressed while this (singleTask) activity already exists. */
    private var homePressCount by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LauncherTheme {
                HomeScreen(viewModel, homePressCount)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) homePressCount++
    }
}
