package com.kunkka.matchrecord.ui

import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.PlatformTextInputInterceptor
import androidx.compose.ui.platform.PlatformTextInputMethodRequest
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kunkka.matchrecord.R
import com.kunkka.matchrecord.data.Hero
import com.kunkka.matchrecord.data.HeroSearchMatcher

// Stateful screen used by MainActivity.
@Composable
fun HeroFormScreen(
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    vm: HeroFormViewModel = viewModel()
) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(vm.status, vm.loading) {
        val message = vm.status
        if (!vm.loading && message.isNotBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            vm.clearStatus()
        }
    }

    HeroFormScreenContent(
        url = vm.url,
        loading = vm.loading,
        heroes = vm.heroes,
        selectedHeroName = vm.heroQuery,
        expanded = expanded,
        onExpandedChange = { expanded = it && vm.heroes.isNotEmpty() },
        onUrlChange = vm::onUrlChange,
        onPullClick = vm::pull,
        onSelectHero = { hero ->
            vm.select(hero)
            expanded = false
        },
        onHeroQueryChange = { query ->
            vm.onHeroQueryChange(query)
            expanded = vm.heroes.isNotEmpty()
        },
        modifier = modifier,
        onBackClick = onBackClick
    )
}

// Stateless UI shared by the screen and screenshot previews.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeroFormScreenContent(
    url: String,
    loading: Boolean,
    heroes: List<Hero>,
    selectedHeroName: String,
    expanded: Boolean = false,
    onExpandedChange: (Boolean) -> Unit = {},
    onUrlChange: (String) -> Unit,
    onPullClick: () -> Unit,
    onSelectHero: (Hero) -> Unit,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    onHeroQueryChange: (String) -> Unit = {}
) {
    val filteredHeroes = remember(heroes, selectedHeroName) {
        HeroSearchMatcher.filter(heroes, selectedHeroName)
    }
    var heroFieldFocused by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.hero_data_title)) },
                navigationIcon = {
                    if (onBackClick != null) {
                        TopBarBackButton(onClick = onBackClick)
                    }
                }
            )
        }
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
                label = { Text(stringResource(R.string.data_url)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onPullClick,
                enabled = !loading && url.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.fetch_data))
            }

            if (loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = onExpandedChange
            ) {
                NoSuggestionsTextInput {
                    OutlinedTextField(
                        value = selectedHeroName,
                        onValueChange = { input ->
                            onHeroQueryChange(HeroSearchMatcher.trimLeft(input))
                        },
                        readOnly = heroes.isEmpty(),
                        singleLine = true,
                        keyboardOptions = HeroSearchKeyboardOptions,
                        label = { Text(stringResource(R.string.hero)) },
                        placeholder = {
                            Text(
                                stringResource(
                                    if (heroes.isEmpty()) R.string.fetch_data_first else R.string.select_hero
                                )
                            )
                        },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .onFocusChanged { focusState ->
                                heroFieldFocused = focusState.isFocused
                                if (!focusState.isFocused) onExpandedChange(false)
                            }
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                }
                ExposedDropdownMenu(
                    expanded = expanded && filteredHeroes.isNotEmpty(),
                    onDismissRequest = {
                        if (!heroFieldFocused) onExpandedChange(false)
                    }
                ) {
                    filteredHeroes.forEach { hero ->
                        DropdownMenuItem(
                            text = { Text(hero.name) },
                            onClick = {
                                onSelectHero(hero)
                                onExpandedChange(false)
                            }
                        )
                    }
                }
            }
        }
    }
}

internal val HeroSearchKeyboardOptions = KeyboardOptions(
    autoCorrectEnabled = false,
    keyboardType = KeyboardType.Text
)

/** Disables IME predictions, personalized learning, and auto-correction for text input inside [content]. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun NoSuggestionsTextInput(content: @Composable () -> Unit) {
    val interceptor = remember {
        PlatformTextInputInterceptor { request, nextHandler ->
            val wrappedRequest = PlatformTextInputMethodRequest { outAttributes ->
                request.createInputConnection(outAttributes).also {
                    outAttributes.inputType =
                        (outAttributes.inputType and InputType.TYPE_TEXT_FLAG_AUTO_CORRECT.inv()) or
                            InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                    outAttributes.imeOptions =
                        outAttributes.imeOptions or EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
                }
            }
            nextHandler.startInputMethod(wrappedRequest)
        }
    }
    InterceptPlatformTextInput(
        interceptor = interceptor,
        content = content
    )
}
