package com.jayfay.trektheworld.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.jayfay.trektheworld.R
import com.jayfay.trektheworld.ui.components.BackgroundDefault
import com.jayfay.trektheworld.ui.components.LocalIconButton
import com.jayfay.trektheworld.ui.components.LocalSpacerTiny
import com.jayfay.trektheworld.ui.components.LocalTextDefault
import com.jayfay.trektheworld.ui.components.LocalTextQualifier
import com.jayfay.trektheworld.ui.components.LocalTopAppBar
import com.jayfay.trektheworld.ui.components.RaceLoadError
import com.jayfay.trektheworld.ui.components.RaceLoading
import com.jayfay.trektheworld.ui.components.backgroundDefaultBrush
import com.jayfay.trektheworld.ui.theme.LocalDimens
import com.jayfay.trektheworld.viewmodel.CharactersLocationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharactersLocationScreen(
    viewModel: CharactersLocationViewModel,
    onBackClicked: () -> Unit
) {
    BackHandler(onBack = onBackClicked)
    val state by viewModel.state.collectAsState()

    CharactersLocationContent(
        state = state,
        onBackClicked = onBackClicked,
        onRefresh = { viewModel.refresh() },
        onSortOrderChanged = { viewModel.onSortOrderChanged(it) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharactersLocationContent(
    state: CharactersLocationViewModel.CharactersLocationState,
    onBackClicked: () -> Unit,
    onRefresh: () -> Unit,
    onSortOrderChanged: (CharactersLocationViewModel.SortOrder) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0f),
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundDefaultBrush()),
        topBar = {
            LocalTopAppBar(
                titleText = stringResource(R.string.world),
                onBackClicked = onBackClicked
            )
        },
        bottomBar = {
            CharacterLocationScreenBottomBar(
                onSortByNameAction = { onSortOrderChanged(CharactersLocationViewModel.SortOrder.CHARACTER_NAME) },
                onSortByFellowshipNameAction = { onSortOrderChanged(CharactersLocationViewModel.SortOrder.FELLOWSHIP_NAME) }
            )
        }
    ) { innerPadding ->

        val listState = rememberLazyListState()

        LaunchedEffect(state.sortOrder) {
            listState.scrollToItem(0)
        }

        BackgroundDefault(Modifier, innerPadding) {
            when {
                state.isLoading -> RaceLoading(useLightVariant = true)
                state.showLoadError -> RaceLoadError(
                    onClick = onRefresh,
                    text = stringResource(R.string.retry),
                    useLightVariant = true
                )

                else -> PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Map(innerPadding, state, listState)
                }
            }
        }
    }
}

@Composable
private fun CharacterLocationScreenBottomBar(
    onSortByNameAction: () -> Unit,
    onSortByFellowshipNameAction: () -> Unit,
    modifier: Modifier = Modifier,
    barHeight: Dp = 80.dp
) {
    BottomAppBar(
        modifier = modifier,
        containerColor = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LocalIconButton(
                contentDescription = stringResource(R.string.sort_alphabetical),
                icon = Icons.Default.SortByAlpha,
                onClick = { onSortByNameAction() }
            )

            LocalIconButton(
                contentDescription = stringResource(R.string.sort_by_fellowship),
                icon = Icons.Default.LocationOn,
                onClick = { onSortByFellowshipNameAction() }
            )
        }
    }
}

@Composable
private fun Map(
    innerPadding: PaddingValues,
    state: CharactersLocationViewModel.CharactersLocationState,
    listState: LazyListState
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(state.characters, key = { it.characterId }) { character ->
            CharacterLocationItem(character = character)
        }
    }
}

@Composable
fun CharacterLocationItem(
    character: CharactersLocationViewModel.CharacterLocationUi,
    modifier: Modifier = Modifier
) {

    val theme = character.currentFellowship?.theme

    androidx.compose.material3.Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(LocalDimens.current.paddingSmall),
        color = Color(theme?.surface?.toColorInt() ?: MaterialTheme.colorScheme.surface.toArgb()),
        contentColor = Color(
            theme?.surface?.toColorInt() ?: MaterialTheme.colorScheme.surface.toArgb()
        ),
        shape = MaterialTheme.shapes.medium,
        shadowElevation = 4.dp,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Color(theme?.onSurface?.toColorInt() ?: MaterialTheme.colorScheme.onSurface.toArgb())
        )
    ) {
        Column(
            modifier = Modifier.padding(LocalDimens.current.paddingMedium)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LocalTextDefault(
                    text = character.characterName,
                    colour = theme?.onBackground?.toColorInt()?.let { Color(it) }
                )
            }

            LocalSpacerTiny()

            LocalTextQualifier(
                text = character.currentFellowship?.name ?: "Unknown",
                colour = theme?.secondary?.toColorInt()?.let { Color(it) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewCharactersLocationContent() {
    val mockCharacters = listOf(
        CharactersLocationViewModel.CharacterLocationUi(
            characterId = "1",
            characterName = "Frodo Baggins",
            currentFellowship = null
        ),
        CharactersLocationViewModel.CharacterLocationUi(
            characterId = "2",
            characterName = "Samwise Gamgee",
            currentFellowship = null
        ),
        CharactersLocationViewModel.CharacterLocationUi(
            characterId = "3",
            characterName = "Aragorn",
            currentFellowship = null
        )
    )

    val mockState = CharactersLocationViewModel.CharactersLocationState(
        characters = mockCharacters,
        isLoading = false,
        isRefreshing = false,
        showLoadError = false
    )

    MaterialTheme {
        CharactersLocationContent(
            state = mockState,
            onBackClicked = {},
            onRefresh = {},
            onSortOrderChanged = {}
        )
    }
}
