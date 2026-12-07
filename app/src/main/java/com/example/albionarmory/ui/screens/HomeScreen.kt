package com.example.albionarmory.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

data class BuildSummary(
    val id: Long,
    val name: String,
    val weaponId: Int?,
    val weaponName: String?,
    val weaponIcon: String?,
    val offWeaponId: Int?,
    val offWeaponName: String?,
    val offWeaponIcon: String?,
    val helmetId: Int?,
    val helmetName: String?,
    val helmetIcon: String?,
    val chestId: Int?,
    val chestName: String?,
    val chestIcon: String?,
    val bootsId: Int?,
    val bootsName: String?,
    val bootsIcon: String?,
    val capeId: Int?,
    val capeName: String?,
    val capeIcon: String?,
    val bagId: Int?,
    val bagName: String?,
    val bagIcon: String?,
    val mountId: Int?,
    val mountName: String?,
    val mountIcon: String?
)

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun HomeScreen(
    builds: List<BuildSummary> = emptyList(),
    onCreateBuild: () -> Unit,
    onBuildClick: (BuildSummary) -> Unit = {},
    onDeleteBuild: (Long) -> Unit = {},
    onShowBuildDetails: (BuildSummary) -> Unit = {}
) {
    var expandedBuildId by remember { mutableStateOf<Long?>(null) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedBuildIds by remember { mutableStateOf(setOf<Long>()) }
    var pendingDeleteIds by remember { mutableStateOf<List<Long>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        val isCompactScreen = LocalConfiguration.current.screenWidthDp < 600

        if (isCompactScreen) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "My Builds",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "${builds.size} saved builds",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (builds.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                selectionMode = !selectionMode
                                selectedBuildIds = emptySet()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                if (selectionMode) "Cancel" else "Delete Builds",
                                maxLines = 1
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = onCreateBuild,
                        modifier = if (builds.isNotEmpty()) {
                            Modifier.weight(1f)
                        } else {
                            Modifier
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("New build", maxLines = 1)
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "My Builds",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "${builds.size} saved builds",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (builds.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                selectionMode = !selectionMode
                                selectedBuildIds = emptySet()
                            }
                        ) {
                            Text(if (selectionMode) "Cancel" else "Delete Builds")
                        }
                    }

                    FilledTonalButton(onClick = onCreateBuild) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("New build")
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        if (selectionMode && builds.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${selectedBuildIds.size} selected",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                selectedBuildIds =
                                    if (selectedBuildIds.size == builds.size) {
                                        emptySet()
                                    } else {
                                        builds.map { it.id }.toSet()
                                    }
                            }
                        ) {
                            Text(
                                if (selectedBuildIds.size == builds.size) {
                                    "Deselect all"
                                } else {
                                    "Select all"
                                }
                            )
                        }
                        TextButton(
                            onClick = {
                                pendingDeleteIds = builds.map { it.id }
                            }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "Delete all",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Button(
                            enabled = selectedBuildIds.isNotEmpty(),
                            onClick = {
                                pendingDeleteIds = selectedBuildIds.toList()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Delete selected")
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        if (builds.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "No builds yet",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Create your first Albion build.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onCreateBuild) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Create build")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = builds,
                    key = { it.id }
                ) { build ->
                    val isExpanded = expandedBuildId == build.id
                    val isSelected = build.id in selectedBuildIds
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 2.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (selectionMode) {
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { checked ->
                                            selectedBuildIds =
                                                if (checked) {
                                                    selectedBuildIds + build.id
                                                } else {
                                                    selectedBuildIds - build.id
                                                }
                                        }
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = build.name,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = build.weaponName
                                            ?: "No weapon selected",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        expandedBuildId =
                                            if (isExpanded) null else build.id
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isExpanded) {
                                            Icons.Default.VisibilityOff
                                        } else {
                                            Icons.Default.Visibility
                                        },
                                        contentDescription = "Show or hide build"
                                    )
                                }
                                if (!selectionMode) {
                                    IconButton(
                                        onClick = {
                                            onBuildClick(build)
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Edit build"
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            pendingDeleteIds = listOf(build.id)
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete build",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                            if (isExpanded) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                                Text(
                                    text = "Equipment loadout",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Spacer(Modifier.height(12.dp))
                                val equipment = listOf(
                                    Triple("Main Hand", build.weaponName, build.weaponIcon),
                                    Triple("Off Hand", build.offWeaponName, build.offWeaponIcon),
                                    Triple("Helmet", build.helmetName, build.helmetIcon),
                                    Triple("Cape", build.capeName, build.capeIcon),
                                    Triple("Chest", build.chestName, build.chestIcon),
                                    Triple("Bag", build.bagName, build.bagIcon),
                                    Triple("Boots", build.bootsName, build.bootsIcon),
                                    Triple("Mount", build.mountName, build.mountIcon)
                                )
                                equipment.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { item ->
                                            EquipmentPreviewItem(
                                                slot = item.first,
                                                itemName = if (
                                                    item.first == "Off Hand" &&
                                                    build.weaponIcon?.contains("_2H_", ignoreCase = true) == true
                                                ) {
                                                    build.weaponName
                                                } else {
                                                    item.second
                                                },
                                                iconUrl = if (
                                                    item.first == "Off Hand" &&
                                                    build.weaponIcon?.contains("_2H_", ignoreCase = true) == true
                                                ) {
                                                    build.weaponIcon
                                                } else {
                                                    item.third
                                                },
                                                isUnavailable = item.first == "Off Hand" &&
                                                        build.weaponIcon?.contains("_2H_", ignoreCase = true) == true,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = {
                                        onShowBuildDetails(build)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Show build details")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDeleteIds?.let { ids ->
        AlertDialog(
            onDismissRequest = {
                pendingDeleteIds = null
            },
            title = {
                Text(
                    if (ids.size == builds.size) {
                        "Delete all builds?"
                    } else if (ids.size == 1) {
                        "Delete build?"
                    } else {
                        "Delete builds?"
                    }
                )
            },
            text = {
                Text(
                    if (ids.size == 1) {
                        "Are you sure you want to delete this build? This action cannot be undone."
                    } else {
                        "Are you sure you want to delete ${ids.size} builds? This action cannot be undone."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        ids.forEach(onDeleteBuild)
                        selectedBuildIds = emptySet()
                        pendingDeleteIds = null
                        expandedBuildId = null
                        selectionMode = false
                    }
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingDeleteIds = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun EquipmentPreviewItem(
    slot: String,
    itemName: String?,
    iconUrl: String?,
    modifier: Modifier = Modifier,
    isUnavailable: Boolean = false
) {
    Row(
        modifier = modifier.padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!iconUrl.isNullOrBlank()) {
            AsyncImage(
                model = iconUrl,
                contentDescription = itemName,
                modifier = Modifier
                    .size(40.dp)
                    .alpha(if (isUnavailable) 0.75f else 1f),
                contentScale = ContentScale.Fit
            )
        } else {
            Spacer(Modifier.size(40.dp))
        }
        Spacer(Modifier.width(8.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = slot,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = itemName ?: "Not selected",
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                color = if (isUnavailable) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}