package com.example.albionarmory.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.albionarmory.data.remote.ItemData

data class EquipmentGridItem(
    val name: String?,
    val icon: String?
)

private val GridSpacing = 8.dp
private const val COLUMNS = 3

@Composable
fun EquipmentGrid(
    bag: EquipmentGridItem?,
    helmet: EquipmentGridItem?,
    cape: EquipmentGridItem?,
    weapon: EquipmentGridItem?,
    chest: EquipmentGridItem?,
    boots: EquipmentGridItem?,
    mount: EquipmentGridItem?,
    modifier: Modifier = Modifier,
    selectedSlot: String? = null,
    onSlotSelected: ((String) -> Unit)? = null,
    offWeapon: EquipmentGridItem? = null,
    mainHandWeapon: ItemData? = null,
    maxSlotSize: Dp = 120.dp
) {
    val isTwoHanded = mainHandWeapon?.identifier?.contains("_2H_") == true
    val maxGridWidth = maxSlotSize * COLUMNS + GridSpacing * (COLUMNS - 1)

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = maxGridWidth)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(GridSpacing)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(GridSpacing)
            ) {
                EquipmentSlot("Bag", "BAG", bag, selectedSlot, Modifier.weight(1f), onSlotSelected)
                EquipmentSlot("Head", "HELMET", helmet, selectedSlot, Modifier.weight(1f), onSlotSelected)
                EquipmentSlot("Cape", "CAPE", cape, selectedSlot, Modifier.weight(1f), onSlotSelected)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(GridSpacing)
            ) {
                EquipmentSlot("Main hand", "WEAPON", weapon, selectedSlot, Modifier.weight(1f), onSlotSelected)
                EquipmentSlot("Chest", "CHEST", chest, selectedSlot, Modifier.weight(1f), onSlotSelected)
                EquipmentSlot(
                    slotName = "Off-hand",
                    slotId = "OFF_WEAPON",
                    item = if (isTwoHanded && mainHandWeapon != null) {
                        EquipmentGridItem(mainHandWeapon.name, mainHandWeapon.icon)
                    } else {
                        offWeapon
                    },
                    selectedSlot = selectedSlot,
                    modifier = Modifier.weight(1f),
                    onSlotSelected = if (isTwoHanded) null else onSlotSelected,
                    iconAlpha = if (isTwoHanded) 0.75f else 1f
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(GridSpacing)
            ) {
                Spacer(modifier = Modifier.weight(1f))
                EquipmentSlot("Boots", "BOOTS", boots, selectedSlot, Modifier.weight(1f), onSlotSelected)
                EquipmentSlot("Mount", "MOUNT", mount, selectedSlot, Modifier.weight(1f), onSlotSelected)
            }
        }
    }
}

@Composable
private fun EquipmentSlot(
    slotName: String,
    slotId: String,
    item: EquipmentGridItem?,
    selectedSlot: String?,
    modifier: Modifier,
    onSlotSelected: ((String) -> Unit)?,
    iconAlpha: Float = 1f
) {
    Card(
        modifier = modifier
            .aspectRatio(0.9f)
            .clickable(enabled = onSlotSelected != null) {
                onSlotSelected?.invoke(slotId)
            },
        colors = CardDefaults.cardColors(
            containerColor = if (selectedSlot == slotId) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = slotName,
                style = MaterialTheme.typography.labelMedium
            )
            if (item?.icon != null) {
                AsyncImage(
                    model = item.icon,
                    contentDescription = item.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .alpha(iconAlpha),
                    contentScale = ContentScale.Fit
                )
            }
            if (item?.name != null) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}