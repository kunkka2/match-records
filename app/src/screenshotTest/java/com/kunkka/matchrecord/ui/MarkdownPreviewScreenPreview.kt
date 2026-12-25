package com.kunkka.matchrecord.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "Markdown Preview", showBackground = true, heightDp = 820)
@Composable
fun MarkdownPreviewScreenPreview() {
    MaterialTheme(colorScheme = darkColorScheme()) {
        MarkdownPreviewScreenContent(
            markdown = """
                # Markdown Preview

                Preview a document with **bold text**, *emphasis*, and lists.

                - First item
                - Second item
            """.trimIndent(),
            loading = false,
            errorMessage = null
        )
    }
}
