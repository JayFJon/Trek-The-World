package com.jayfay.trektheworld.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.jayfay.trektheworld.R

@Composable
fun RaceLoading(useLightVariant: Boolean = false) {
    val infiniteTransition = rememberInfiniteTransition(label = "LoadingAnimations")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Alpha"
    )

    Column(
        Modifier
            .fillMaxSize()
            .alpha(alpha = alpha),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        LocalTextTitle(
            stringResource(R.string.for_frodo),
            colour = if (useLightVariant) colorResource(R.color.title) else Color.Unspecified
        )

        Spacer(modifier = Modifier.height(24.dp))

        val rotation by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 10000, easing = LinearEasing)
            ),
            label = "Rotation Angle"
        )

        Image(
            painter = painterResource(id = R.drawable.ic_ring),
            contentDescription = stringResource(R.string.loading_image),
            modifier = Modifier
                .size(90.dp)
                .rotate(rotation),
            colorFilter = if (useLightVariant) ColorFilter.tint(colorResource(R.color.title)) else null
        )
    }
}

@Composable
fun RaceLoadError(
    onClick: () -> Unit,
    text: String,
    useLightVariant: Boolean = false
) {

    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            stringResource(R.string.something_went_wrong),
            style = MaterialTheme.typography.bodyLarge,
            color = if (useLightVariant) colorResource(R.color.title) else Color.Unspecified,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .wrapContentWidth(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(32.dp))

        LocalButton(
            onClick = onClick,
            text = text
        )
    }
}