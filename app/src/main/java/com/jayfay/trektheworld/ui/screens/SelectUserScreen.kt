package com.jayfay.trektheworld.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.jayfay.trektheworld.R
import com.jayfay.trektheworld.ui.components.BackgroundDefault
import com.jayfay.trektheworld.ui.components.LocalBottomAppBar
import com.jayfay.trektheworld.ui.components.LocalSpacerMedium
import com.jayfay.trektheworld.ui.components.LocalTextField
import com.jayfay.trektheworld.ui.components.LocalTextQualifier
import com.jayfay.trektheworld.ui.components.LocalTopAppBar
import com.jayfay.trektheworld.ui.components.LocalLoadingButtonCurved
import com.jayfay.trektheworld.ui.components.backgroundDefaultBrush
import com.jayfay.trektheworld.utils.extensions.CollectEventsSafely
import com.jayfay.trektheworld.viewmodel.SelectUserViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch

@Composable
fun SelectUserScreen(
    viewModel: SelectUserViewModel,
    onBackEvent: (() -> Unit)?,
    sessionCreated: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    onBackEvent?.let { BackHandler(onBack = it) }

    SelectUserContent(
        state = state,
        uiEvents = viewModel.uiEvents,
        onUserNameChange = { viewModel.onUserNameChange(it) },
        sessionCreated = sessionCreated,
        onSelectUser = { viewModel.selectUser() },
        onBackEvent = onBackEvent,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectUserContent(
    state: SelectUserViewModel.SelectUserState,
    uiEvents: Flow<SelectUserViewModel.SelectUserEvent>,
    onUserNameChange: (String) -> Unit,
    onSelectUser: () -> Unit,
    sessionCreated: () -> Unit,
    modifier: Modifier = Modifier,
    onBackEvent: (() -> Unit)? = null
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val selectionFailedMessage = stringResource(R.string.selection_failed)
    val selectionSuccessMessage = stringResource(R.string.selection_success)

    CollectEventsSafely(flow = uiEvents) { event ->
        when (event) {
            SelectUserViewModel.SelectUserEvent.SelectionSuccessful -> {
                scope.launch {
                    snackbarHostState.showSnackbar(selectionSuccessMessage)
                    sessionCreated()
                }
            }

            SelectUserViewModel.SelectUserEvent.SelectionFailed -> {
                scope.launch {
                    snackbarHostState.showSnackbar(selectionFailedMessage)
                }
            }
        }
    }

    fun handleSelectAction() {
        focusManager.clearFocus()
        keyboardController?.hide()
        onSelectUser()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0F),
        modifier = modifier
            .fillMaxSize()
            .background(backgroundDefaultBrush()),
        topBar = {
            LocalTopAppBar(
                titleText = stringResource(R.string.change_user),
                onBackClicked = onBackEvent
            )
        },
        bottomBar = {
            LocalBottomAppBar {
                LocalLoadingButtonCurved(
                    modifier = Modifier.fillMaxWidth(),
                    canSave = state.canSelect,
                    showLoading = state.isLoading,
                    text = stringResource(R.string.sing, state.userNameInput)
                ) { handleSelectAction() }
            }
        }
    ) { innerPadding ->
        BackgroundDefault(Modifier, innerPadding) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                LocalTextQualifier(
                    text = stringResource(
                        R.string.current_user, state.currentUser ?: stringResource(R.string.silence)
                    )
                )
                LocalSpacerMedium()
                LocalTextField(
                    label = stringResource(R.string.user_name_label),
                    value = state.userNameInput,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = {
                        if (state.canSelect) handleSelectAction()
                    }),
                    onValueChanged = onUserNameChange,
                    maxLength = SelectUserViewModel.USERNAME_MAX_LENGTH
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectUserScreenPreview() {
    SelectUserContent(
        state = SelectUserViewModel.SelectUserState(
            currentUser = "Ulick",
            userNameInput = "Owen",
            canSelect = true,
            isLoading = false
        ),
        uiEvents = emptyFlow(),
        onUserNameChange = {},
        onSelectUser = {},
        sessionCreated = {},
        onBackEvent = {}
    )
}

