package com.example.albionarmory.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.albionarmory.data.remote.CategoryData
import com.example.albionarmory.data.remote.ItemData
import com.example.albionarmory.data.remote.ItemKind
import com.example.albionarmory.data.remote.SubcategoryData
import com.example.albionarmory.data.repository.AlbionRepository
import com.example.albionarmory.data.repository.BuildRepository
import com.example.albionarmory.data.repository.categoriesFor
import com.example.albionarmory.data.repository.itemById
import com.example.albionarmory.data.repository.itemsFor
import com.example.albionarmory.data.repository.spellsFor
import com.example.albionarmory.data.repository.statsFor
import com.example.albionarmory.ui.components.EquipSlot
import com.example.albionarmory.ui.components.Load
import com.example.albionarmory.ui.components.canEquipOffHand
import com.example.albionarmory.ui.components.toEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class BuildViewModel(
    private val repository: AlbionRepository,
    private val buildRepository: BuildRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(BuildUiState())
    val uiState: StateFlow<BuildUiState> = _uiState.asStateFlow()
    private val jobs = mutableMapOf<Any, Job>()
    private var loadedBuildId: Long? = null
    init {
        loadCategories(ItemKind.WEAPON)
    }

    // Helper
    private fun <T> load(
        key: Any,
        fallbackError: String,
        fetch: suspend () -> T,
        isCurrent: (BuildUiState) -> Boolean = { true },
        reduce: BuildUiState.(Load<T>) -> BuildUiState
    ) {
        jobs[key]?.cancel()
        _uiState.update { it.reduce(Load.Loading) }
        jobs[key] = viewModelScope.launch {
            val result: Load<T> = try {
                Load.Success(fetch())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Load.Error(e.message ?: fallbackError)
            }
            _uiState.update { if (isCurrent(it)) it.reduce(result) else it }
        }
    }
    private fun BuildUiState.withSlot(slot: EquipSlot, f: (SlotState) -> SlotState) =
        copy(slots = slots + (slot to f(this[slot])))
    private fun BuildUiState.withBrowser(kind: ItemKind, f: (BrowserState) -> BrowserState) =
        copy(browsers = browsers + (kind to f(browsers.getValue(kind))))

    // Browse
    fun loadCategories(kind: ItemKind, force: Boolean = false) {
        val current = _uiState.value.browsers.getValue(kind).categories
        if (!force && (current is Load.Success || current is Load.Loading)) return
        load(
            key = kind to "categories",
            fallbackError = "Could not load categories",
            fetch = { repository.categoriesFor(kind) }
        ) { r -> withBrowser(kind) { it.copy(categories = r) } }
    }
    fun resetFamily(kind: ItemKind) {
        jobs.remove(kind to "items")?.cancel()
        _uiState.update { s ->
            s.withBrowser(kind) {
                it.copy(categoryId = null, subcategoryId = null, items = Load.Idle)
            }
        }
    }
    fun selectFamily(kind: ItemKind, category: CategoryData, sub: SubcategoryData) {
        _uiState.update { s ->
            s.withBrowser(kind) { it.copy(categoryId = category.id, subcategoryId = sub.id) }
        }
        load(
            key = kind to "items",
            fallbackError = "Could not load items",
            fetch = { repository.itemsFor(kind, category, sub) },
            isCurrent = { it.browsers.getValue(kind).subcategoryId == sub.id }
        ) { r -> withBrowser(kind) { it.copy(items = r) } }
    }

    // Select
    fun select(slot: EquipSlot, item: ItemData) {
        if (slot == EquipSlot.MAIN_HAND && !item.canEquipOffHand()) {
            clearSlot(EquipSlot.OFF_HAND)
        }
        _uiState.update { it.withSlot(slot) { SlotState(item = item) } }
        val stillSelected = { s: BuildUiState -> s[slot].item?.id == item.id }
        if (slot.hasSpells) {
            load(
                key = slot to "spells",
                fallbackError = "Could not load abilities",
                fetch = { repository.spellsFor(slot.kind, item.id) },
                isCurrent = stillSelected
            ) { r -> withSlot(slot) { it.copy(spells = r) } }
        }
        load(
            key = slot to "stats",
            fallbackError = "Could not load stats",
            fetch = { repository.statsFor(slot.kind, item.id) },
            isCurrent = stillSelected
        ) { r -> withSlot(slot) { it.copy(stats = r) } }
    }

    private fun clearSlot(slot: EquipSlot) {
        jobs.remove(slot to "spells")?.cancel()
        jobs.remove(slot to "stats")?.cancel()
        _uiState.update { it.withSlot(slot) { SlotState() } }
    }

    // Database
    fun saveCurrentBuild() {
        _uiState.update { it.copy(saveBuild = Load.Loading) }
        viewModelScope.launch {
            try {
                val id = buildRepository.saveBuild(_uiState.value.toEntity())
                _uiState.update { it.copy(saveBuild = Load.Success(id)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(saveBuild = Load.Error(e.message ?: "Failed to save build")) }
            }
        }
    }

    fun loadSavedBuild(buildId: Long) {
        if (loadedBuildId == buildId) return
        loadedBuildId = buildId
        _uiState.update { it.copy(savedBuild = Load.Loading) }
        viewModelScope.launch {
            try {
                val build = buildRepository.getBuildById(buildId) ?: error("Build not found.")
                val ids = linkedMapOf(
                    EquipSlot.MAIN_HAND to build.firstHandId,
                    EquipSlot.OFF_HAND to build.secondHandId,
                    EquipSlot.HELMET to build.headId,
                    EquipSlot.CHEST to build.chestId,
                    EquipSlot.BOOTS to build.bootsId,
                    EquipSlot.CAPE to build.capeId,
                    EquipSlot.BAG to build.bagId,
                    EquipSlot.MOUNT to build.mountId
                )
                val items = coroutineScope {
                    ids.mapNotNull { (slot, id) ->
                        id?.let { async { slot to repository.itemById(slot.kind, it) } }
                    }.awaitAll()
                }
                items.forEach { (slot, item) -> select(slot, item) }
                _uiState.update { it.copy(savedBuild = Load.Success(Unit)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                loadedBuildId = null
                _uiState.update {
                    it.copy(savedBuild = Load.Error(e.message ?: "Could not load saved build."))
                }
            }
        }
    }

    class Factory(
        private val repository: AlbionRepository,
        private val buildRepository: BuildRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(BuildViewModel::class.java)) {
                return BuildViewModel(repository, buildRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel")
        }
    }
}