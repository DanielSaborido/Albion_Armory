package com.example.albionarmory.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.albionarmory.data.remote.AccessoryData
import com.example.albionarmory.data.remote.AccessoryStatsData
import com.example.albionarmory.data.remote.CategoryData
import com.example.albionarmory.data.remote.SubcategoryData
import com.example.albionarmory.data.remote.WeaponData
import com.example.albionarmory.data.remote.ArmorData
import com.example.albionarmory.data.remote.SpellGroupData
import com.example.albionarmory.data.repository.AlbionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

data class NewBuildUiState(
    // CATEGORIES
    val categories: List<CategoryData> = emptyList(),
    val isLoadingCategories: Boolean = true,
    val categoriesError: String? = null,

    val armorCategories: List<CategoryData> = emptyList(),
    val isLoadingArmorCategories: Boolean = false,
    val armorCategoriesError: String? = null,

    val accessoryCategories: List<CategoryData> = emptyList(),
    val isLoadingAccessoryCategories: Boolean = false,
    val accessoryCategoriesError: String? = null,

    // WEAPON
    val selectedCategoryId: Int? = null,
    val selectedSubcategoryId: Int? = null,

    val weapons: List<WeaponData> = emptyList(),
    val isLoadingWeapons: Boolean = false,
    val weaponsError: String? = null,

    val selectedWeaponId: Int? = null,

    val spellGroups: List<SpellGroupData> = emptyList(),
    val isLoadingSpells: Boolean = false,
    val spellsError: String? = null,

    // ARMOR
    val selectedArmorCategoryId: Int? = null,
    val selectedArmorSubcategoryId: Int? = null,

    val armors: List<ArmorData> = emptyList(),
    val isLoadingArmors: Boolean = false,
    val armorsError: String? = null,

    val selectedArmorId: Int? = null,

    val selectedHelmet: ArmorData? = null,
    val selectedChest: ArmorData? = null,
    val selectedBoots: ArmorData? = null,

    val armorSpellGroups: List<SpellGroupData> = emptyList(),
    val isLoadingArmorSpells: Boolean = false,
    val armorSpellsError: String? = null,

    // ACCESSORY
    val selectedAccessoryCategoryId: Int? = null,
    val selectedAccessorySubcategoryId: Int? = null,

    val accessories: List<AccessoryData> = emptyList(),
    val isLoadingAccessories: Boolean = false,
    val accessoriesError: String? = null,

    val selectedCape: AccessoryData? = null,
    val selectedBag: AccessoryData? = null,
    val selectedMount: AccessoryData? = null,

    val selectedAccessoryId: Int? = null,

    val accessorySpellGroups: List<SpellGroupData> = emptyList(),
    val isLoadingAccessorySpells: Boolean = false,
    val accessorySpellsError: String? = null,

    val accessoryStats: List<AccessoryStatsData> = emptyList(),
    val isLoadingAccessoryStats: Boolean = false,
    val accessoryStatsError: String? = null
)


class NewBuildViewModel(
    private val repository: AlbionRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(NewBuildUiState())
    val uiState: StateFlow<NewBuildUiState> =
        _uiState.asStateFlow()
    private var weaponRequestJob: Job? = null
    private var weaponSpellJob: Job? = null
    private var armorRequestJob: Job? = null
    private var armorSpellJob: Job? = null
    private var accessoryRequestJob: Job? = null
    private var accessorySpellsJob: Job? = null
    private var accessoryStatsJob: Job? = null
    private var accessoryCategoriesJob: Job? = null

    init {
        loadCategories()
    }

    // WEAPON
    private fun loadCategories() {
        viewModelScope.launch {
            try {
                val categories = repository.getWeaponCategories()

                _uiState.update {
                    it.copy(
                        categories = categories,
                        isLoadingCategories = false,
                        categoriesError = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingCategories = false,
                        categoriesError = e.message?: "Could not load weapon categories"
                    )
                }
            }
        }
    }
    fun retryCategories() {
        _uiState.update {
            it.copy(
                isLoadingCategories = true,
                categoriesError = null
            )
        }
        loadCategories()
    }

    fun selectFamily(
        category: CategoryData,
        subcategory: SubcategoryData
    ) {
        weaponRequestJob?.cancel()
        weaponSpellJob?.cancel()
        _uiState.update {
            it.copy(
                selectedCategoryId = category.id,
                selectedSubcategoryId = subcategory.id,
                weapons = emptyList(),
                isLoadingWeapons = true,
                weaponsError = null,
                selectedWeaponId = null,
                spellGroups = emptyList(),
                isLoadingSpells = false,
                spellsError = null
            )
        }
        weaponRequestJob = viewModelScope.launch {
            try {
                val weapons = repository.getT4Weapons(subcategory.id)
                if (_uiState.value.selectedSubcategoryId == subcategory.id) {
                    _uiState.update {
                        it.copy(
                            weapons = weapons,
                            isLoadingWeapons = false,
                            weaponsError = null
                        )
                    }
                }
            } catch (e: Exception) {
                if (_uiState.value.selectedSubcategoryId == subcategory.id) {
                    _uiState.update {
                        it.copy(
                            isLoadingWeapons = false,
                            weaponsError = e.message?: "Could not load weapons"
                        )
                    }
                }
            }
        }
    }

    fun selectWeapon(weapon: WeaponData) {
        weaponSpellJob?.cancel()
        _uiState.update {
            it.copy(
                selectedWeaponId = weapon.id,
                spellGroups = emptyList(),
                isLoadingSpells = true,
                spellsError = null
            )
        }
        weaponSpellJob = viewModelScope.launch {
            try {
                val spells = repository.getWeaponSpells(weapon.id)
                if (_uiState.value.selectedWeaponId == weapon.id) {
                    _uiState.update {
                        it.copy(
                            spellGroups = spells,
                            isLoadingSpells = false,
                            spellsError = null
                        )
                    }
                }
            } catch (e: Exception) {
                if (_uiState.value.selectedWeaponId == weapon.id) {
                    _uiState.update {
                        it.copy(
                            isLoadingSpells = false,
                            spellsError = e.message?: "Could not load weapon abilities"
                        )
                    }
                }
            }
        }
    }

    // ARMOR
    fun loadArmorCategories() {
        val currentState = _uiState.value
        if (
            currentState.armorCategories.isNotEmpty() ||
            currentState.isLoadingArmorCategories
        ) {
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingArmorCategories = true,
                    armorCategoriesError = null
                )
            }
            try {
                val categories = repository.getArmorCategories()
                _uiState.update {
                    it.copy(
                        armorCategories = categories,
                        isLoadingArmorCategories = false,
                        armorCategoriesError = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingArmorCategories = false,
                        armorCategoriesError = e.message?: "Could not load armor categories"
                    )
                }
            }
        }
    }

    fun retryArmorCategories() {
        _uiState.update {
            it.copy(
                isLoadingArmorCategories = true,
                armorCategoriesError = null
            )
        }
        viewModelScope.launch {
            try {
                val categories = repository.getArmorCategories()
                _uiState.update {
                    it.copy(
                        armorCategories = categories,
                        isLoadingArmorCategories = false,
                        armorCategoriesError = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingArmorCategories = false,
                        armorCategoriesError = e.message?: "Could not load armor categories"
                    )
                }
            }
        }
    }

    fun selectArmorFamily(
        category: CategoryData,
        subcategory: SubcategoryData
    ) {
        armorRequestJob?.cancel()
        armorSpellJob?.cancel()
        _uiState.update {
            it.copy(
                selectedArmorCategoryId = category.id,
                selectedArmorSubcategoryId = subcategory.id,
                armors = emptyList(),
                isLoadingArmors = true,
                armorsError = null,
                selectedArmorId = null,
                armorSpellGroups = emptyList(),
                isLoadingArmorSpells = false,
                armorSpellsError = null
            )
        }
        armorRequestJob = viewModelScope.launch {
            try {
                val armors = repository.getT4Armors(subcategory.id)
                if (
                    _uiState.value.selectedArmorSubcategoryId == subcategory.id
                ) {
                    _uiState.update {
                        it.copy(
                            armors = armors,
                            isLoadingArmors = false,
                            armorsError = null
                        )
                    }
                }
            } catch (e: Exception) {
                if (
                    _uiState.value.selectedArmorSubcategoryId == subcategory.id
                ) {
                    _uiState.update {
                        it.copy(
                            isLoadingArmors = false,
                            armorsError = e.message?: "Could not load armors"
                        )
                    }
                }
            }
        }
    }

    fun selectArmor(armor: ArmorData) {
        val equipmentSlot = armor.getEquipmentSlot()
        if (equipmentSlot == null) return
        armorSpellJob?.cancel()

        _uiState.update { currentState ->
            when (equipmentSlot) {
                ArmorPieceSlot.HELMET -> {
                    currentState.copy(
                        selectedHelmet = armor,
                        selectedArmorId = armor.id,
                        armorSpellGroups = emptyList(),
                        isLoadingArmorSpells = true,
                        armorSpellsError = null
                    )
                }
                ArmorPieceSlot.CHEST -> {
                    currentState.copy(
                        selectedChest = armor,
                        selectedArmorId = armor.id,
                        armorSpellGroups = emptyList(),
                        isLoadingArmorSpells = true,
                        armorSpellsError = null
                    )
                }
                ArmorPieceSlot.BOOTS -> {
                    currentState.copy(
                        selectedBoots = armor,
                        selectedArmorId = armor.id,
                        armorSpellGroups = emptyList(),
                        isLoadingArmorSpells = true,
                        armorSpellsError = null
                    )
                }
            }
        }

        armorSpellJob = viewModelScope.launch {
            try {
                val spells = repository.getArmorSpells(armor.id)
                if (_uiState.value.selectedArmorId == armor.id) {
                    _uiState.update {
                        it.copy(
                            armorSpellGroups = spells,
                            isLoadingArmorSpells = false,
                            armorSpellsError = null
                        )
                    }
                }
            } catch (e: Exception) {
                if (_uiState.value.selectedArmorId == armor.id) {
                    _uiState.update {
                        it.copy(
                            isLoadingArmorSpells = false,
                            armorSpellsError = e.message?: "Could not load armor abilities"
                        )
                    }
                }
            }
        }
    }

    // ACCESSORY
    fun loadAccessoryCategories() {
        val currentState = _uiState.value
        if (
            currentState.accessoryCategories.isNotEmpty() ||
            currentState.isLoadingAccessoryCategories
        ) {
            return
        }
        accessoryCategoriesJob?.cancel()
        _uiState.update {
            it.copy(
                isLoadingAccessoryCategories = true,
                accessoryCategoriesError = null
            )
        }
        accessoryCategoriesJob = viewModelScope.launch {
            try {
                val categories = repository.getAccessoryCategories()
                _uiState.update {
                    it.copy(
                        accessoryCategories = categories,
                        isLoadingAccessoryCategories = false,
                        accessoryCategoriesError = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingAccessoryCategories = false,
                        accessoryCategoriesError = e.message?: "Could not load accessory categories"
                    )
                }
            }
        }
    }

    fun retryAccessoryCategories() {
        accessoryCategoriesJob?.cancel()
        _uiState.update {
            it.copy(
                isLoadingAccessoryCategories = true,
                accessoryCategoriesError = null
            )
        }
        accessoryCategoriesJob = viewModelScope.launch {
            try {
                val categories = repository.getAccessoryCategories()
                _uiState.update {
                    it.copy(
                        accessoryCategories = categories,
                        isLoadingAccessoryCategories = false,
                        accessoryCategoriesError = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingAccessoryCategories = false,
                        accessoryCategoriesError = e.message?: "Could not load accessory categories"
                    )
                }
            }
        }
    }

    fun selectAccessoryFamily(
        category: CategoryData,
        subcategory: SubcategoryData
    ) {
        accessoryRequestJob?.cancel()
        val isMount = category.name.equals("Mount", ignoreCase = true)
        _uiState.update {
            it.copy(
                selectedAccessoryCategoryId = category.id,
                selectedAccessorySubcategoryId = subcategory.id,
                accessories = emptyList(),
                isLoadingAccessories = true,
                accessoriesError = null,
                selectedAccessoryId = null,
                accessorySpellGroups = emptyList(),
                isLoadingAccessorySpells = false,
                accessorySpellsError = null,
                accessoryStats = emptyList(),
                isLoadingAccessoryStats = false,
                accessoryStatsError = null
            )
        }
        accessoryRequestJob = viewModelScope.launch {
            try {
                val accessories = repository.getAccessories(
                    subcategoryId = subcategory.id,
                    tier = if (isMount) null else 4
                )
                if (
                    _uiState.value.selectedAccessoryCategoryId == category.id &&
                    _uiState.value.selectedAccessorySubcategoryId == subcategory.id
                ) {
                    _uiState.update {
                        it.copy(
                            accessories = accessories,
                            isLoadingAccessories = false,
                            accessoriesError = null
                        )
                    }
                }
            } catch (e: Exception) {
                if (
                    _uiState.value.selectedAccessoryCategoryId == category.id &&
                    _uiState.value.selectedAccessorySubcategoryId == subcategory.id
                ) {
                    _uiState.update {
                        it.copy(
                            isLoadingAccessories = false,
                            accessoriesError = e.message?: "Could not load accessories"
                        )
                    }
                }
            }
        }
    }

    fun selectAccessory(accessory: AccessoryData) {
        val slot = accessory.getAccessorySlot() ?: return
        accessorySpellsJob?.cancel()
        accessoryStatsJob?.cancel()
        _uiState.update { currentState ->
            val updatedState = when (slot) {
                AccessoryPieceSlot.CAPE -> currentState.copy(
                    selectedCape = accessory
                )
                AccessoryPieceSlot.BAG -> currentState.copy(
                    selectedBag = accessory
                )
                AccessoryPieceSlot.MOUNT -> currentState.copy(
                    selectedMount = accessory
                )
            }
            updatedState.copy(
                selectedAccessoryId = accessory.id,

                accessorySpellGroups = emptyList(),
                isLoadingAccessorySpells =
                    slot == AccessoryPieceSlot.CAPE ||
                            slot == AccessoryPieceSlot.BAG,
                accessorySpellsError = null,
                accessoryStats = emptyList(),
                isLoadingAccessoryStats =
                    slot == AccessoryPieceSlot.MOUNT,
                accessoryStatsError = null
            )
        }
        when (slot) {
            AccessoryPieceSlot.CAPE,
            AccessoryPieceSlot.BAG -> {
                accessorySpellsJob = viewModelScope.launch {
                    try {
                        val spells =
                            repository.getAccessorySpells(accessory.id)

                        if (_uiState.value.selectedAccessoryId == accessory.id) {
                            _uiState.update {
                                it.copy(
                                    accessorySpellGroups = spells,
                                    isLoadingAccessorySpells = false,
                                    accessorySpellsError = null
                                )
                            }
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        if (_uiState.value.selectedAccessoryId == accessory.id) {
                            _uiState.update {
                                it.copy(
                                    isLoadingAccessorySpells = false,
                                    accessorySpellsError =
                                        e.message ?: "Could not load accessory spells"
                                )
                            }
                        }
                    }
                }
            }
            AccessoryPieceSlot.MOUNT -> {
                accessoryStatsJob = viewModelScope.launch {
                    try {
                        val stats =
                            repository.getAccessoryStats(accessory.id)
                        if (_uiState.value.selectedAccessoryId == accessory.id) {
                            _uiState.update {
                                it.copy(
                                    accessoryStats = stats,
                                    isLoadingAccessoryStats = false,
                                    accessoryStatsError = null
                                )
                            }
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        if (_uiState.value.selectedAccessoryId == accessory.id) {
                            _uiState.update {
                                it.copy(
                                    isLoadingAccessoryStats = false,
                                    accessoryStatsError =
                                        e.message ?: "Could not load mount stats"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    class Factory(
        private val repository: AlbionRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {
            if (modelClass.isAssignableFrom(NewBuildViewModel::class.java)) {
                return NewBuildViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel")
        }
    }
}