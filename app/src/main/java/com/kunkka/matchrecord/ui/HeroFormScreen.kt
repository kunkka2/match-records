package com.kunkka.matchrecord.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kunkka.matchrecord.data.Hero // 请确保这里的 Hero 包名与你的实际定义一致

// 1. 供 MainActivity 正常调用（管理真实交互状态）
@Composable
fun HeroFormScreen(vm: HeroFormViewModel = viewModel()) {
    var expanded by remember { mutableStateOf(false) }

    HeroFormScreenContent(
        url = vm.url,
        loading = vm.loading,
        status = vm.status,
        heroes = vm.heroes,
        selectedHeroName = vm.selected?.name ?: "",
        expanded = expanded,
        onExpandedChange = { expanded = it && vm.heroes.isNotEmpty() },
        onUrlChange = vm::onUrlChange,
        onPullClick = vm::pull,
        onSelectHero = { hero ->
            vm.select(hero)
            expanded = false
        }
    )
}

// 2. 纯无状态 UI 组件（供 HeroFormScreen 和截图预览共同调用）
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeroFormScreenContent(
    url: String,
    loading: Boolean,
    status: String,
    heroes: List<Hero>,
    selectedHeroName: String,
    expanded: Boolean = false, // 👈 新增：外部可控制展开状态
    onExpandedChange: (Boolean) -> Unit = {}, // 👈 新增：展开状态回调
    onUrlChange: (String) -> Unit,
    onPullClick: () -> Unit,
    onSelectHero: (Hero) -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("英雄数据 v0.0.1") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = url,
                onValueChange = onUrlChange,
                label = { Text("数据地址") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onPullClick,
                enabled = !loading && url.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("拉取数据")
            }

            if (loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Text(
                text = status,
                style = MaterialTheme.typography.bodySmall
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = onExpandedChange
            ) {
                OutlinedTextField(
                    value = selectedHeroName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("英雄") },
                    placeholder = { Text(if (heroes.isEmpty()) "请先拉取数据" else "请选择") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { onExpandedChange(false) }
                ) {
                    heroes.forEach { hero ->
                        DropdownMenuItem(
                            text = { Text(hero.name) },
                            onClick = { onSelectHero(hero) }
                        )
                    }
                }
            }
        }
    }
}
