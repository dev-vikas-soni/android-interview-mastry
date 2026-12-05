package com.example.offlinefeed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.offlinefeed.data.ServiceLocator
import com.example.offlinefeed.ui.FeedScreen
import com.example.offlinefeed.ui.FeedViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FeedViewModel(ServiceLocator.repository(applicationContext)) as T
            }
        }
        val viewModel = ViewModelProvider(this, factory)[FeedViewModel::class.java]

        setContent {
            MaterialTheme {
                Surface {
                    FeedScreen(viewModel)
                }
            }
        }
    }
}
