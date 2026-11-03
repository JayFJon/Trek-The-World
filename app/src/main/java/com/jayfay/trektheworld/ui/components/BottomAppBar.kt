package com.jayfay.trektheworld.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jayfay.trektheworld.ui.theme.LocalDimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalBottomAppBar(
    barHeight: Dp = 80.dp,
    content: @Composable RowScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .navigationBarsPadding()
            .imePadding()
            .height(barHeight)
    ) {
        Row(
            Modifier
                .padding(
                    top = LocalDimens.current.paddingSmall,
                    start = LocalDimens.current.paddingMedium,
                    end = LocalDimens.current.paddingMedium
                )
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            content()
        }
        LocalSpacerCollapsible()
    }
}