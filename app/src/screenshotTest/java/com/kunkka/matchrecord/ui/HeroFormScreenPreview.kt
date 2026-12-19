package com.kunkka.matchrecord.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.kunkka.matchrecord.data.Hero

@Preview(name = "1_Default State", showBackground = true)
@Composable
fun HeroFormDefaultPreview() {
    MaterialTheme(colorScheme = darkColorScheme()) {
        HeroFormScreenContent(
            url = "https://example.com",
            loading = false,
            heroes = emptyList(),
            selectedHeroName = "",
            expanded = false,
            onUrlChange = {},
            onPullClick = {},
            onSelectHero = {}
        )
    }
}

@Preview(name = "2_Fetched Data with Expanded Menu", showBackground = true)
@Composable
fun HeroFormExpandedPreview() {
    // Sample heroes for the expanded dropdown preview.
    val mockHeroes = listOf(
        Hero(id = "1", name = "Kunkka"),
        Hero(id = "2", name = "Shadow Fiend")
    )

    MaterialTheme(colorScheme = darkColorScheme()) {
        HeroFormScreenContent(
            url = "https://example.com",
            loading = false,
            heroes = mockHeroes,
            selectedHeroName = "Kunkka",
            expanded = true,
            onUrlChange = {},
            onPullClick = {},
            onSelectHero = {}
        )
    }
}

@Preview(name = "3_Initials Filter Dropdown", showBackground = true)
@Composable
fun HeroFormInitialsFilterPreview() {
    val mockHeroes = listOf(
        Hero(id = "1", name = "Anti Mage"),
        Hero(id = "2", name = "Axe"),
        Hero(id = "11", name = "Shadow Fiend")
    )

    MaterialTheme(colorScheme = darkColorScheme()) {
        HeroFormScreenContent(
            url = "https://example.com",
            loading = false,
            heroes = mockHeroes,
            selectedHeroName = "am",
            expanded = true,
            onUrlChange = {},
            onPullClick = {},
            onSelectHero = {}
        )
    }
}
