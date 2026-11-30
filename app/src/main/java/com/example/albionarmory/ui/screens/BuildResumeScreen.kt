package com.example.albionarmory.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.albionarmory.data.remote.AccessoryData
import com.example.albionarmory.data.remote.ArmorData
import com.example.albionarmory.data.remote.WeaponData

@Composable
fun BuildResumeScreen(
    viewModel: NewBuildViewModel,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Back",
                modifier = Modifier
                    .padding(8.dp)
            )
            Text(
                text = "Review Build",
                style = MaterialTheme.typography.headlineSmall
            )
        }
        Text(
            text = "Equipment",
            style = MaterialTheme.typography.titleLarge
        )
        EquipmentGrid(
            bag = state.selectedBag,
            helmet = state.selectedHelmet,
            cape = state.selectedCape,
            weapon = state.weapons.firstOrNull {
                it.id == state.selectedWeaponId
            },
            chest = state.selectedChest,
            mount = state.selectedMount
        )
        Text(
            text = "Equipment bonuses",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "We’ll display the combined bonuses provided by your selected equipment here."
        )
        Text(
            text = "Item details",
            style = MaterialTheme.typography.titleLarge
        )
        Text("Weapon, armor, cape, bag and mount details will appear here.")
        Button(
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Confirm Build")
        }
        TextButton(onClick = onBack) {
            Text("Back")
        }
    }
}


@Composable
private fun EquipmentGrid(
    bag: AccessoryData?,
    helmet: ArmorData?,
    cape: AccessoryData?,
    weapon: WeaponData?,
    chest: ArmorData?,
    mount: AccessoryData?
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EquipmentSlot("Bag", bag?.name, bag?.icon, Modifier.weight(1f))
            EquipmentSlot("Head", helmet?.name, helmet?.icon, Modifier.weight(1f))
            EquipmentSlot("Cape", cape?.name, cape?.icon, Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EquipmentSlot("Weapon", weapon?.name, weapon?.icon, Modifier.weight(1f))
            EquipmentSlot("Chest", chest?.name, chest?.icon, Modifier.weight(1f))
            EquipmentSlot("Secondary", null, null, Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EquipmentSlot("", null, null, Modifier.weight(1f))
            EquipmentSlot("Mount", mount?.name, mount?.icon, Modifier.weight(1f))
            EquipmentSlot("", null, null, Modifier.weight(1f))
        }
    }
}

@Composable
private fun EquipmentSlot(
    slotName: String,
    itemName: String?,
    imageUrl: String?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.aspectRatio(0.9f),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (slotName.isNotBlank()) {
                Text(
                    text = slotName,
                    style = MaterialTheme.typography.labelMedium
                )
            }
            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = itemName,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentScale = ContentScale.Fit
                )
            }
            if (itemName != null) {
                Text(
                    text = itemName,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    }
}