package com.jayfay.trektheworld.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.jayfay.trektheworld.R
import com.jayfay.trektheworld.ui.components.BackgroundDefault
import com.jayfay.trektheworld.ui.components.LocalBottomAppBar
import com.jayfay.trektheworld.ui.components.LocalButton
import com.jayfay.trektheworld.ui.components.LocalCard
import com.jayfay.trektheworld.ui.components.LocalLoadingButtonCurved
import com.jayfay.trektheworld.ui.components.LocalSpacerMedium
import com.jayfay.trektheworld.ui.components.LocalTextQualifier
import com.jayfay.trektheworld.ui.components.LocalTextSubTitle
import com.jayfay.trektheworld.ui.components.LocalTopAppBar
import com.jayfay.trektheworld.ui.components.RaceLoadError
import com.jayfay.trektheworld.ui.components.RaceLoading
import com.jayfay.trektheworld.ui.components.backgroundDefaultBrush
import com.jayfay.trektheworld.ui.theme.LocalDimens
import com.jayfay.trektheworld.utils.extensions.CollectEventsSafely
import com.jayfay.trektheworld.viewmodel.SelectCharacterViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectCharacterScreen(
    selectCharacterViewModel: SelectCharacterViewModel,
    onBackClicked: (() -> Unit)? = null,
    onGameStarted: () -> Unit
) {

    val state by selectCharacterViewModel.state.collectAsState()

    onBackClicked?.let { BackHandler(onBack = it) }

    val lifecycleOwner = LocalLifecycleOwner.current
    val resources = LocalResources.current
    val snackbarHostState = remember { SnackbarHostState() }

    val startErrorMessage = stringResource(R.string.failed_to_set_off)

    CollectEventsSafely(flow = selectCharacterViewModel.events) { event ->
        val message = when (event) {
            is SelectCharacterViewModel.SelectCharacterEvent.SelectionConfirmed ->
                resources.getString(R.string.confirmed)

            is SelectCharacterViewModel.SelectCharacterEvent.SelectionFailed -> event.reason
                ?: event.reasonResId?.let { resources.getString(it) }

            SelectCharacterViewModel.SelectCharacterEvent.GameStarted -> {
                onGameStarted()
                null
            }

            SelectCharacterViewModel.SelectCharacterEvent.GameStartFailed -> startErrorMessage
        }

        lifecycleOwner.lifecycleScope.launch {
            message?.ifBlank { null }?.let { snackbarHostState.showSnackbar(message) }
        }
    }

    SelectCharacterContent(
        state = state,
        onBackClicked = onBackClicked,
        onSelectCharacterClicked = { selectCharacterViewModel.onUserSelectCharacter(it) },
        onConfirmClicked = { selectCharacterViewModel.confirmSelection() },
        onStartClicked = { selectCharacterViewModel.start() },
        onRefreshCharactersClicked = { selectCharacterViewModel.refreshCharacters() },
        snackbarHostState = snackbarHostState
    )
}

@Composable
fun SelectCharacterContent(
    state: SelectCharacterViewModel.SelectCharacterState,
    onBackClicked: (() -> Unit)?,
    onSelectCharacterClicked: (String) -> Unit,
    onConfirmClicked: () -> Unit,
    onStartClicked: () -> Unit,
    onRefreshCharactersClicked: () -> Unit,
    snackbarHostState: SnackbarHostState
) {

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0f),
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundDefaultBrush()),
        topBar = {
            LocalTopAppBar(
                titleText = stringResource(R.string.council_of_elrond),
                onBackClicked = onBackClicked,
            )
        },
        bottomBar = {
            LocalBottomAppBar {
                LocalLoadingButtonCurved(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.confirm_your_destiny),
                    onClick = onConfirmClicked,
                    canSave = state.canConfirm,
                    showLoading = state.isSelecting
                )
                LocalSpacerMedium()
                LocalLoadingButtonCurved(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.start),
                    onClick = onStartClicked,
                    visible = state.startButtonVisible,
                    showLoading = state.isStarting,
                    canSave = state.canStart
                )
            }
        }
    ) { innerPadding ->
        BackgroundDefault(Modifier, innerPadding) {
            when {
                state.isLoading -> RaceLoading(useLightVariant = true)
                state.showLoadError -> RaceLoadError(
                    onClick = onRefreshCharactersClicked,
                    text = stringResource(R.string.retry),
                    useLightVariant = true
                )

                else -> PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = onRefreshCharactersClicked,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Characters(state, onSelectCharacterClicked)
                }
            }
        }
    }
}

@Composable
fun Characters(
    state: SelectCharacterViewModel.SelectCharacterState,
    selectCharacterViewModel: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(LocalDimens.current.paddingSmall)
    ) {
        items(state.characters) { characterUi ->
            CharacterItem(
                characterUi = characterUi,
                onSelect = { selectCharacterViewModel(characterUi.character.id) }
            )
        }
    }
}

@Composable
fun CharacterItem(
    characterUi: SelectCharacterViewModel.SelectCharacterUi,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val alpha = if (characterUi.isAvailable) 1f else 0.7f

    LocalCard(
        modifier = modifier
            .alpha(alpha),
        onClick = onSelect
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(LocalDimens.current.paddingSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                LocalTextSubTitle(
                    text = characterUi.character.name,
                    colour = MaterialTheme.colorScheme.onSecondary
                )
                LocalTextQualifier(
                    text = "${characterUi.comments}",
                    colour = MaterialTheme.colorScheme.onSecondary
                )
            }
            LocalButton(
                text = if (characterUi.isUser) stringResource(R.string.you)
                else if (characterUi.isAvailable) stringResource(R.string.select)
                else stringResource(R.string.taken),
                onClick = onSelect,
                enabled = characterUi.isAvailable
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectCharacterScreenPreview() {
    SelectCharacterContent(
        state = SelectCharacterViewModel.SelectCharacterState(),
        onBackClicked = {},
        onSelectCharacterClicked = {},
        onConfirmClicked = {},
        onStartClicked = {},
        onRefreshCharactersClicked = {},
        snackbarHostState = SnackbarHostState()
    )
}
