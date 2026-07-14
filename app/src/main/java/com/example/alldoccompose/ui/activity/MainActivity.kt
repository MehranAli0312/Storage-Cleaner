package com.example.alldoccompose.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.alldoccompose.ui.screens.MainScreen
import com.example.alldoccompose.widget.WidgetNavigation

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WidgetNavigation.handleIntent(intent)

        goToNext()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        WidgetNavigation.handleIntent(intent)
    }

    private fun goToNext() {
        setContent {
            MainScreen()
        }
    }

}