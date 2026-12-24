package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.TextMuted

/**
 * Windows-matched "Qty  [ 4  v ]" dropdown selector shared across Filament, Resin, and Nozzle cards.
 */
@Composable
fun QuantityDropdownButton(
    quantity: Int,
    onQuantitySelect: (Int) -> Unit,
    zeroLabel: String = "0 (Remove all)",
    zeroIsDanger: Boolean = true,
    testTag: String = "quantity_dropdown_button",
) {
    var expanded by remember { mutableStateOf(false) }
    val maxOption = maxOf(15, quantity + 5)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Qty",
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
        )
        Box {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = MaterialTheme.shapes.extraSmall,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(MaterialTheme.shapes.extraSmall)
                    .clickable { expanded = true }
                    .testTag(testTag),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
                ) {
                    Text(
                        text = "$quantity",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(end = 10.dp),
                    )
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = "Change quantity",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                val isZeroCurrent = quantity == 0
                DropdownMenuItem(
                    text = {
                        Text(
                            text = zeroLabel,
                            color = if (zeroIsDanger) CoralDanger else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (isZeroCurrent) FontWeight.Bold else FontWeight.Normal,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    trailingIcon = if (isZeroCurrent) {
                        {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "Current quantity",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        if (quantity != 0) onQuantitySelect(0)
                    },
                )
                for (option in 1..maxOption) {
                    val isCurrent = option == quantity
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "$option",
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = if (isCurrent) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        },
                        trailingIcon = if (isCurrent) {
                            {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "Current quantity",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        } else {
                            null
                        },
                        onClick = {
                            expanded = false
                            if (option != quantity) onQuantitySelect(option)
                        },
                    )
                }
            }
        }
    }
}

/**
 * Workshop card wrapper with a crisp left vertical status accent stripe (Windows app style).
 */
@Composable
fun AccentInventoryCard(
    accentColor: Color,
    content: @Composable () -> Unit,
) {
    WorkshopCardContainer {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accentColor),
            )
            Box(modifier = Modifier.weight(1f)) {
                content()
            }
        }
    }
}
