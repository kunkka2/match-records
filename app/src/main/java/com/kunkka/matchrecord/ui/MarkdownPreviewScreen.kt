package com.kunkka.matchrecord.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kunkka.matchrecord.R
import com.mikepenz.markdown.m3.Markdown
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

private const val MARKDOWN_PREFERENCES = "markdown_preview"
private const val LAST_MARKDOWN_URI = "last_markdown_uri"

@Composable
fun MarkdownPreviewScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val preferences = remember(context) {
        context.getSharedPreferences(MARKDOWN_PREFERENCES, android.content.Context.MODE_PRIVATE)
    }
    var selectedUriString by remember(context) {
        mutableStateOf(preferences.getString(LAST_MARKDOWN_URI, null))
    }
    val selectedUri = remember(selectedUriString) {
        selectedUriString?.let { Uri.parse(it) }
    }
    var markdown by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var reloadId by remember { mutableStateOf(0) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                preferences.edit().putString(LAST_MARKDOWN_URI, uri.toString()).apply()
                selectedUriString = uri.toString()
                reloadId++
            } catch (exception: SecurityException) {
                errorMessage = context.getString(R.string.markdown_permission_failed)
            }
        }
    }

    LaunchedEffect(selectedUri, reloadId) {
        if (selectedUri == null) {
            markdown = null
            loading = false
            return@LaunchedEffect
        }

        loading = true
        errorMessage = null
        try {
            markdown = withContext(Dispatchers.IO) {
                val input = context.contentResolver.openInputStream(selectedUri)
                    ?: throw IOException("The selected document could not be opened.")
                input.bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
        } catch (exception: IOException) {
            markdown = null
            errorMessage = context.getString(R.string.markdown_read_failed)
        } catch (exception: SecurityException) {
            markdown = null
            errorMessage = context.getString(R.string.markdown_read_failed)
        } finally {
            loading = false
        }
    }

    MarkdownPreviewScreenContent(
        markdown = markdown,
        loading = loading,
        errorMessage = errorMessage,
        onOpenFile = {
            filePicker.launch(arrayOf("text/*", "application/octet-stream"))
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarkdownPreviewScreenContent(
    markdown: String?,
    loading: Boolean,
    errorMessage: String?,
    modifier: Modifier = Modifier,
    onOpenFile: () -> Unit = {}
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.markdown_preview_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    TextButton(onClick = onOpenFile) {
                        Text(text = stringResource(R.string.markdown_open_file))
                    }
                }
            )
        }
    ) { padding ->
        when {
            loading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Text(
                        text = stringResource(R.string.markdown_loading),
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }

            errorMessage != null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            markdown == null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.markdown_choose_file_hint),
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Markdown(
                        markdown,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
