package com.example.albionarmory.ui.screens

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
import androidx.compose.ui.unit.dp

data class BuildSummary(
    val id: Long,
    val name: String,
    val weaponName: String?,
    val helmetName: String?,
    val chestName: String?,
    val bootsName: String?,
    val capeName: String?,
    val bagName: String?,
    val mountName: String?
)

@Composable
fun HomeScreen(
    builds: List<BuildSummary> = emptyList(),
    onCreateBuild: () -> Unit,
    onBuildClick: (BuildSummary) -> Unit = {},
    onDeleteBuild: (Long) -> Unit = {}
) {
    var expandedBuildId by remember {
        mutableStateOf<Long?>(null)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Builds",
                style = MaterialTheme.typography.headlineMedium
            )
            FilledTonalButton(onClick = onCreateBuild) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
                Spacer(Modifier.width(6.dp))
                Text("New build")
            }
        }
        Spacer(Modifier.height(20.dp))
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
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Create build")
                    }
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = builds,
                    key = { it.id }
                ) { build ->
                    val isExpanded = expandedBuildId == build.id
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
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
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                        contentDescription = if (isExpanded) {
                                            "Hide build"
                                        } else {
                                            "Show build"
                                        }
                                    )
                                }
                                IconButton(
                                    onClick = {},
                                    enabled = false
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit build"
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onDeleteBuild(build.id)
                                        if (expandedBuildId == build.id) {
                                            expandedBuildId = null
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete build",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            if (isExpanded) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                                Text(
                                    text = "Equipment",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Spacer(Modifier.height(8.dp))
                                EquipmentPreviewRow("Weapon", build.weaponName)
                                EquipmentPreviewRow("Helmet", build.helmetName)
                                EquipmentPreviewRow("Chest", build.chestName)
                                EquipmentPreviewRow("Boots", build.bootsName)
                                EquipmentPreviewRow("Cape", build.capeName)
                                EquipmentPreviewRow("Bag", build.bagName)
                                EquipmentPreviewRow("Mount", build.mountName)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EquipmentPreviewRow(
    slot: String,
    itemName: String?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = slot,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = itemName ?: "Not selected",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}