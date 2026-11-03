package com.jayfay.trektheworld.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalSpacerCollapsible() {
    Spacer(modifier = Modifier.heightIn(8.dp, 48.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalSpacerMedium() {
    Spacer(modifier = Modifier
        .height(16.dp)
        .width(16.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalSpacerTiny() {
    Spacer(modifier = Modifier
        .height(4.dp)
        .width(4.dp))
}