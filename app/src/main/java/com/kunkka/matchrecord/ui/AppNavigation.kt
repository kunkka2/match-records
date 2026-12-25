package com.kunkka.matchrecord.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kunkka.matchrecord.R

/** All pages available in the application. */
enum class AppRoute {
    MATCH_LIST,
    MATCH_CALENDAR,
    MATCH_EDITOR,
    HERO_DATA,
    MARKDOWN_PREVIEW
}

/** Manages the in-app navigation back stack across all pages. */
@Stable
class AppNavigator(initialBackStack: List<AppRoute> = listOf(AppRoute.MATCH_LIST)) {

    private val _backStack = mutableStateListOf<AppRoute>().apply {
        addAll(initialBackStack.ifEmpty { listOf(AppRoute.MATCH_LIST) })
    }

    val backStack: List<AppRoute>
        get() = _backStack

    val currentRoute: AppRoute
        get() = _backStack.last()

    val canNavigateBack: Boolean
        get() = _backStack.size > 1

    /** Returns the route immediately below [currentRoute], or null when at root. */
    val previousRoute: AppRoute?
        get() = _backStack.getOrNull(_backStack.lastIndex - 1)

    /** Pushes [route] onto the back stack if it is not already the current top route. */
    fun navigateTo(route: AppRoute) {
        if (currentRoute != route) {
            _backStack.add(route)
        }
    }

    /** Switches top-level tabs while keeping [AppRoute.MATCH_LIST] as the root back destination. */
    fun switchTab(route: AppRoute) {
        _backStack.clear()
        _backStack.add(AppRoute.MATCH_LIST)
        if (route != AppRoute.MATCH_LIST) {
            _backStack.add(route)
        }
    }

    /** Pops the top route from the back stack, returning true if navigation occurred. */
    fun navigateBack(): Boolean {
        if (_backStack.size <= 1) return false
        _backStack.removeAt(_backStack.lastIndex)
        return true
    }

    companion object {
        val Saver: Saver<AppNavigator, Any> = listSaver(
            save = { navigator -> navigator.backStack.map { it.name } },
            restore = { saved ->
                val routes = saved.mapNotNull { name ->
                    AppRoute.entries.firstOrNull { it.name == name }
                }
                AppNavigator(routes)
            }
        )
    }
}

@Composable
fun rememberAppNavigator(initialRoute: AppRoute = AppRoute.MATCH_LIST): AppNavigator =
    rememberSaveable(saver = AppNavigator.Saver) {
        AppNavigator(listOf(initialRoute))
    }

/** Root navigation host wiring all application pages and shared ViewModels. */
@Composable
fun MatchRecordApp(
    modifier: Modifier = Modifier,
    navigator: AppNavigator = rememberAppNavigator(),
    matchListViewModel: MatchListViewModel = viewModel(),
    matchCalendarViewModel: MatchCalendarViewModel = viewModel(),
    matchEditViewModel: MatchEditViewModel = viewModel(),
    heroFormViewModel: HeroFormViewModel = viewModel()
) {
    BackHandler(enabled = navigator.canNavigateBack) {
        navigator.navigateBack()
    }

    LaunchedEffect(navigator.currentRoute) {
        when (navigator.currentRoute) {
            AppRoute.MATCH_LIST -> {
                matchEditViewModel.flushAutoSave()
                matchListViewModel.refreshMatches()
            }
            AppRoute.MATCH_CALENDAR -> matchCalendarViewModel.refreshMatches()
            AppRoute.MATCH_EDITOR -> matchEditViewModel.refreshHeroes()
            AppRoute.HERO_DATA, AppRoute.MARKDOWN_PREVIEW -> Unit
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AppBottomNavigationBar(
                currentRoute = navigator.currentRoute,
                onSelectRoute = navigator::switchTab
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (navigator.currentRoute) {
                AppRoute.MATCH_LIST -> {
                    val backFromCalendar =
                        navigator.previousRoute == AppRoute.MATCH_CALENDAR
                    MatchListScreen(
                        vm = matchListViewModel,
                        onNewMatch = {
                            matchEditViewModel.resetForm(matchListViewModel.nextMatchOrdinalToday())
                            navigator.navigateTo(AppRoute.MATCH_EDITOR)
                        },
                        onEditMatch = { record ->
                            matchEditViewModel.loadMatch(
                                record,
                                matchListViewModel.matchOrdinal(record)
                            )
                            navigator.navigateTo(AppRoute.MATCH_EDITOR)
                        },
                        onBackClick = if (backFromCalendar) {
                            { navigator.navigateBack() }
                        } else {
                            null
                        }
                    )
                }

                AppRoute.MATCH_CALENDAR -> MatchCalendarScreen(
                    vm = matchCalendarViewModel,
                    onDayClick = { date ->
                        matchListViewModel.selectDate(date)
                        navigator.navigateTo(AppRoute.MATCH_LIST)
                    }
                )

                AppRoute.MATCH_EDITOR -> MatchEditScreen(
                    vm = matchEditViewModel,
                    onBackClick = if (navigator.canNavigateBack) {
                        { navigator.navigateBack() }
                    } else {
                        null
                    },
                    onOpenHeroData = { navigator.navigateTo(AppRoute.HERO_DATA) }
                )

                AppRoute.HERO_DATA -> {
                    val backFromEditor =
                        navigator.previousRoute == AppRoute.MATCH_EDITOR
                    HeroFormScreen(
                        vm = heroFormViewModel,
                        onBackClick = if (backFromEditor) {
                            { navigator.navigateBack() }
                        } else {
                            null
                        }
                    )
                }

                AppRoute.MARKDOWN_PREVIEW -> MarkdownPreviewScreen()
            }
        }
    }
}

@Composable
fun AppBottomNavigationBar(
    currentRoute: AppRoute,
    onSelectRoute: (AppRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        NavigationBarItem(
            selected = currentRoute == AppRoute.MATCH_LIST,
            onClick = { onSelectRoute(AppRoute.MATCH_LIST) },
            icon = { MatchListNavIcon() },
            label = {
                Text(
                    text = stringResource(R.string.nav_matches),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        )
        NavigationBarItem(
            selected = currentRoute == AppRoute.MATCH_CALENDAR,
            onClick = { onSelectRoute(AppRoute.MATCH_CALENDAR) },
            icon = { MatchCalendarNavIcon() },
            label = {
                Text(
                    text = stringResource(R.string.nav_calendar),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        )
        NavigationBarItem(
            selected = currentRoute == AppRoute.HERO_DATA,
            onClick = { onSelectRoute(AppRoute.HERO_DATA) },
            icon = { HeroDataNavIcon() },
            label = {
                Text(
                    text = stringResource(R.string.nav_hero_data),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        )
        NavigationBarItem(
            selected = currentRoute == AppRoute.MARKDOWN_PREVIEW,
            onClick = { onSelectRoute(AppRoute.MARKDOWN_PREVIEW) },
            icon = { MarkdownNavIcon() },
            label = {
                Text(
                    text = stringResource(R.string.nav_markdown),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        )
    }
}

@Composable
fun TopBarBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backDescription = stringResource(R.string.nav_back)
    IconButton(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = backDescription }
    ) {
        val tint = LocalContentColor.current
        Canvas(modifier = Modifier.size(20.dp)) {
            val strokeWidth = 2.dp.toPx()
            drawLine(
                color = tint,
                start = Offset(16.dp.toPx(), 10.dp.toPx()),
                end = Offset(4.dp.toPx(), 10.dp.toPx()),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = tint,
                start = Offset(10.dp.toPx(), 4.dp.toPx()),
                end = Offset(4.dp.toPx(), 10.dp.toPx()),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = tint,
                start = Offset(10.dp.toPx(), 16.dp.toPx()),
                end = Offset(4.dp.toPx(), 10.dp.toPx()),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun MatchListNavIcon(modifier: Modifier = Modifier) {
    val tint = LocalContentColor.current
    Canvas(modifier = modifier.size(20.dp)) {
        val strokeWidth = 1.8.dp.toPx()
        drawCircle(color = tint, radius = 1.5.dp.toPx(), center = Offset(4.dp.toPx(), 5.dp.toPx()))
        drawLine(
            color = tint,
            start = Offset(8.dp.toPx(), 5.dp.toPx()),
            end = Offset(17.dp.toPx(), 5.dp.toPx()),
            strokeWidth = strokeWidth
        )
        drawCircle(color = tint, radius = 1.5.dp.toPx(), center = Offset(4.dp.toPx(), 10.dp.toPx()))
        drawLine(
            color = tint,
            start = Offset(8.dp.toPx(), 10.dp.toPx()),
            end = Offset(17.dp.toPx(), 10.dp.toPx()),
            strokeWidth = strokeWidth
        )
        drawCircle(color = tint, radius = 1.5.dp.toPx(), center = Offset(4.dp.toPx(), 15.dp.toPx()))
        drawLine(
            color = tint,
            start = Offset(8.dp.toPx(), 15.dp.toPx()),
            end = Offset(17.dp.toPx(), 15.dp.toPx()),
            strokeWidth = strokeWidth
        )
    }
}

@Composable
private fun MatchCalendarNavIcon(modifier: Modifier = Modifier) {
    val tint = LocalContentColor.current
    Canvas(modifier = modifier.size(20.dp)) {
        val strokeWidth = 1.8.dp.toPx()
        val stroke = Stroke(width = strokeWidth)
        drawRoundRect(
            color = tint,
            topLeft = Offset(2.dp.toPx(), 4.dp.toPx()),
            size = Size(16.dp.toPx(), 14.dp.toPx()),
            cornerRadius = CornerRadius(2.5.dp.toPx()),
            style = stroke
        )
        drawLine(
            color = tint,
            start = Offset(2.dp.toPx(), 8.dp.toPx()),
            end = Offset(18.dp.toPx(), 8.dp.toPx()),
            strokeWidth = strokeWidth
        )
        drawLine(
            color = tint,
            start = Offset(6.dp.toPx(), 2.dp.toPx()),
            end = Offset(6.dp.toPx(), 5.dp.toPx()),
            strokeWidth = strokeWidth
        )
        drawLine(
            color = tint,
            start = Offset(14.dp.toPx(), 2.dp.toPx()),
            end = Offset(14.dp.toPx(), 5.dp.toPx()),
            strokeWidth = strokeWidth
        )
    }
}

@Composable
private fun HeroDataNavIcon(modifier: Modifier = Modifier) {
    val tint = LocalContentColor.current
    Canvas(modifier = modifier.size(20.dp)) {
        val stroke = Stroke(width = 1.8.dp.toPx())
        drawOval(
            color = tint,
            topLeft = Offset(3.dp.toPx(), 2.dp.toPx()),
            size = Size(14.dp.toPx(), 5.dp.toPx()),
            style = stroke
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(3.dp.toPx(), 5.dp.toPx()),
            size = Size(14.dp.toPx(), 13.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx()),
            style = stroke
        )
    }
}

@Composable
private fun MarkdownNavIcon(modifier: Modifier = Modifier) {
    val tint = LocalContentColor.current
    Canvas(modifier = modifier.size(20.dp)) {
        val strokeWidth = 1.8.dp.toPx()
        drawRoundRect(
            color = tint,
            topLeft = Offset(3.dp.toPx(), 2.dp.toPx()),
            size = Size(14.dp.toPx(), 16.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx()),
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            color = tint,
            start = Offset(6.dp.toPx(), 7.dp.toPx()),
            end = Offset(14.dp.toPx(), 7.dp.toPx()),
            strokeWidth = strokeWidth
        )
        drawLine(
            color = tint,
            start = Offset(6.dp.toPx(), 11.dp.toPx()),
            end = Offset(14.dp.toPx(), 11.dp.toPx()),
            strokeWidth = strokeWidth
        )
        drawLine(
            color = tint,
            start = Offset(6.dp.toPx(), 15.dp.toPx()),
            end = Offset(11.dp.toPx(), 15.dp.toPx()),
            strokeWidth = strokeWidth
        )
    }
}
