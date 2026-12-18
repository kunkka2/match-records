package com.kunkka.matchrecord.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.kunkka.matchrecord.data.Hero // 替换为你的实际 Hero 构造方式

@Preview(name = "1_默认未拉取状态", showBackground = true)
@Composable
fun HeroFormDefaultPreview() {
    HeroFormScreenContent(
        url = "https://example.com",
        loading = false,
        status = "等待拉取",
        heroes = emptyList(),
        selectedHeroName = "",
        expanded = false,
        onUrlChange = {},
        onPullClick = {},
        onSelectHero = {}
    )
}

@Preview(name = "2_拉取成功且点击展开下拉框", showBackground = true)
@Composable
fun HeroFormExpandedPreview() {
    // ⚠️ 请根据你 HeroRepository.kt 中 Hero 的实际字段调整构造参数
    val mockHeroes = listOf(
        Hero(id = "1", name = "Kunkka"),
        Hero(id = "2", name = "Shadow Fiend")
    )

    HeroFormScreenContent(
        url = "https://example.com",
        loading = false,
        status = "成功拉取 2 条数据",
        heroes = mockHeroes,
        selectedHeroName = "Kunkka",
        expanded = true, // 👈 直接渲染点击下拉框后的展开视图
        onUrlChange = {},
        onPullClick = {},
        onSelectHero = {}
    )
}
