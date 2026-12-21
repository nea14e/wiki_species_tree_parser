package com.nea14.wikispeciestree.tree

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import com.nea14.wikispeciestree.ui.theme.WikiSpeciesTreeTheme

class TreeActivity : ComponentActivity() {

    private val _viewModel: TreeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        readIntent()
        enableEdgeToEdge()
        setContent {
            WikiSpeciesTreeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        _viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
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
fun Greeting(viewModel: TreeViewModel, modifier: Modifier = Modifier) {
    val id = viewModel.id.collectAsState().value
    Text(
        text = "Hello $id!",
        modifier = modifier
    )
}