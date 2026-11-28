package com.example.albionarmory.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class BuildSummary(
    val id: Long,
    val name: String,
    val weaponName: String?
)

@Composable
fun HomeScreen(
    builds: List<BuildSummary> = emptyList(),
    onCreateBuild: () -> Unit,
    onBuildClick: (BuildSummary) -> Unit = {}
) {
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
            FilledTonalButton(
                onClick = onCreateBuild
            ) {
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
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onBuildClick(build)
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = build.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = build.weaponName ?: "No weapon selected",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}