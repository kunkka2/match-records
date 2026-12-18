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
import androidx.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@PreviewTest // 👈 缺了这个注解不会生成任何截图！
@Preview(showBackground = true)
@Composable
fun HeroFormScreen(vm: HeroFormViewModel = viewModel()) {
    var expanded by remember { mutableStateOf(false) }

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
                value = vm.url,
                onValueChange = vm::onUrlChange,
                label = { Text("数据地址") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = vm::pull,
                enabled = !vm.loading && vm.url.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("拉取数据")
            }

            if (vm.loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Text(
                text = vm.status,
                style = MaterialTheme.typography.bodySmall
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it && vm.heroes.isNotEmpty() }
            ) {
                OutlinedTextField(
                    value = vm.selected?.name ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("英雄") },
                    placeholder = { Text(if (vm.heroes.isEmpty()) "请先拉取数据" else "请选择") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    vm.heroes.forEach { hero ->
                        DropdownMenuItem(
                            text = { Text(hero.name) },
                            onClick = {
                                vm.select(hero)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}
