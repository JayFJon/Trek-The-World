package com.jayfay.trektheworld.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource

import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.jayfay.trektheworld.Configuration.MAP_LOCATION_COORD_SIZE_X
import com.jayfay.trektheworld.Configuration.MAP_LOCATION_COORD_SIZE_Y
import com.jayfay.trektheworld.Configuration.MAP_MAX_ZOOM
import com.jayfay.trektheworld.Configuration.MAP_MIN_ZOOM
import com.jayfay.trektheworld.R
import com.jayfay.trektheworld.ui.components.BackgroundDefault
import com.jayfay.trektheworld.ui.components.LocalBottomAppBar
import com.jayfay.trektheworld.ui.components.LocalTopAppBar
import com.jayfay.trektheworld.ui.components.backgroundDefaultBrush
import com.jayfay.trektheworld.viewmodel.MapViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: MapViewModel,
    onBackClicked: () -> Unit
) {
    BackHandler(onBack = onBackClicked)
    val state by viewModel.state.collectAsState()

    MapContent(
        state = state,
        onBackClicked = onBackClicked,
        onMapTapped = { x, y -> },
        onClearDots = { },
        onImageSizeChanged = { width, height -> viewModel.setImageSize(width, height) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapContent(
    state: MapViewModel.MapState,
    onBackClicked: () -> Unit,
    onMapTapped: (Float, Float) -> Unit,
    onClearDots: () -> Unit,
    onImageSizeChanged: (Int, Int) -> Unit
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
            LocalBottomAppBar() { }
        }
    ) { innerPadding ->
        BackgroundDefault(Modifier, innerPadding) {
            PullToRefreshBox(
                isRefreshing = false, //state.isRefreshing,
                onRefresh = {}, //onRefreshClick,
                modifier = Modifier.fillMaxSize()
            ) {
                MapImageContainer(
                    state = state,
                    onMapTapped = onMapTapped,
                    onImageSizeChanged = onImageSizeChanged
                )

                if (state.fellowshipLocations.isNotEmpty()) {
                    CharacterLegend(
                        fellowshipsMarkers = state.fellowshipLocations,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MapImageContainer(
    state: MapViewModel.MapState,
    onMapTapped: (Float, Float) -> Unit,
    onImageSizeChanged: (Int, Int) -> Unit
) {

    //
    val refWidth = MAP_LOCATION_COORD_SIZE_X
    val refHeight = MAP_LOCATION_COORD_SIZE_Y

    val painter = painterResource(id = R.drawable.world)
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    val intrinsicSize = painter.intrinsicSize

    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(intrinsicSize) {
        if (intrinsicSize.width > 0 && intrinsicSize.height > 0) {
            onImageSizeChanged(intrinsicSize.width.toInt(), intrinsicSize.height.toInt())
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates -> containerSize = coordinates.size }
            .pointerInput(intrinsicSize, containerSize) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(MAP_MIN_ZOOM, MAP_MAX_ZOOM)
                    offset += pan
                }
            }
            .pointerInput(intrinsicSize, containerSize) {
                detectTapGestures { tapOffset ->
                    if (intrinsicSize.width <= 0 || intrinsicSize.height <= 0 || containerSize.width <= 0 || containerSize.height <= 0) return@detectTapGestures

                    val adjustedTapX = (tapOffset.x - offset.x) / scale
                    val adjustedTapY = (tapOffset.y - offset.y) / scale

                    val intrinsicRatio = intrinsicSize.width / intrinsicSize.height
                    val containerRatio =
                        containerSize.width.toFloat() / containerSize.height.toFloat()

                    val displayedWidth: Float
                    val displayedHeight: Float
                    val offsetX: Float
                    val offsetY: Float

                    if (containerRatio > intrinsicRatio) {
                        displayedHeight = containerSize.height.toFloat()
                        displayedWidth = displayedHeight * intrinsicRatio
                        offsetX = (containerSize.width - displayedWidth) / 2
                        offsetY = 0f
                    } else {
                        displayedWidth = containerSize.width.toFloat()
                        displayedHeight = displayedWidth / intrinsicRatio
                        offsetX = 0f
                        offsetY = (containerSize.height - displayedHeight) / 2
                    }

                    val relativeX = tapOffset.x - offsetX
                    val relativeY = tapOffset.y - offsetY

                    if (relativeX in 0f..displayedWidth && relativeY in 0f..displayedHeight) {
                        val pixelX = (relativeX / displayedWidth) * intrinsicSize.width
                        val pixelY = (relativeY / displayedHeight) * intrinsicSize.height
                        onMapTapped(pixelX, pixelY)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {

        Box(
            modifier = Modifier
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
        ) {
            Image(
                painter = painter,
                contentDescription = stringResource(R.string.world_map),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                if (intrinsicSize.width <= 0 || intrinsicSize.height <= 0) return@Canvas

                val intrinsicRatio = intrinsicSize.width / intrinsicSize.height
                val containerRatio = size.width / size.height

                val displayedWidth: Float
                val displayedHeight: Float
                val offsetX: Float
                val offsetY: Float

                if (containerRatio > intrinsicRatio) {
                    displayedHeight = size.height
                    displayedWidth = displayedHeight * intrinsicRatio
                    offsetX = (size.width - displayedWidth) / 2
                    offsetY = 0f
                } else {
                    displayedWidth = size.width
                    displayedHeight = displayedWidth / intrinsicRatio
                    offsetX = 0f
                    offsetY = (size.height - displayedHeight) / 2
                }

                state.fellowshipLocations.forEach { location ->
                    val normalizedX = location.x / refWidth
                    val normalizedY = location.y / refHeight

                    val drawX = offsetX + (normalizedX * displayedWidth)
                    val drawY = offsetY + (normalizedY * displayedHeight)

                    drawCircle(
                        color = Color(location.color),
                        radius = 20f / scale,
                        center = Offset(drawX, drawY)
                    )
                }
            }
        }
    }
}

@Composable
fun CharacterLegend(
    fellowshipsMarkers: List<MapViewModel.FellowshipMapMarker>,
    modifier: Modifier = Modifier
) {

    ElevatedCard(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = androidx.compose.material3.CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
        )
    ) {
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.heightIn(max = 250.dp)
        ) {
            items(fellowshipsMarkers) { fellowship ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Color indicator
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(Color(fellowship.color), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    // Fellowship name
                    Column {
                        Text(
                            text = fellowship.fellowshipName,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            text = fellowship.characterNames.joinToString(),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}
