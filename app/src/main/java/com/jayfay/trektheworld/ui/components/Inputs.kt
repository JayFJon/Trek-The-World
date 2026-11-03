package com.jayfay.trektheworld.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.jayfay.trektheworld.ui.theme.LocalDimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalTextField(
    label: String,
    value: String,
    textColour: Color? = null,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    maxLength: Int = 50,
    onValueChanged: (String) -> Unit
) {

    val outlinedFieldTextColour =
        textColour ?: if (value.isNotBlank()) MaterialTheme.colorScheme.onBackground
        else MaterialTheme.colorScheme.primary.copy(alpha = LocalDimens.current.emptyContentAlpha)

    OutlinedTextField(
        value = value,
        onValueChange = {
            if (it.length <= maxLength) {
                onValueChanged(it)
            }
        },
        label = { Text(label) },
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .sideBrackets(color = outlinedFieldTextColour),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = outlinedFieldTextColour,
            unfocusedTextColor = outlinedFieldTextColour,
            focusedLabelColor = outlinedFieldTextColour,
            unfocusedLabelColor = outlinedFieldTextColour,
            cursorColor = outlinedFieldTextColour,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
        )
    )
}