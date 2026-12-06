package com.example.albionarmory.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.albionarmory.data.local.entity.BuildEntity
import com.example.albionarmory.data.repository.BuildRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    val buildRepository: BuildRepository
) : ViewModel() {
    val builds = buildRepository.getAllBuilds()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun deleteBuild(buildId: Long) {
        viewModelScope.launch {
            val build = buildRepository.getBuildById(buildId)
            if (build != null) {
                buildRepository.deleteBuild(build)
            }
        }
    }

    class Factory(
        private val buildRepository: BuildRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {
            if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                return HomeViewModel(buildRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

fun BuildEntity.toBuildSummary(): BuildSummary {
    return BuildSummary(
        id = id,
        name = "Build #$id",

        weaponId = firstHandId,
        weaponName = firstHand,
        weaponIcon = firstHandIcon,

        offWeaponId = secondHandId,
        offWeaponName = secondHand,
        offWeaponIcon = secondHandIcon,

        helmetId = headId,
        helmetName = head,
        helmetIcon = headIcon,

        chestId = chestId,
        chestName = chest,
        chestIcon = chestIcon,

        bootsId = bootsId,
        bootsName = boots,
        bootsIcon = bootsIcon,

        capeId = capeId,
        capeName = cape,
        capeIcon = capeIcon,

        bagId = bagId,
        bagName = bag,
        bagIcon = bagIcon,

        mountId = mountId,
        mountName = mount,
        mountIcon = mountIcon
    )
}