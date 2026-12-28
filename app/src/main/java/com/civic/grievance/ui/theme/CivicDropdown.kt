package com.civic.grievance.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MenuItemColors
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

object CivicDropdownDefaults {
    val ContainerColor: Color = SurfaceWhite
    val Shape = RoundedCornerShape(14.dp)
    val Border = BorderStroke(1.dp, CardBorder)
    val TonalElevation = 0.dp
    val ShadowElevation = 4.dp

    @Composable
    fun itemColors(selected: Boolean): MenuItemColors {
        return MenuDefaults.itemColors(
            textColor = if (selected) Teal else Navy,
            trailingIconColor = Teal,
            leadingIconColor = Teal
        )
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun fieldColors(): TextFieldColors {
        return ExposedDropdownMenuDefaults.outlinedTextFieldColors(
            focusedContainerColor = SurfaceWhite,
            unfocusedContainerColor = SurfaceWhite,
            focusedTextColor = Navy,
            unfocusedTextColor = Navy,
            focusedBorderColor = Teal,
            unfocusedBorderColor = CardBorder,
            focusedLabelColor = Teal,
            unfocusedLabelColor = Muted,
            focusedTrailingIconColor = Teal,
            unfocusedTrailingIconColor = Muted
        )
    }
}

@Composable
fun CivicDropdownMenuItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    DropdownMenuItem(
        text = {
            Text(
                text = label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Teal else Navy
            )
        },
        trailingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Teal
                )
            }
        } else {
            null
        },
        onClick = onClick,
        colors = CivicDropdownDefaults.itemColors(selected),
        modifier = modifier.then(
            if (selected) {
                Modifier.background(Cyan.copy(alpha = 0.12f))
            } else {
                Modifier
            }
        )
    )
}
