package com.nea14.wikispeciestree

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.nea14.wikispeciestree.ui.theme.WikiSpeciesTreeTheme

class MainActivity : ComponentActivity() {

    private val viewModel: TipOfTheDayViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LaunchedEffect(Unit) {
                viewModel.load()
            }
            WikiSpeciesTreeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ViewTip(
                        tipOfTheDay = viewModel.tipOfTheDay,
                        modifier = Modifier.padding(innerPadding)
                    )
                    ErrorAlert(
                        errorMessage = viewModel.errorMessage,
                        onDismiss = { viewModel.clearError() }
                    )
                }
            }
        }
    }
}


@Composable
fun ViewTip(tipOfTheDay: TipOfTheDay?, modifier: Modifier) {
    if (tipOfTheDay != null) {
        Text(
            text = "Hello ${tipOfTheDay.tip_text}!",
            modifier = modifier
        )
    }
}

@Composable
fun ErrorAlert(errorMessage: String?, onDismiss: () -> Unit) {
    if (errorMessage != null) {
        androidx.compose.material3.AlertDialog(
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(
                    onClick = { onDismiss() }) {
                    Text("OK")
                }
            },
            onDismissRequest = { onDismiss() }
        )
    }
}

/*
@Preview(showBackground = true)
@Composable
fun ViewTipPreview() {
    WikiSpeciesTreeTheme {
        ViewTip("Android")
    }
}*/
