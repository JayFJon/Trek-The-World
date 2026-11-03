package com.jayfay.trektheworld.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.jayfay.trektheworld.ui.theme.Bilbo


@Composable
fun LocalTextTitle(title: String, colour: Color? = null) = Text(
    text = title,
    fontFamily = Bilbo,
    fontSize = 42.sp,
    color = colour ?: MaterialTheme.colorScheme.onBackground
)

@Composable
fun LocalTextSubTitle(text: String, colour: Color? = null) = Text(
    text = text,
    fontFamily = Bilbo,
    fontSize = 32.sp,
    color = colour ?: MaterialTheme.colorScheme.onBackground
)

@Composable
fun LocalTextDefault(text: String, colour: Color? = null) = Text(
    text = text,
    fontFamily = Bilbo,
    fontSize = 24.sp,
    color = colour ?: MaterialTheme.colorScheme.onBackground,
)

@Composable
fun LocalTextQualifier(text: String, colour: Color? = null, modifier: Modifier = Modifier) = Text(
    modifier = modifier,
    text = text,
    fontFamily = Bilbo,
    fontSize = 18.sp,
    color = colour ?: MaterialTheme.colorScheme.onBackground
)