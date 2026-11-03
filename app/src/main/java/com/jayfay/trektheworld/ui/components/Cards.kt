package com.jayfay.trektheworld.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun LocalCard(
    modifier: Modifier = Modifier,
    borderColour: Color = MaterialTheme.colorScheme.onBackground,
    contentColour: Color = MaterialTheme.colorScheme.secondary,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {

    Card(
        modifier = modifier
            .border(1.dp, borderColour, MaterialTheme.shapes.medium)
            .padding(3.dp)
//            .border(1.dp, borderColour, MaterialTheme.shapes.medium)
            .then(
                if (onClick != null) Modifier.clickable { onClick() } else Modifier
            ),
        colors = CardDefaults.cardColors(containerColor = contentColour),
        shape = MaterialTheme.shapes.medium
    ) {
        content()
    }
}