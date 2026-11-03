package com.jayfay.trektheworld.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.jayfay.trektheworld.R
import com.jayfay.trektheworld.model.Game
import com.jayfay.trektheworld.ui.components.BackgroundDefault
import com.jayfay.trektheworld.ui.components.LocalBottomAppBar
import com.jayfay.trektheworld.ui.components.LocalCard
import com.jayfay.trektheworld.ui.components.LocalProfileButton
import com.jayfay.trektheworld.ui.components.LocalTextDefault
import com.jayfay.trektheworld.ui.components.LocalTextQualifier
import com.jayfay.trektheworld.ui.components.LocalTopAppBar
import com.jayfay.trektheworld.ui.components.RaceLoadError
import com.jayfay.trektheworld.ui.components.RaceLoading
import com.jayfay.trektheworld.ui.components.backgroundDefaultBrush
import com.jayfay.trektheworld.ui.theme.LocalDimens
import com.jayfay.trektheworld.utils.extensions.CollectEventsSafely
import com.jayfay.trektheworld.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectGameScreen(
    gameViewModel: GameViewModel,
    onBackClicked: (() -> Unit)? = null,
    onGameSelected: (GameViewModel.GameEvent) -> Unit,
    onSelectProfileClicked: () -> Unit,
) {

    val gameState by gameViewModel.state.collectAsState()

    onBackClicked?.let { BackHandler(onBack = it) }

    CollectEventsSafely(gameViewModel.gamesEvents) { event -> onGameSelected(event) }

    GameContent(
        gameState,
        onBackClicked = onBackClicked,
        onSelectProfileClicked = onSelectProfileClicked,
        onRefreshClicked = { gameViewModel.refreshGames() },
        onGameSelected = { gameViewModel.onGameSelected(it) }
    )
}


@Composable
fun GameContent(
    gameState: GameViewModel.GameState,
    onBackClicked: (() -> Unit)? = null,
    onSelectProfileClicked: () -> Unit,
    onRefreshClicked: () -> Unit,
    onGameSelected: (Game) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0f),
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundDefaultBrush()),
        topBar = {
            LocalTopAppBar(
                titleText = stringResource(R.string.select_game),
                onBackClicked = onBackClicked,
            )
        },
        bottomBar = {
            LocalBottomAppBar {
                LocalProfileButton(
                    modifier = Modifier.wrapContentWidth(align = Alignment.CenterHorizontally),
                    userName = gameState.userName,
                    contentDescription = stringResource(R.string.select_profile_button)
                ) {
                    onSelectProfileClicked()
                }
            }
        }
    ) { innerPadding ->

        BackgroundDefault(innerPadding = innerPadding) {
            when {
                gameState.isLoading -> RaceLoading(useLightVariant = true)
                gameState.showLoadError -> RaceLoadError(
                    onClick = onRefreshClicked,
                    text = stringResource(R.string.retry),
                    useLightVariant = true
                )

                else -> PullToRefreshBox(
                    isRefreshing = gameState.isRefreshing,
                    onRefresh = onRefreshClicked,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Games(gameState, onGameSelected = onGameSelected)
                }
            }
        }
    }
}

@Composable
private fun Games(
    gameState: GameViewModel.GameState,
    onGameSelected: (Game) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(LocalDimens.current.paddingSmall)
    ) {
        items(gameState.gameItems, key = { it.id }) { gameItem ->
            when (gameItem) {
                is GameItemUi.GameEntry -> {
                    GameEntryRow(
                        gameEntry = gameItem,
                        onClick = { onGameSelected(gameItem.game) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GameEntryRow(
    gameEntry: GameItemUi.GameEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LocalCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = LocalDimens.current.paddingSmall),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .padding(LocalDimens.current.paddingSmall)
                .fillMaxWidth()
        ) {
            Column {
                LocalTextDefault(
                    text = gameEntry.displayName,
                    colour = MaterialTheme.colorScheme.onSecondary
                )
                LocalTextQualifier(
                    text = if (gameEntry.isStarted) stringResource(R.string.location_into_the_wild)
                    else stringResource(R.string.location_council_of_elrond),
                    colour = MaterialTheme.colorScheme.onSecondary
                )
            }
        }
    }
}

sealed class GameItemUi(open val id: String) {
    data class GameEntry(
        val displayName: String,
        val isStarted: Boolean,
        val game: Game,
        override val id: String
    ) : GameItemUi(id)
}

@Preview(showBackground = true)
@Composable
private fun GameScreenPreview() {
    GameContent(
        gameState = GameViewModel.GameState(),
        onBackClicked = {},
        onSelectProfileClicked = {},
        onRefreshClicked = {},
        onGameSelected = {}
    )
}
