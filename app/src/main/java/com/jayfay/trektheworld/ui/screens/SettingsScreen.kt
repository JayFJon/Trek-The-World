package com.jayfay.trektheworld.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jayfay.trektheworld.R
import com.jayfay.trektheworld.model.DistanceUnit
import com.jayfay.trektheworld.ui.components.BackgroundDefault
import com.jayfay.trektheworld.ui.components.LocalBottomAppBar
import com.jayfay.trektheworld.ui.components.LocalTextQualifier
import com.jayfay.trektheworld.ui.components.LocalTopAppBar
import com.jayfay.trektheworld.ui.components.backgroundDefaultBrush
import com.jayfay.trektheworld.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    BackHandler(onBack = onBackClicked)

    SelectUnitContent(
        state = state,
        onUnitSelected = { viewModel.onUnitSelected(it) },
        onBackClicked = onBackClicked,
        modifier = modifier
    )
}

@Composable
private fun SelectUnitContent(
    state: SettingsViewModel.SelectUnitState,
    onUnitSelected: (DistanceUnit) -> Unit,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0F),
        modifier = modifier
            .fillMaxSize()
            .background(backgroundDefaultBrush()),
        topBar = {
            LocalTopAppBar(
                titleText = stringResource(R.string.select_unit),
                onBackClicked = onBackClicked
            )
        },
        bottomBar = {
            LocalBottomAppBar() { }
        }
    ) { innerPadding ->
        BackgroundDefault(Modifier, innerPadding) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Top
            ) {
                DistanceUnit.entries.forEach { unit ->
                    UnitRow(
                        unit = unit,
                        isSelected = state.selectedUnit == unit,
                        onClick = { onUnitSelected(unit) }
                    )
                }
            }
        }
    }
}

@Composable
private fun UnitRow(
    unit: DistanceUnit,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = MaterialTheme.colorScheme.primary,
                unselectedColor = MaterialTheme.colorScheme.onSurface
            )
        )
        LocalTextQualifier(
            text = unit.label,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectUnitScreenPreview() {
    SelectUnitContent(
        state = SettingsViewModel.SelectUnitState(
            selectedUnit = DistanceUnit.KILOMETRE
        ),
        onUnitSelected = {},
        onBackClicked = {}
    )
}
