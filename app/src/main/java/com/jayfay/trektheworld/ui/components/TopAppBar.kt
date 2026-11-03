package com.jayfay.trektheworld.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jayfay.trektheworld.R
import com.jayfay.trektheworld.ui.theme.Bilbo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalTopAppBar(
    titleText: String,
    modifier: Modifier = Modifier,
    onBackClicked: (() -> Unit)? = null,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    containerColor: Color = Color.Transparent,
    barHeight: Dp = 100.dp
) {
    TopAppBar(
        title = {
            BoxWithConstraints(
                modifier = Modifier.fillMaxHeight(),
                contentAlignment = Alignment.CenterStart
            ) {
                val defaultFontSize = (maxHeight.value * 0.7f).sp
                var fontSize by remember(titleText) { mutableStateOf(defaultFontSize) }
                var readyToDraw by remember(titleText) { mutableStateOf(false) }

                Text(
                    text = titleText,
                    style = TextStyle(
                        fontSize = fontSize,
                        fontFamily = Bilbo
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier.drawWithContent { if (readyToDraw) drawContent() },
                    onTextLayout = { textLayoutResult ->
                        if (textLayoutResult.hasVisualOverflow) {
                            fontSize *= 0.9f
                        } else {
                            readyToDraw = true
                        }
                    }
                )
            }
        },
        navigationIcon = {
            if (onBackClicked != null) {
                IconButton(onClick = onBackClicked) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            titleContentColor = textColor,
            navigationIconContentColor = textColor
        ),
        modifier = modifier.height(barHeight)
    )
}