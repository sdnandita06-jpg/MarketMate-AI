package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.MarketMateDatabase
import com.example.data.local.SessionManager
import com.example.data.repository.MarketMateRepository
import com.example.data.repository.SampleAiRepository
import com.example.ui.screens.MarketMateApp
import com.example.ui.theme.MarketMateTheme
import com.example.ui.viewmodel.MarketMateViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = MarketMateDatabase.getInstance(applicationContext)
        val sessionManager = SessionManager(applicationContext)
        val repository = MarketMateRepository(database.marketMateDao(), sessionManager)
        val aiRepository = SampleAiRepository()

        setContent {
            MarketMateTheme {
                val vm: MarketMateViewModel = viewModel(
                    factory = MarketMateViewModel.provideFactory(repository, aiRepository)
                )
                MarketMateApp(viewModel = vm)
            }
        }
    }
}
