package com.nea14.wikispeciestree

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.nea14.wikispeciestree.common.ImagesHelper
import com.nea14.wikispeciestree.common.LanguageListItem
import com.nea14.wikispeciestree.common.RootData
import com.nea14.wikispeciestree.common.Translations
import com.nea14.wikispeciestree.common.dropdowns.GenericDropdown
import com.nea14.wikispeciestree.common.dropdowns.LanguagesViewModel
import com.nea14.wikispeciestree.tree.TreeActivity
import com.nea14.wikispeciestree.ui.theme.WikiSpeciesTreeTheme

class MainActivity : ComponentActivity() {

    private val _languagesViewModel: LanguagesViewModel by viewModels()
    private val _tipViewModel: TipOfTheDayViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LaunchedEffect(Unit) {
                _languagesViewModel.loadTranslationsBlocking()
                _languagesViewModel.loadLanguages()
                _tipViewModel.loadTip()
            }
            WikiSpeciesTreeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val isLoading1 = _languagesViewModel.isLoading.collectAsState().value
                    val isLoading2 = _tipViewModel.isLoading.collectAsState().value
                    if (isLoading1 || isLoading2) {
                        LoadingProgress()
                    }
                    val translations = RootData.translationRoot.collectAsState().value.translations
                    val tipOfTheDay by _tipViewModel.tipOfTheDay.collectAsState()
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(2.0f)
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            val languages by RootData.languagesList.collectAsState()
                            val langKey1 = RootData.selectedLanguageKey1.collectAsState().value
                            val langKey2 = RootData.selectedLanguageKey2.collectAsState().value
                            LanguagePanel(languages, langKey1, langKey2)
                            ViewTip(
                                tipOfTheDay = tipOfTheDay,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        val errorMessage1 by _languagesViewModel.errorMessage.collectAsState()
                        val errorMessage2 by _tipViewModel.errorMessage.collectAsState()
                        if (errorMessage1 != null || errorMessage2 != null) {
                            ErrorPanel(
                                errorMessage1 ?: errorMessage2,
                                translations,
                                tryAgain = {
                                    _languagesViewModel.clearError()
                                    _tipViewModel.clearError()

                                    _languagesViewModel.loadTranslations()
                                    _languagesViewModel.loadLanguages()
                                    _tipViewModel.loadTip()
                                }
                            )
                        } else {
                            FlowRow {
                                ToTreeButton(
                                    tipOfTheDay,
                                    translations,
                                    onClick = { openTree(tipOfTheDay?.species_id) }
                                )
                                Spacer(modifier = Modifier.weight(2.0f, true))
                                NextTipButton(
                                    translations,
                                    onClick = { _tipViewModel.loadTip() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun openTree(speciesId: Int?) {
        val intent = Intent(
            this@MainActivity,
            TreeActivity::class.java
        ).apply {
            if (speciesId == null) {
                putExtra("isTreeRoot", true)
            } else {
                putExtra("isTreeRoot", false)
                putExtra("selectedId", speciesId)
            }
        }
        startActivity(intent)
    }
}

@Composable
fun ToTreeButton(tipOfTheDay: TipOfTheDay?, translations: Translations?, onClick: () -> Unit) {
    Button(
        onClick = {
            onClick()
        },
        modifier = Modifier
            .padding(8.dp)
    ) {
        val openInTreeResource =
            if (tipOfTheDay?.species_id != null) {
                R.drawable.eye
            } else {
                R.drawable.diagram_3
            }
        val openInTreeButtonText =
            if (tipOfTheDay?.species_id != null) {
                translations?.show_in_tree ?: "Show in Tree"
            } else {
                translations?.to_tree ?: "To the Tree"
            }
        Icon(
            painter = painterResource(openInTreeResource),
            contentDescription = null
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(openInTreeButtonText)
    }
}

@Composable
fun NextTipButton(translations: Translations?, onClick: () -> Unit) {
    Button(
        onClick = { onClick() },
        modifier = Modifier
            .padding(8.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.chevron_double_right),
            contentDescription = null
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(translations?.next_fact ?: "Next fact")
    }
}

@Composable
fun LoadingProgress() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .pointerInput(Unit) { },   // пустой обработчик съедает все касания
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Color.White)
    }
}

@Composable
fun LanguagePanel(languages: List<LanguageListItem>, langKey1: String, langKey2: String) {

    // свой выбор для каждого дропдауна
    val selectedLanguage1 =
        languages.firstOrNull { it.lang_key == langKey1 }
            ?: LanguageListItem("auto", "(Auto)", false)
    val selectedLanguage2 =
        languages.firstOrNull { it.lang_key == langKey2 }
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
        if (tipOfTheDay.image_url != null) {
            val imageUrl = ImagesHelper.correctImageUrl(tipOfTheDay.image_url)
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .crossfade(true)          // плавное появление
                    .listener(
                        onSuccess = { _, result ->
                            Log.d("CoilDebug", "OK: ${result.dataSource}")
                        },
                        onError = { _, result ->
                            Log.e("CoilDebug", "imageUrl: $imageUrl")
                            Log.e("CoilDebug", "Ошибка загрузки", result.throwable)
                        }
                    )
                    .build(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.image),
                error = painterResource(R.drawable.x)
            )
        }
        Text(
            text = tipOfTheDay.tip_text,
            modifier = modifier
        )
    }
}

@Composable
fun ErrorPanel(errorMessage: String?, translations: Translations?, tryAgain: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Red.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                translations?.network_error ?: "Check your internet connection",
                fontWeight = FontWeight.Bold
            )
            if (errorMessage != null) {
                Text(errorMessage)
            }
            Button(onClick = {
                tryAgain()
            }) {
                Icon(
                    painter = painterResource(R.drawable.arrow_clockwise),
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(translations?.try_again ?: "Try again")
            }
        }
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
