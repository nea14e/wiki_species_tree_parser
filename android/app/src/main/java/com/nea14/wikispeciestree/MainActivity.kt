package com.nea14.wikispeciestree

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.nea14.wikispeciestree.common.LanguageListItem
import com.nea14.wikispeciestree.common.RootData
import com.nea14.wikispeciestree.common.dropdowns.GenericDropdown
import com.nea14.wikispeciestree.common.dropdowns.LanguagesViewModel
import com.nea14.wikispeciestree.ui.theme.WikiSpeciesTreeTheme

class MainActivity : ComponentActivity() {

    private val _languagesViewModel: LanguagesViewModel by viewModels()
    private val _tipViewModel: TipOfTheDayViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LaunchedEffect(Unit) {
                _languagesViewModel.loadTranslations()
                _languagesViewModel.loadLanguages()
                _tipViewModel.loadTip()
            }
            WikiSpeciesTreeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val translations = RootData.translationRoot.collectAsState().value.translations
                    Column(modifier = Modifier.padding(16.dp)) {
                        LanguagePanel(_languagesViewModel)
                        val tipOfTheDay by _tipViewModel.tipOfTheDay.collectAsState()
                        ViewTip(
                            tipOfTheDay = tipOfTheDay,
                            modifier = Modifier.padding(innerPadding)
                        )
                        Button(
                            onClick = { _tipViewModel.loadTip() },
                            modifier = Modifier.padding(0.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.chevron_double_right),
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(translations?.next_fact ?: "Next fact")
                        }
                        val errorMessage by _languagesViewModel.errorMessage.collectAsState()
                        ErrorAlert(
                            errorMessage = errorMessage,
                            onDismiss = { _languagesViewModel.clearError() }
                        )
                        val errorMessage2 by _tipViewModel.errorMessage.collectAsState()
                        ErrorAlert(
                            errorMessage = errorMessage2,
                            onDismiss = { _tipViewModel.clearError() }
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun LanguagePanel(languagesViewModel: LanguagesViewModel) {
    val languages by languagesViewModel.languages.collectAsState()

    // свой выбор для каждого дропдауна
    val selectedLanguage1 =
        languages.firstOrNull { it.lang_key == RootData.selectedLanguageKey1.collectAsState().value }
            ?: LanguageListItem("auto", "(Auto)", false)
    val selectedLanguage2 =
        languages.firstOrNull { it.lang_key == RootData.selectedLanguageKey2.collectAsState().value }
            ?: LanguageListItem("latin", "Latin", false)

    Column(modifier = Modifier.padding(16.dp)) {
        GenericDropdown(
            items = languages,
            selected = selectedLanguage1,
            onSelected = {
                RootData.selectedLanguageKey1.value = it.lang_key
                println("New language1: ${it.comment}")
            },
            itemLabel = { it.comment },
            label = "Язык 1"
        )

        Spacer(modifier = Modifier.height(16.dp))

        GenericDropdown(
            items = languages,
            selected = selectedLanguage2,
            onSelected = {
                RootData.selectedLanguageKey2.value = it.lang_key
                println("New language1: ${it.comment}")
            },
            itemLabel = { it.comment },
            label = "Язык 2"
        )
    }
}

@Composable
fun ViewTip(tipOfTheDay: TipOfTheDay?, modifier: Modifier) {
    if (tipOfTheDay != null) {
        Text(
            text = tipOfTheDay.tip_text,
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
