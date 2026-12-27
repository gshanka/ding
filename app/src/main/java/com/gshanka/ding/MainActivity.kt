package com.gshanka.ding

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gshanka.ding.data.InboxRepository
import com.gshanka.ding.sms.SmsMessageConnector
import com.gshanka.ding.ui.DingTheme
import com.gshanka.ding.ui.InboxScreen
import com.gshanka.ding.ui.InboxViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val repository = remember {
                InboxRepository(listOf(SmsMessageConnector(applicationContext)))
            }
            val viewModel: InboxViewModel = viewModel(
                factory = InboxViewModel.factory(repository)
            )
            DingTheme {
                InboxScreen(viewModel = viewModel)
            }
        }
    }
}
