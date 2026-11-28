package com.probabilitylab.app.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.probabilitylab.app.core.design.LabType
import com.probabilitylab.app.core.design.LocalPalette
import com.probabilitylab.app.core.design.Radii
import com.probabilitylab.app.core.design.Spacing

@Composable
fun LabSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    label: String? = null,
    valueText: String? = null,
    enabled: Boolean = true
) {
    val palette = LocalPalette.current
    Column(modifier.fillMaxWidth()) {
        if (label != null) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, style = LabType.Caption, color = palette.textSecondary)
                if (valueText != null) {
                    ValueBadge(valueText, color = palette.accent)
                }
            }
            Spacer(Modifier.height(2.dp))
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = palette.accent,
                activeTrackColor = palette.accent,
                inactiveTrackColor = palette.border,
                activeTickColor = Color.Transparent,
                inactiveTickColor = palette.textTertiary.copy(alpha = 0.5f)
            )
        )
    }
}

@Composable
fun LabTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    supportingText: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = LocalPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label, style = LabType.Caption) },
        singleLine = singleLine,
        enabled = enabled,
        isError = isError,
        supportingText = supportingText?.let {
            { Text(it, style = LabType.Caption, color = if (isError) palette.danger else palette.textTertiary) }
        },
        trailingIcon = trailing,
        textStyle = LabType.NumberSmall.copy(color = palette.textPrimary, fontSize = 16.sp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = Radii.small,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.accent.copy(alpha = 0.7f),
            unfocusedBorderColor = palette.border,
            focusedLabelColor = palette.accent,
            unfocusedLabelColor = palette.textTertiary,
            cursorColor = palette.accent,
            focusedContainerColor = palette.surface,
            unfocusedContainerColor = palette.surface,
            errorBorderColor = palette.danger,
            errorLabelColor = palette.danger,
            disabledContainerColor = palette.surface,
            disabledBorderColor = palette.border.copy(alpha = 0.5f),
            disabledTextColor = palette.textTertiary
        )
    )
}

@Composable
fun StepperField(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    range: IntRange = 1..100,
    label: String? = null,
    step: Int = 1
) {
    val palette = LocalPalette.current
    Column(modifier) {
        if (label != null) {
            Text(label, style = LabType.Caption, color = palette.textSecondary)
            Spacer(Modifier.height(6.dp))
        }
        Row(
            modifier = Modifier
                .clip(Radii.small)
                .background(palette.surface)
                .border(1.dp, palette.border, Radii.small)
                .padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StepperButton("−", enabled = value > range.first) {
                onValueChange((value - step).coerceIn(range))
            }
            Text(
                text = value.toString(),
                style = LabType.NumberSmall,
                color = palette.textPrimary,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            StepperButton("+", enabled = value < range.last) {
                onValueChange((value + step).coerceIn(range))
            }
        }
    }
}

@Composable
private fun StepperButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalPalette.current
    Box(
        modifier = Modifier
            .clip(Radii.small)
            .background(palette.surfaceCard)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = LabType.Subtitle,
            color = if (enabled) palette.textPrimary else palette.textTertiary
        )
    }
}

@Composable
fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val palette = LocalPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(Radii.small)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) }
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = LabType.Body, color = palette.textPrimary)
            if (subtitle != null) {
                Spacer(Modifier.height(3.dp))
                Text(subtitle, style = LabType.Caption, color = palette.textSecondary)
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF0A0E16),
                checkedTrackColor = palette.accent,
                uncheckedThumbColor = palette.textSecondary,
                uncheckedTrackColor = palette.surfaceCard,
                uncheckedBorderColor = palette.border
            )
        )
    }
}

@Composable
fun SettingRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    val palette = LocalPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(Radii.small)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        onClick = onClick
                    )
                } else Modifier
            )
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = LabType.Body, color = palette.textPrimary)
            if (subtitle != null) {
                Spacer(Modifier.height(3.dp))
                Text(subtitle, style = LabType.Caption, color = palette.textSecondary)
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun KeyValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color? = null
) {
    val palette = LocalPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = LabType.Caption, color = palette.textSecondary, modifier = Modifier.weight(1f))
        Text(value, style = LabType.NumberSmall, color = valueColor ?: palette.textPrimary)
    }
}
