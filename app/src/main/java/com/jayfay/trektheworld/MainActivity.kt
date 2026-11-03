package com.jayfay.trektheworld

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.DialogProperties
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import com.jayfay.trektheworld.MainActivity.Screen.ChooseAdventure
import com.jayfay.trektheworld.MainActivity.Screen.ChooseCharacter
import com.jayfay.trektheworld.MainActivity.Screen.Council
import com.jayfay.trektheworld.MainActivity.Screen.Leg
import com.jayfay.trektheworld.MainActivity.Screen.LoadSession
import com.jayfay.trektheworld.MainActivity.Screen.Loading
import com.jayfay.trektheworld.MainActivity.Screen.MapView
import com.jayfay.trektheworld.MainActivity.Screen.Overview
import com.jayfay.trektheworld.MainActivity.Screen.Ranger
import com.jayfay.trektheworld.MainActivity.Screen.Settings
import com.jayfay.trektheworld.data.repository.GameRepository
import com.jayfay.trektheworld.ui.screens.CharactersLocationScreen
import com.jayfay.trektheworld.ui.screens.SelectGameScreen
import com.jayfay.trektheworld.ui.screens.LegScreen
import com.jayfay.trektheworld.ui.screens.LoadingScreen
import com.jayfay.trektheworld.ui.screens.MapScreen
import com.jayfay.trektheworld.ui.screens.SelectCharacterScreen
import com.jayfay.trektheworld.ui.screens.SelectUserScreen
import com.jayfay.trektheworld.ui.screens.SettingsScreen
import com.jayfay.trektheworld.ui.screens.TrackActivityScreen
import com.jayfay.trektheworld.ui.theme.TrekTheWorldTheme
import com.jayfay.trektheworld.viewmodel.CharactersLocationViewModel
import com.jayfay.trektheworld.viewmodel.GameViewModel
import com.jayfay.trektheworld.viewmodel.LegViewModel
import com.jayfay.trektheworld.viewmodel.LoadingViewModel
import com.jayfay.trektheworld.viewmodel.MapViewModel
import com.jayfay.trektheworld.viewmodel.SelectCharacterViewModel
import com.jayfay.trektheworld.viewmodel.TrackActivityViewModel
import com.jayfay.trektheworld.viewmodel.UpdateViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.parcelize.Parcelize
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // region Models

    @Parcelize
    sealed class Screen : Parcelable {
        data object Loading : Screen()
        data class Ranger(val gameId: String, val fellowshipId: String) : Screen()
        data class Leg(val gameId: String, val fellowshipId: String? = null) : Screen()
        data class Council(val gameId: String) : Screen()
        data class ChooseCharacter(val onBackScreen: Screen) : Screen()
        data object ChooseAdventure : Screen()
        data object LoadSession : Screen()
        data class Overview(val gameId: String) : Screen()
        data class Settings(val gameId: String) : Screen()
        data class MapView(val gameId: String) : Screen()
    }

    // endregion

    // region Public Properties

    @Inject
    lateinit var gameRepository: GameRepository

    // endregion

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        setContent {
            val activeTheme by gameRepository.activeTheme.collectAsState()

            TrekTheWorldTheme(theme = activeTheme) {
                ScreenController()
            }
        }
    }

    @Composable
    private fun ScreenController() {
        val snackBarHostState = remember { SnackbarHostState() }
        var currentScreen: Screen by rememberSaveable { mutableStateOf(Screen.Loading) }
        val updateViewModel: UpdateViewModel = hiltViewModel()
        val showUpdateDialog by updateViewModel.updateAppUrl.collectAsState()

        if (showUpdateDialog != null) {
            UpdateAppDialog(updateViewModel)
        }

        fun updateScreen(newScreen: Screen) {
            updateViewModel.onCheckForUpdatesAction()
            currentScreen = newScreen
        }

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackBarHostState) }
        ) { paddingValues ->

            Box(modifier = Modifier.fillMaxSize()) {
                when (val screen = currentScreen) {
                    Loading -> OpenLoadingScreen(screen, ::updateScreen)
                    is Ranger -> OpenRangerScreen(screen, ::updateScreen)
                    is Leg -> OpenLegScreen(screen, ::updateScreen)
                    is Council -> OpenSelectCharacterScreen(screen, ::updateScreen)
                    ChooseAdventure -> OpenChooseAdventureScreen(::updateScreen)
                    is ChooseCharacter -> OpenSelectUserScreen(screen, ::updateScreen)
                    LoadSession -> OpenSelectUserScreen(::updateScreen)
                    is Overview -> OpenOverviewScreen(screen, ::updateScreen)
                    is Settings -> OpenSettingsScreen(screen, ::updateScreen)
                    is MapView -> OpenMapScreen(screen, ::updateScreen)
                }
            }
        }
    }

    @Composable
    private fun OpenLoadingScreen(currentScreen: Screen, screenUpdater: (Screen) -> Unit) {
        LoadingScreen(hiltViewModel()) { event ->
            screenUpdater(
                when (event) {
                    is LoadingViewModel.GameLoadingEvent.GamePlay -> Leg(event.gameId)
                    is LoadingViewModel.GameLoadingEvent.GameLobby -> Council(event.gameId)
                    LoadingViewModel.GameLoadingEvent.GamesLoaded -> ChooseAdventure
                    LoadingViewModel.GameLoadingEvent.RequiresSession -> LoadSession
                }
            )
        }
    }

    @Composable
    private fun OpenRangerScreen(screen: Ranger, screenUpdater: (Screen) -> Unit) {
        TrackActivityScreen(
            hiltViewModel<TrackActivityViewModel, TrackActivityViewModel.Factory>(
                key = screen.gameId,
                creationCallback = { factory -> factory.create(screen.gameId, screen.fellowshipId) }
            ),
            onBackClicked = { screenUpdater(Leg(screen.gameId)) }
        )
    }

    @Composable
    private fun OpenLegScreen(screen: Leg, screenUpdater: (Screen) -> Unit) {
        LegScreen(
            onBackClicked = { screenUpdater(ChooseAdventure) },
            onTrackClicked = { fellowshipId -> screenUpdater(Ranger(screen.gameId, fellowshipId)) },
            onOverviewClicked = { screenUpdater(Overview(screen.gameId)) },
            onSettingsClicked = { screenUpdater(Settings(screen.gameId)) },
            onMapClicked = { screenUpdater(MapView(screen.gameId)) },
            legViewModel = hiltViewModel<LegViewModel, LegViewModel.Factory>(
                key = screen.gameId,
                creationCallback = { factory -> factory.create(screen.gameId, null) }
            )
        )
    }

    @Composable
    private fun OpenSelectCharacterScreen(screen: Council, screenUpdater: (Screen) -> Unit) {
        SelectCharacterScreen(
            selectCharacterViewModel = hiltViewModel<SelectCharacterViewModel, SelectCharacterViewModel.Factory>(
                key = screen.gameId,
                creationCallback = { factory -> factory.create(screen.gameId) }
            ),
            onBackClicked = { screenUpdater(ChooseAdventure) },
            onGameStarted = { screenUpdater(Leg(screen.gameId)) }
        )
    }

    @Composable
    private fun OpenSelectUserScreen(currentScreen: Screen, screenUpdater: (Screen) -> Unit) {
        SelectUserScreen(
            viewModel = hiltViewModel(),
            onBackEvent = { screenUpdater((currentScreen as ChooseCharacter).onBackScreen) },
            sessionCreated = { screenUpdater((currentScreen as ChooseCharacter).onBackScreen) }
        )
    }

    @Composable
    private fun OpenSelectUserScreen(screenUpdater: (Screen) -> Unit) {
        SelectUserScreen(
            viewModel = hiltViewModel(),
            onBackEvent = null,
            sessionCreated = { screenUpdater(ChooseAdventure) }
        )
    }

    @Composable
    private fun OpenOverviewScreen(screen: Overview, screenUpdater: (Screen) -> Unit) {
        CharactersLocationScreen(
            onBackClicked = { screenUpdater(Leg(screen.gameId)) },
            viewModel = hiltViewModel<CharactersLocationViewModel, CharactersLocationViewModel.Factory>(
                key = screen.gameId,
                creationCallback = { factory -> factory.create(screen.gameId) }
            )
        )
    }

    @Composable
    private fun OpenMapScreen(screen: MapView, screenUpdater: (Screen) -> Unit) {
        MapScreen(
            onBackClicked = { screenUpdater(Leg(screen.gameId)) },
            viewModel = hiltViewModel<MapViewModel, MapViewModel.Factory>(
                key = screen.gameId,
                creationCallback = { factory -> factory.create(screen.gameId) }
            )
        )
    }

    @Composable
    private fun OpenSettingsScreen(screen: Settings, screenUpdater: (Screen) -> Unit) {
        SettingsScreen(
            onBackClicked = { screenUpdater(Leg(screen.gameId)) },
            viewModel = hiltViewModel()
        )
    }

    @Composable
    private fun OpenChooseAdventureScreen(screenUpdater: (Screen) -> Unit) {
        SelectGameScreen(
            gameViewModel = hiltViewModel(),
            onGameSelected = { event ->
                when (event) {
                    is GameViewModel.GameEvent.GameLobby -> screenUpdater(Council(event.gameId))
                    is GameViewModel.GameEvent.GamePlay -> screenUpdater(Leg(event.gameId))
                }
            },
            onSelectProfileClicked = { screenUpdater(ChooseCharacter(ChooseAdventure)) }
        )
    }

    @Composable
    private fun UpdateAppDialog(updateViewModel: UpdateViewModel) {
        val context = LocalContext.current
        val activity = LocalActivity.current

        BackHandler { activity?.moveTaskToBack(true) }

        AlertDialog(
            onDismissRequest = { },
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            ),
            title = { Text(text = stringResource(R.string.update_app_dialog_title)) },
            text = { Text(text = stringResource(R.string.update_app_dialog_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        updateViewModel.updateAppUrl.value?.let {
                            val intent = Intent(Intent.ACTION_VIEW, it.toUri())
                            context.startActivity(intent)
                        }
                    }
                ) {
                    Text(stringResource(R.string.update_app_dialog_update_button))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        val clip = android.content.ClipData.newPlainText("update url", updateViewModel.updateAppUrl.value)
                        clipboardManager.setPrimaryClip(clip)
                    }
                ) {
                    Text(stringResource(R.string.copy))
                }
            }
        )
    }

}
