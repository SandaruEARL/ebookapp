package com.earlixlabs.ebookapp.presentation.reader

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.earlixlabs.ebookapp.EbooksApp
import com.earlixlabs.ebookapp.data.epub.EpubLoader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(onBack: () -> Unit) {
    val app = LocalContext.current.applicationContext as EbooksApp
    val vm: ReaderViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val c = app.container
                ReaderViewModel(EpubLoader(c.client, c.api, app.filesDir), createSavedStateHandle())
            }
        }
    )
    val state by vm.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reading") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        bottomBar = {
            if (state.chapters.isNotEmpty()) {
                BottomAppBar {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = vm::prev, enabled = state.index > 0) { Text("Previous") }
                        Text("${state.index + 1} / ${state.chapters.size}")
                        TextButton(
                            onClick = vm::next,
                            enabled = state.index < state.chapters.lastIndex,
                        ) { Text("Next") }
                    }
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                state.isLoading -> Column(
                    Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                    Text("Preparing book…", modifier = Modifier.padding(top = 16.dp))
                }

                state.error != null -> Column(
                    Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(state.error ?: "")
                    Button(onClick = vm::load, modifier = Modifier.padding(top = 16.dp)) { Text("Retry") }
                }

                else -> ChapterView(
                    chapters = state.chapters,
                    index = state.index,
                    onGoTo = vm::goTo,
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun ChapterView(
    chapters: List<java.io.File>,
    index: Int,
    onGoTo: (Int) -> Unit,
) {
    val currentChapters by rememberUpdatedState(chapters)
    val currentIndex by rememberUpdatedState(index)
    val goTo by rememberUpdatedState(onGoTo)

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = false      // book content never runs scripts
                settings.allowFileAccess = true         // needed to read the unpacked book
                settings.allowContentAccess = false
                settings.blockNetworkLoads = true       // book content cannot load from the internet
                settings.setSupportZoom(true)           // pinch to zoom, for large images
                settings.builtInZoomControls = true
                settings.displayZoomControls = false
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView,
                        request: WebResourceRequest,
                    ): Boolean {
                        val path = request.url.path
                        val target = currentChapters.indexOfFirst { it.path == path }
                        return when {
                            target == -1 -> true                    // ignore external / unknown links
                            target == currentIndex -> false         // same chapter: let #anchor scroll
                            else -> { goTo(target); true }          // another chapter: go through state
                        }
                    }
                }
            }
        },
        update = { web ->
            val url = Uri.fromFile(chapters[index]).toString()
            if (web.tag != url) {
                web.tag = url
                web.loadUrl(url)
            }
        },
        onRelease = { it.destroy() },
    )
}
