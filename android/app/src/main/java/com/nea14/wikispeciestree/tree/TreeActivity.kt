package com.nea14.wikispeciestree.tree

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.nea14.wikispeciestree.R
import com.nea14.wikispeciestree.common.ImagesHelper
import com.nea14.wikispeciestree.common.PulsePlaceholder
import com.nea14.wikispeciestree.common.RootData
import com.nea14.wikispeciestree.common.Translations
import com.nea14.wikispeciestree.common.dropdowns.GenericDropdown
import com.nea14.wikispeciestree.ui.theme.WikiSpeciesTreeTheme

val ITEM_IMAGE_SIZE = 200.dp
val ITEM_CARD_HEIGHT = 310.dp

class TreeActivity : ComponentActivity() {

    private val _viewModel: TreeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        readIntent()
        setContent {
            WikiSpeciesTreeTheme {
                val translations = RootData.translationRoot.collectAsState().value.translations
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Column(modifier = Modifier.padding(innerPadding)) {
                        OptionsBar(translations, _viewModel)
                        val tree = _viewModel.tree.collectAsState().value
                        if (tree != null) {
                            TreeView(tree, translations, _viewModel)
                        }
                    }
                }
            }
        }
    }

    fun readIntent() {
        val isTreeRoot = intent.getBooleanExtra("isTreeRoot", true)
        if (isTreeRoot) {
            _viewModel.id.value = null
        } else {
            _viewModel.id.value = intent.getIntExtra("selectedId", -1)
        }
    }
}

@Composable
fun OptionsBar(translations: Translations?, viewModel: TreeViewModel) {
    Surface(
        color = colorResource(android.R.color.background_light),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            val parentModeItemsList = viewModel.parentModeItemsList.collectAsState().value
            val selectedParentMode = viewModel.parentMode.collectAsState().value
            GenericDropdown(
                items = parentModeItemsList,
                selected = parentModeItemsList.first { it.parentMode == selectedParentMode },
                onSelected = { viewModel.selectParentMode(it) },
                itemLabel = { it.title },
                label = translations?.tree_details_level ?: "Tree details level"
            )
        }
    }
}

@Composable
fun TreeView(
    tree: Tree,
    translations: Translations?,
    viewModel: TreeViewModel,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        contentPadding = PaddingValues(8.dp)
    ) {
        items(tree.levels, key = { it.hashCode() }) { level ->
            LevelView(level, translations, viewModel)
        }
    }
}

@Composable
fun LevelView(level: Level, translations: Translations?, viewModel: TreeViewModel) {
    Column(
        modifier = Modifier
            .padding(8.dp)
    ) {
        Text(level.rank_for_language1 ?: level.rank_latin ?: "---", fontWeight = FontWeight.Bold)
        if (level.items.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(8.dp)
            ) {
                items(level.items, key = { it.id }) { item ->
                    ItemView(item, translations, viewModel)
                }
                if (level.load_more_count != null && level.load_more_count > 0) {
                    item(key = level.load_more_count) {
                        LoadMoreView(level, translations, viewModel)
                    }
                }
            }
        }
        Spacer(
            modifier = Modifier
                .background(Color(150, 150, 150))
                .fillMaxWidth()
                .height(4.dp)
        )
    }
}

@Composable
fun ItemView(item: Item, translations: Translations?, viewModel: TreeViewModel) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { viewModel.selectItem(item) }
            .background(
                colorResource(
                    when {
                        item.is_selected -> R.color.item_selected_background
                        item.is_expanded -> R.color.item_expanded_background
                        else -> R.color.item_regular_background
                    }
                )
            )
            .height(ITEM_CARD_HEIGHT)
            .border(
                2.dp, colorResource(
                    when {
                        item.is_selected -> R.color.item_selected_accent
                        item.is_expanded -> R.color.item_expanded_accent
                        else -> R.color.item_regular_accent
                    }
                )
            )
            .padding(8.dp)
    ) {
        val imageUrl = if (item.image_url != null)
            ImagesHelper.correctImageUrl(item.image_url) else null
        if (imageUrl == null) {
            Image(
                painter = painterResource(R.drawable.image),
                contentDescription = null,
                modifier = Modifier.size(ITEM_IMAGE_SIZE),
                contentScale = ContentScale.Fit
            )
        } else {
            SubcomposeAsyncImage(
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
                    .size(ITEM_IMAGE_SIZE, ITEM_IMAGE_SIZE)
                    .background(
                        colorResource(
                            when {
                                item.is_selected -> R.color.item_selected_accent
                                item.is_expanded -> R.color.item_expanded_accent
                                else -> R.color.item_regular_accent
                            }
                        )
                    ),
                contentScale = ContentScale.Fit,
                loading = {
                    PulsePlaceholder(Modifier.fillMaxSize())
                },
                error = {
                    // Не загрузилось — иконка ошибки
                    Image(
                        painter = painterResource(R.drawable.x),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            )
        }
        val fontSize = TextUnit(14.0f, TextUnitType.Sp)
        if (item.title_for_language1 != null) {
            Text(
                item.title_for_language1,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (item.title_for_language2 != null) {
            Text(
                item.title_for_language2,
                fontSize = fontSize,
                fontStyle = FontStyle.Italic,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (item.title_for_language1.isNullOrEmpty() && item.title_for_language2.isNullOrEmpty()) {
            Text(
                item.title_latin ?: "---",
                fontSize = fontSize,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (item.leaves_count != null && item.leaves_count > 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.diagram_3),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    contentScale = ContentScale.Fit
                )
                Text(" " + item.leaves_count.toString())
            }
        }
        if (item.is_expanded && !item.is_selected) {
            Image(
                painter = painterResource(R.drawable.caret_down),
                contentDescription = null,
                modifier = Modifier.size(32.dp, 16.dp),
                contentScale = ContentScale.Fit
            )
        }
        if (item.is_selected) {
            Image(
                painter = painterResource(R.drawable.caret_down_fill),
                contentDescription = null,
                modifier = Modifier.size(32.dp, 16.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
fun LoadMoreView(level: Level, translations: Translations?, viewModel: TreeViewModel) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { viewModel.loadMore(level) }
            .height(ITEM_CARD_HEIGHT)
            .background(colorResource(R.color.item_regular_background))
            .border(2.dp, colorResource(R.color.item_regular_accent))
            .padding(8.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.plus_circle),
            contentDescription = null,
            modifier = Modifier
                .size(ITEM_IMAGE_SIZE)
                .background(colorResource(R.color.item_regular_accent)),
            contentScale = ContentScale.Fit
        )
        val fontSize = TextUnit(14.0f, TextUnitType.Sp)
        FlowRow {
            Text(
                (translations?.load_more ?: "Load more") + " " + level.load_more_count,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}