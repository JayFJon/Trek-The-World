package com.jayfay.trektheworld.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jayfay.trektheworld.ui.screens.ModeOfTravelUi
import com.jayfay.trektheworld.ui.theme.LocalDimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalLoadingButton(
    showLoading: Boolean,
    canSave: Boolean,
    modifier: Modifier = Modifier,
    buttonContainerColour: Color? = null,
    buttonContentColour: Color? = null,
    progressIndicatorColour: Color = MaterialTheme.colorScheme.onBackground,
    text: String,
    shape: Shape = ButtonDefaults.shape,
    onClick: () -> Unit
) {

    Button(
        onClick = onClick,
        shape = shape,
        enabled = canSave,

        modifier = modifier.height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = buttonContainerColour ?: when {
                canSave || showLoading -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.primary.copy(alpha = LocalDimens.current.disableContainerAlpha)
            },
            contentColor = buttonContentColour ?: when {
                canSave || showLoading -> MaterialTheme.colorScheme.onPrimary
                else -> MaterialTheme.colorScheme.onPrimary.copy(alpha = LocalDimens.current.disableTextAlpha)
            }
        )
    ) {
        if (showLoading) LocalIndicator(progressIndicatorColour) else Text(
            text = text,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun LocalLoadingButtonCurved(
    showLoading: Boolean,
    canSave: Boolean,
    modifier: Modifier,
    buttonContainerColour: Color? = null,
    buttonContentColour: Color? = null,
    progressIndicatorColour: Color = MaterialTheme.colorScheme.onBackground,
    text: String,
    visible: Boolean = true,
    onClick: () -> Unit
) {
    if (visible) {
        val parchmentShape = GenericShape { size, _ ->

            val width = size.width
            val height = size.height
            val cornerSize = 20f

            moveTo(cornerSize, 0f)
            lineTo(width - cornerSize, 0f)
            quadraticTo(width, 0f, width, height / 2)
            quadraticTo(width, height, width - cornerSize, height)
            lineTo(cornerSize, height)
            quadraticTo(0f, height, 0f, height / 2)
            quadraticTo(0f, 0f, cornerSize, 0f)
            close()
        }
        LocalLoadingButton(
            showLoading,
            canSave,
            modifier = modifier,
            buttonContainerColour,
            buttonContentColour,
            progressIndicatorColour,
            text,
            parchmentShape,
            onClick
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit),
    enabled: Boolean = true,
    visible: Boolean = true,
    contentColour: Color? = null
) {
    if (visible) {
        Button(
            onClick = onClick,
            modifier = modifier
                .height(56.dp),
            enabled = enabled,
            colors = ButtonDefaults.buttonColors(
                contentColor = contentColour ?: MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Text(text = text)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalIconButton(
    modifier: Modifier = Modifier,
    contentDescription: String,
    enabled: Boolean = true,
    icon: ImageVector,
    onClick: (() -> Unit)
) {
    FilledIconButton(
        enabled = enabled,
        onClick = onClick,
        modifier = modifier.size(56.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalProfileButton(
    userName: String,
    modifier: Modifier = Modifier,
    contentDescription: String,
    onClick: (() -> Unit)
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LocalTextQualifier(text = userName)
        LocalSpacerTiny()
        FilledIconButton(
            onClick = onClick,
            modifier = modifier.size(56.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = contentDescription
            )
        }
    }
}

@Composable
fun LocalSelectableIcon(
    modifier: Modifier = Modifier,
    mode: ModeOfTravelUi,
    lineColour: Color? = null,
    iconColour: Color? = null,
    onSelect: () -> Unit
) {
    Box(
        modifier = modifier
            .width(72.dp)
            .height(72.dp)
            .padding(vertical = 4.dp)
            .background(color = Color.Transparent)
            .clickable { onSelect() }
    ) {
        BackgroundOrnate(
            cornerSize = 8.dp,
            strokeWidth = 1.dp,
            lineColor = lineColour
                ?: if (mode.isSelected) MaterialTheme.colorScheme.onBackground
                else MaterialTheme.colorScheme.onBackground.copy(
                    alpha = LocalDimens.current.disableContainerAlpha
                )
        ) { }

        Icon(
            painter = painterResource(id = mode.iconResId),
            tint = iconColour ?: if (mode.isSelected) MaterialTheme.colorScheme.onBackground
            else MaterialTheme.colorScheme.onBackground.copy(alpha = LocalDimens.current.disableTextAlpha),
            contentDescription = null,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize()
        )
    }
}