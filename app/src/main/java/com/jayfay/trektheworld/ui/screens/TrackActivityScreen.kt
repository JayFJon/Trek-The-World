package com.jayfay.trektheworld.ui.screens

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.jayfay.trektheworld.R
import com.jayfay.trektheworld.model.DistanceUnit
import com.jayfay.trektheworld.model.ModeOfTravel
import com.jayfay.trektheworld.model.toUnit
import com.jayfay.trektheworld.ui.components.BackgroundDefault
import com.jayfay.trektheworld.ui.components.LocalBottomAppBar
import com.jayfay.trektheworld.ui.components.LocalLoadingButton
import com.jayfay.trektheworld.ui.components.LocalSelectableIcon
import com.jayfay.trektheworld.ui.components.LocalSpacerMedium
import com.jayfay.trektheworld.ui.components.LocalTextField
import com.jayfay.trektheworld.ui.components.LocalTextQualifier
import com.jayfay.trektheworld.ui.components.LocalTopAppBar
import com.jayfay.trektheworld.ui.components.RaceLoadError
import com.jayfay.trektheworld.ui.components.RaceLoading
import com.jayfay.trektheworld.ui.components.backgroundDefaultBrush
import com.jayfay.trektheworld.ui.theme.LocalDimens
import com.jayfay.trektheworld.utils.extensions.CollectEventsSafely
import com.jayfay.trektheworld.viewmodel.TrackActivityViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackActivityScreen(
    rangerViewModel: TrackActivityViewModel,
    onBackClicked: () -> Unit
) {

    val state by rangerViewModel.trackState.collectAsState()

    BackHandler(onBack = onBackClicked)

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    val trackingFailedMessage = stringResource(R.string.tracking_failed)
    val trackingSuccessMessage = stringResource(R.string.tracked)
    val invalidDistanceMessage = stringResource(R.string.invalid_distance)
    val invalidModeOfTravelMessage = stringResource(R.string.invalid_mode_of_travel)
    val invalidSessionMessage = stringResource(R.string.invalid_session)

    CollectEventsSafely(flow = rangerViewModel.trackEvents) { event ->
        when (event) {
            is TrackActivityViewModel.RangerEvent.TrackingSuccessful -> {
                Toast.makeText(context, trackingSuccessMessage, Toast.LENGTH_SHORT).show()
                onBackClicked()
            }

            is TrackActivityViewModel.RangerEvent.TrackingFailed -> {
                scope.launch {
                    snackbarHostState.showSnackbar(trackingFailedMessage)
                }
            }

            TrackActivityViewModel.RangerEvent.InvalidDistance -> scope.launch {
                snackbarHostState.showSnackbar(invalidDistanceMessage)
            }

            TrackActivityViewModel.RangerEvent.InvalidModeOfTravel -> scope.launch {
                snackbarHostState.showSnackbar(invalidModeOfTravelMessage)
            }

            TrackActivityViewModel.RangerEvent.InvalidSession -> scope.launch {
                snackbarHostState.showSnackbar(invalidSessionMessage)
            }
        }
    }

    if (state.showConfirmDialog) {
        SubmitConfirmationDialog(
            state,
            onConfirm = {
                rangerViewModel.confirmDialogDismissed()
                rangerViewModel.save(forceSave = true)
            },
            onDismiss = { rangerViewModel.confirmDialogDismissed() }
        )
    }

    TrackActivityContent(
        snackbarHostState,
        onBackClicked,
        onSelectModeClicked = { rangerViewModel.onModeAction(it) },
        onDistanceAction = { rangerViewModel.onDistanceAction(it) },
        onSaveAction = { rangerViewModel.save(false) },
        onRefreshGames = { rangerViewModel.refreshGames() },
        state,
        keyboardController,
        focusManager,
        scrollState
    )
}

@Composable
fun TrackActivityContent(
    snackbarHostState: SnackbarHostState,
    onBackClicked: () -> Unit,
    onSelectModeClicked: (ModeOfTravel) -> Unit,
    onDistanceAction: (String) -> Unit,
    onSaveAction: (Boolean) -> Unit,
    onRefreshGames: () -> Unit,
    state: TrackActivityViewModel.RangerState,
    keyboardController: SoftwareKeyboardController?,
    focusManager: FocusManager,
    scrollState: ScrollState
) {

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0F),
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundDefaultBrush()),
        topBar = {
            LocalTopAppBar(
                stringResource(R.string.ranger_screen_title),
                onBackClicked = onBackClicked
            )
        },
        bottomBar = {
            LocalBottomAppBar {
                LocalLoadingButton(
                    canSave = state.canSave,
                    showLoading = state.isSaving,
                    text = stringResource(R.string.track)
                ) { saveAction(false, focusManager, state, keyboardController, onSaveAction) }

            }
        }
    ) { innerPadding ->
        BackgroundDefault(Modifier, innerPadding) {
            when {
                state.isLoading -> RaceLoading(useLightVariant = true)
                state.showLoadError -> RaceLoadError(
                    onClick = { onRefreshGames() },
                    text = stringResource(R.string.retry),
                    useLightVariant = true
                )

                else -> Tracker(
                    state = state,
                    onSelectModeClicked = onSelectModeClicked,
                    onDistanceAction = onDistanceAction,
                    onSaveAction = onSaveAction,
                    keyboardController = keyboardController,
                    focusManager = focusManager,
                    scrollState = scrollState
                )
            }
        }
    }
}

@Composable
private fun Tracker(
    state: TrackActivityViewModel.RangerState,
    onSelectModeClicked: (ModeOfTravel) -> Unit,
    onDistanceAction: (String) -> Unit,
    onSaveAction: (Boolean) -> Unit,
    keyboardController: SoftwareKeyboardController?,
    focusManager: FocusManager,
    scrollState: ScrollState
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(LocalDimens.current.itemSpacing),
            verticalArrangement = Arrangement.spacedBy(LocalDimens.current.itemSpacing),
            maxItemsInEachRow = 3
        ) {
            state.modesOfTravel.orEmpty().forEach { mode ->
                LocalSelectableIcon(
                    modifier = Modifier.weight(1f, fill = false),
                    mode = mode,
                    onSelect = { onSelectModeClicked(mode.mode) }
                )
            }
        }

        LocalSpacerMedium()

        LocalTextQualifier(
            text = state.mode?.description.orEmpty(),
            colour = MaterialTheme.colorScheme.secondary
        )

        LocalSpacerMedium()

        LocalTextField(
            label = stringResource(R.string.distance_input_label, state.preferredUnit.label),
            value = state.distancePreferredUnit.orEmpty(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    saveAction(
                        false,
                        focusManager,
                        state,
                        keyboardController,
                        onSaveAction
                    )
                }
            )
        ) { onDistanceAction(it) }
    }
}

/**
 * @param forceSave Bypasses confirmation dialog if true
 */
private fun saveAction(
    forceSave: Boolean = false,
    focusManager: FocusManager,
    state: TrackActivityViewModel.RangerState,
    keyboardController: SoftwareKeyboardController?,
    onSaveAction: (Boolean) -> Unit
) {
    if (state.canSave) {
        focusManager.clearFocus()
        keyboardController?.hide()
        onSaveAction(forceSave)
    }
}

@Composable
fun SubmitConfirmationDialog(
    state: TrackActivityViewModel.RangerState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val distancePreferredUnitDouble = state.distancePreferredUnit?.toDoubleOrNull() ?: 0.0
    val distanceMetres =
        distancePreferredUnitDouble.toUnit(state.preferredUnit, DistanceUnit.METRE)

    val distanceMetresString = "%.2f".format(distanceMetres) + DistanceUnit.METRE.label
    val distanceKiloMetresString = "%.2f".format(distanceMetres.toUnit(DistanceUnit.METRE, DistanceUnit.KILOMETRE)) + DistanceUnit.KILOMETRE.label
    val distanceMilesString = "%.2f".format(distanceMetres.toUnit(DistanceUnit.METRE, DistanceUnit.MILE)) + DistanceUnit.MILE.label

    val distances = stringResource(
        R.string.distanceAllUnits,
        distanceMetresString,
        distanceKiloMetresString,
        distanceMilesString
    )

    AlertDialog(
        onDismissRequest = { onDismiss() },
        containerColor = MaterialTheme.colorScheme.background,
        textContentColor = MaterialTheme.colorScheme.onBackground,
        title = { Text(stringResource(R.string.confirm_distance_title)) },
        text = {
            Text(
                stringResource(
                    R.string.confirm_distance_message,
                    distances
                )
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm() }, ) {
                Text(stringResource(R.string.confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
private fun TrackActivityScreenPreview() {
    TrackActivityContent(
        snackbarHostState = SnackbarHostState(),
        onBackClicked = {},
        onSelectModeClicked = {},
        onDistanceAction = {},
        onSaveAction = {},
        onRefreshGames = {},
        state = TrackActivityViewModel.RangerState(),
        keyboardController = null,
        focusManager = LocalFocusManager.current,
        scrollState = rememberScrollState()
    )
}

data class ModeOfTravelUi(
    val mode: ModeOfTravel,
    val iconResId: Int,
    val isSelected: Boolean
)
