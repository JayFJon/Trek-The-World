package com.jayfay.trektheworld.ui.screens

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jayfay.trektheworld.R
import com.jayfay.trektheworld.model.ModeOfTravel
import com.jayfay.trektheworld.ui.components.BackgroundDefault
import com.jayfay.trektheworld.ui.components.LocalBottomAppBar
import com.jayfay.trektheworld.ui.components.LocalIconButton
import com.jayfay.trektheworld.ui.components.LocalSpacerTiny
import com.jayfay.trektheworld.ui.components.LocalTextDefault
import com.jayfay.trektheworld.ui.components.LocalTextQualifier
import com.jayfay.trektheworld.ui.components.LocalTopAppBar
import com.jayfay.trektheworld.ui.components.RaceLoadError
import com.jayfay.trektheworld.ui.components.RaceLoading
import com.jayfay.trektheworld.ui.components.backgroundDefaultBrush
import com.jayfay.trektheworld.ui.theme.LocalDimens
import com.jayfay.trektheworld.utils.extensions.CollectEventsSafely
import com.jayfay.trektheworld.viewmodel.LegViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegScreen(
    legViewModel: LegViewModel,
    onBackClicked: () -> Unit,
    onTrackClicked: (String) -> Unit,
    onOverviewClicked: (String) -> Unit,
    onSettingsClicked: () -> Unit,
    onMapClicked: () -> Unit
) {

    val state by legViewModel.state.collectAsState()

    BackHandler(onBack = onBackClicked)

    CollectEventsSafely(flow = legViewModel.events) { event -> }

    LegContent(
        state,
        onBackClicked = onBackClicked,
        onTrackClicked = onTrackClicked,
        onLegAction = { legViewModel.onLegAction(it) },
        onRefreshClick = { legViewModel.refreshLeg() },
        onOverviewClicked = onOverviewClicked,
        onSettingsClicked = onSettingsClicked,
        onMapClicked = onMapClicked
    )
}

@Composable
fun LegContent(
    state: LegViewModel.LegState,
    onBackClicked: () -> Unit,
    onTrackClicked: (String) -> Unit,
    onLegAction: (String) -> Unit,
    onRefreshClick: () -> Unit,
    onOverviewClicked: (String) -> Unit,
    onSettingsClicked: () -> Unit,
    onMapClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0f),
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundDefaultBrush()),
        topBar = {
            LocalTopAppBar(
                titleText = state.legName ?: stringResource(R.string.into_the_wild),
                onBackClicked = onBackClicked
            )
        },
        bottomBar = {
            val fellowshipId = state.legId

            if (fellowshipId != null) LegScreenBottomBar(
                onLegAction = onLegAction,
                onTrackClicked = onTrackClicked,
                fellowshipId = fellowshipId,
                onOverviewClicked = onOverviewClicked,
                onSettingsClicked = onSettingsClicked,
                onMapClicked = onMapClicked,
                state = state
            ) else LocalBottomAppBar() { }
        }
    ) { innerPadding ->

        BackgroundDefault(Modifier, innerPadding) {
            when {
                state.isLoading -> RaceLoading(useLightVariant = true)
                state.showLoadError -> RaceLoadError(
                    onClick = onRefreshClick,
                    text = stringResource(R.string.retry),
                    useLightVariant = true
                )

                else -> PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = onRefreshClick,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Legs(innerPadding, state, modifier)
                }
            }
        }
    }
}

@SuppressLint("DefaultLocale")
@Composable
private fun Legs(innerPadding: PaddingValues, state: LegViewModel.LegState, modifier: Modifier) {
    val legDetails = state.legItems.orEmpty()

    LazyColumn(
        modifier = modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        items(legDetails, key = { it.id }) { legItem ->
            when (legItem) {
                is LegItemUi.LegProgress -> {
                    LegProgressBar(
                        progress = legItem.percentage,
                        startColour = Color(legItem.startColour),
                        endColour = Color(legItem.endColour),
                        totalDistanceIU = legItem.totalDistanceIU,
                        distanceUnit = legItem.distanceUnit
                    )
                }

                is LegItemUi.CharacterContribution -> {
                    Row(
                        Modifier
                            .padding(horizontal = LocalDimens.current.paddingSmall),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LocalTextQualifier(
                            text = legItem.characterName,
                            colour = MaterialTheme.colorScheme.secondary
                        )
                        LocalSpacerTiny()
                        LocalTextQualifier(
                            text = "${"%.2f".format(legItem.totalDistanceIU)} ${legItem.distanceUnit}",
                            colour = MaterialTheme.colorScheme.secondary
                        )
                        LocalSpacerTiny()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            legItem.modesOfTravel.forEach { mode ->
                                Icon(
                                    painter = painterResource(id = mode.iconResId),
                                    tint = MaterialTheme.colorScheme.secondary,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(24.dp)
                                )
                            }
                        }
                    }
                }

                is LegItemUi.TotalDistance -> {
                    Column(modifier = Modifier.padding(LocalDimens.current.paddingMedium)) {
                        LocalTextDefault(
                            text = stringResource(
                                R.string.you_have_travelled_miles_through,
                                ("%.2f".format(legItem.totalDistanceIU) + " " + legItem.distanceUnit)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegScreenBottomBar(
    state: LegViewModel.LegState,
    onLegAction: (String) -> Unit,
    onTrackClicked: (String) -> Unit,
    onOverviewClicked: (String) -> Unit,
    onSettingsClicked: () -> Unit,
    onMapClicked: () -> Unit,
    modifier: Modifier = Modifier,
    fellowshipId: String,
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
                enabled = state.previousLegId != null,
                contentDescription = stringResource(R.string.previous),
                icon = Icons.Default.ArrowBack,
                onClick = { state.previousLegId?.let { onLegAction(it) } }
            )

//            LocalIconButton(
//                contentDescription = stringResource(R.string.overview),
//                icon = Icons.Default.LocationOn,
//                onClick = { onOverviewClicked(fellowshipId) }
//            )


            LocalIconButton(
                contentDescription = stringResource(R.string.settings),
                icon = Icons.Default.Settings,
                onClick = { onSettingsClicked() }
            )

            LocalIconButton(
                contentDescription = stringResource(R.string.add_activity),
                icon = Icons.Default.Add,
                onClick = { onTrackClicked(fellowshipId) }
            )

            LocalIconButton(
                contentDescription = stringResource(R.string.map),
                icon = Icons.Default.Map,
                onClick = { onMapClicked() }
            )

            LocalIconButton(
                enabled = state.nextLegId != null,
                contentDescription = stringResource(R.string.next),
                icon = Icons.Default.ArrowForward,
                onClick = { state.nextLegId?.let { onLegAction(it) } }
            )
        }
    }
}

@Composable
fun LegProgressBar(
    distanceUnit: String,
    totalDistanceIU: Double,
    progress: Float,
    startColour: Color,
    endColour: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(LocalDimens.current.paddingMedium)
    ) {

        Spacer(modifier = Modifier.height(4.dp))

        GradientLegProgressBar(
            progress = progress,
            startColor = startColour,
            endColor = endColour,
            modifier = Modifier.clip(MaterialTheme.shapes.medium)
        )

        Spacer(modifier = Modifier.height(4.dp))

        LocalTextQualifier(
            text = stringResource(
                R.string.pc,
                (progress * 100).toInt(),
                "%.2f".format(totalDistanceIU) + " " + distanceUnit
            ),
            modifier = Modifier.align(Alignment.End),
            colour = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
fun GradientLegProgressBar(
    progress: Float,
    startColor: Color = Color(0xFF2E7D32),
    endColor: Color = Color(0xFFFFD700),
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
    ) {
        val width = size.width
        val height = size.height
        val cornerRadius = CornerRadius(height / 2, height / 2)

        drawRoundRect(
            color = trackColor,
            size = size,
            cornerRadius = cornerRadius
        )

        val progressWidth = width * progress.coerceIn(0f, 1f)

        if (progressWidth > 0) {
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(startColor, endColor),
                    start = Offset(0f, 0f),
                    end = Offset(progressWidth, 0f)
                ),
                size = Size(progressWidth, height),
                cornerRadius = cornerRadius
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LegScreenPreview() {
    LegContent(
        onBackClicked = {},
        onTrackClicked = {},
        state = LegViewModel.LegState(legId = "fake", legName = "Fake Leg"),
        onLegAction = {},
        onRefreshClick = {},
        onOverviewClicked = {},
        onSettingsClicked = {},
        onMapClicked = {}
    )
}

sealed class LegItemUi(open val id: String, open val distanceUnit: String) {

    data class TotalDistance(
        val totalDistanceIU: Double,
        val locationName: String,
        override val id: String,
        override val distanceUnit: String
    ) : LegItemUi(id, distanceUnit)

    data class CharacterContribution(
        val characterName: String,
        val totalDistanceIU: Double,
        val modesOfTravel: List<ModeOfTravel>,
        override val id: String,
        override val distanceUnit: String
    ) : LegItemUi(id, distanceUnit)

    data class LegProgress(
        val startColour: Int,
        val endColour: Int,
        val percentage: Float,
        val totalDistanceIU: Double,
        override val id: String,
        override val distanceUnit: String
    ) : LegItemUi(id, distanceUnit)
}
