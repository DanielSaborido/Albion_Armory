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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

data class BuildSummary(
    val id: Long,
    val name: String,
    val weaponId: Int?,
    val weaponName: String?,
    val weaponIcon: String?,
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

@Composable
fun HomeScreen(
    builds: List<BuildSummary> = emptyList(),
    onCreateBuild: () -> Unit,
    onBuildClick: (BuildSummary) -> Unit = {},
    onDeleteBuild: (Long) -> Unit = {},
    onShowBuildDetails: (BuildSummary) -> Unit = {}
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
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = build.name,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = build.weaponName?: "No weapon selected",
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
                                        imageVector = if (isExpanded) Icons.Default.VisibilityOff
                                        else Icons.Default.Visibility,
                                        contentDescription = "Show or hide build"
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onBuildClick(build)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit build"
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onDeleteBuild(build.id)
                                        if (isExpanded) expandedBuildId = null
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
                                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "Equipment",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        EquipmentPreviewItem(
                                            "Weapon",
                                            build.weaponName,
                                            build.weaponIcon
                                        )
                                        EquipmentPreviewItem(
                                            "Helmet",
                                            build.helmetName,
                                            build.helmetIcon
                                        )
                                        EquipmentPreviewItem(
                                            "Chest",
                                            build.chestName,
                                            build.chestIcon
                                        )
                                        EquipmentPreviewItem(
                                            "Boots",
                                            build.bootsName,
                                            build.bootsIcon
                                        )
                                        EquipmentPreviewItem(
                                            "Cape",
                                            build.capeName,
                                            build.capeIcon
                                        )
                                        EquipmentPreviewItem(
                                            "Bag",
                                            build.bagName,
                                            build.bagIcon
                                        )
                                        EquipmentPreviewItem(
                                            "Mount",
                                            build.mountName,
                                            build.mountIcon
                                        )
                                    }
                                    Button(
                                        onClick = { onShowBuildDetails(build) },
                                        modifier = Modifier.padding(top = 24.dp)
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
    }
}

@Composable
private fun EquipmentPreviewItem(
    slot: String,
    itemName: String?,
    iconUrl: String?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!iconUrl.isNullOrBlank()) {
            AsyncImage(
                model = iconUrl,
                contentDescription = itemName,
                modifier = Modifier.size(44.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Spacer(Modifier.size(44.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                slot,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                itemName ?: "Not selected",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}