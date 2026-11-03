package com.jayfay.trektheworld.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.jayfay.trektheworld.R
import com.jayfay.trektheworld.ui.components.BackgroundDefault
import com.jayfay.trektheworld.ui.components.LocalBottomAppBar
import com.jayfay.trektheworld.ui.components.LocalTopAppBar
import com.jayfay.trektheworld.ui.components.RaceLoadError
import com.jayfay.trektheworld.ui.components.RaceLoading
import com.jayfay.trektheworld.ui.components.backgroundDefaultBrush
import com.jayfay.trektheworld.utils.extensions.CollectEventsSafely
import com.jayfay.trektheworld.viewmodel.LoadingViewModel

@Composable
fun LoadingScreen(
    viewModel: LoadingViewModel,
    onGamesLoaded: (LoadingViewModel.GameLoadingEvent) -> Unit
) {
    val loadingState by viewModel.loadingState.collectAsState()
    CollectEventsSafely(viewModel.loadingEvents) { onGamesLoaded(it) }
    LoadingContent(loadingState, onReloadClick = { viewModel.retryAuth() })
}


@Composable
private fun LoadingContent(
    loadingState: LoadingViewModel.UiState,
    onReloadClick: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0f),
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundDefaultBrush()),
        topBar = { LocalTopAppBar(titleText = "", onBackClicked = null) },
        bottomBar = { LocalBottomAppBar {} }
    ) { innerPadding ->

        BackgroundDefault(innerPadding = innerPadding) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (loadingState is LoadingViewModel.UiState.Loading)
                    RaceLoading(useLightVariant = true)
                else RaceLoadError(
                    text = stringResource(R.string.retry_connection),
                    onClick = onReloadClick,
                    useLightVariant = true
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingScreenPreview() {
    LoadingContent(
        loadingState = LoadingViewModel.UiState.Error,
        onReloadClick = { }
    )
}
