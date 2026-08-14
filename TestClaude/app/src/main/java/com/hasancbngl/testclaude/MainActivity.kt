package com.hasancbngl.testclaude

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hasancbngl.testclaude.ui.navigation.TodoNavHost
import com.hasancbngl.testclaude.ui.theme.TestClaudeTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TestClaudeTheme {
                TodoNavHost()
            }
        }
    }
}
