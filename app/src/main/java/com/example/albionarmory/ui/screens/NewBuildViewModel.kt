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

    val helmetSpellGroups: List<SpellGroupData> = emptyList(),
    val isLoadingHelmetSpells: Boolean = false,
    val helmetSpellsError: String? = null,

    val chestSpellGroups: List<SpellGroupData> = emptyList(),
    val isLoadingChestSpells: Boolean = false,
    val chestSpellsError: String? = null,

    val bootsSpellGroups: List<SpellGroupData> = emptyList(),
    val isLoadingBootsSpells: Boolean = false,
    val bootsSpellsError: String? = null,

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

    val capeSpellGroups: List<SpellGroupData> = emptyList(),
    val isLoadingCapeSpells: Boolean = false,
    val capeSpellsError: String? = null,

    val bagSpellGroups: List<SpellGroupData> = emptyList(),
    val isLoadingBagSpells: Boolean = false,
    val bagSpellsError: String? = null,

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
    private var helmetSpellJob: Job? = null
    private var chestSpellJob: Job? = null
    private var bootsSpellJob: Job? = null
    private var accessoryRequestJob: Job? = null
    private var accessoryStatsJob: Job? = null
    private var accessoryCategoriesJob: Job? = null
    private var capeSpellJob: Job? = null
    private var bagSpellJob: Job? = null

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
        val slot = armor.getEquipmentSlot() ?: return
        when (slot) {
            ArmorPieceSlot.HELMET -> helmetSpellJob?.cancel()
            ArmorPieceSlot.CHEST -> chestSpellJob?.cancel()
            ArmorPieceSlot.BOOTS -> bootsSpellJob?.cancel()
        }
        _uiState.update { current ->
            val updated = when (slot) {
                ArmorPieceSlot.HELMET -> current.copy(
                    selectedHelmet = armor,
                    helmetSpellGroups = emptyList(),
                    isLoadingHelmetSpells = true,
                    helmetSpellsError = null
                )
                ArmorPieceSlot.CHEST -> current.copy(
                    selectedChest = armor,
                    chestSpellGroups = emptyList(),
                    isLoadingChestSpells = true,
                    chestSpellsError = null
                )
                ArmorPieceSlot.BOOTS -> current.copy(
                    selectedBoots = armor,
                    bootsSpellGroups = emptyList(),
                    isLoadingBootsSpells = true,
                    bootsSpellsError = null
                )
            }
            updated.copy(
                selectedArmorId = armor.id,
                armorSpellGroups = emptyList(),
                isLoadingArmorSpells = true,
                armorSpellsError = null
            )
        }
        val requestJob = viewModelScope.launch {
            try {
                val spells = repository.getArmorSpells(armor.id)
                _uiState.update { current ->
                    when (slot) {
                        ArmorPieceSlot.HELMET -> {
                            if (current.selectedHelmet?.id != armor.id) {
                                current
                            } else {
                                current.copy(
                                    helmetSpellGroups = spells,
                                    isLoadingHelmetSpells = false,
                                    helmetSpellsError = null
                                )
                            }
                        }
                        ArmorPieceSlot.CHEST -> {
                            if (current.selectedChest?.id != armor.id) {
                                current
                            } else {
                                current.copy(
                                    chestSpellGroups = spells,
                                    isLoadingChestSpells = false,
                                    chestSpellsError = null
                                )
                            }
                        }
                        ArmorPieceSlot.BOOTS -> {
                            if (current.selectedBoots?.id != armor.id) {
                                current
                            } else {
                                current.copy(
                                    bootsSpellGroups = spells,
                                    isLoadingBootsSpells = false,
                                    bootsSpellsError = null
                                )
                            }
                        }
                    }.let { updated ->
                        if (updated.selectedArmorId == armor.id) {
                            updated.copy(
                                armorSpellGroups = spells,
                                isLoadingArmorSpells = false,
                                armorSpellsError = null
                            )
                        } else {
                            updated
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { current ->
                    when (slot) {
                        ArmorPieceSlot.HELMET -> {
                            if (current.selectedHelmet?.id != armor.id) current
                            else current.copy(
                                isLoadingHelmetSpells = false,
                                helmetSpellsError = e.message?: "Could not load helmet abilities"
                            )
                        }

                        ArmorPieceSlot.CHEST -> {
                            if (current.selectedChest?.id != armor.id) current
                            else current.copy(
                                isLoadingChestSpells = false,
                                chestSpellsError = e.message?: "Could not load chest abilities"
                            )
                        }

                        ArmorPieceSlot.BOOTS -> {
                            if (current.selectedBoots?.id != armor.id) current
                            else current.copy(
                                isLoadingBootsSpells = false,
                                bootsSpellsError = e.message?: "Could not load boots abilities"
                            )
                        }
                    }.let { updated ->
                        if (updated.selectedArmorId == armor.id) {
                            updated.copy(
                                isLoadingArmorSpells = false,
                                armorSpellsError = e.message?: "Could not load armor abilities"
                            )
                        } else {
                            updated
                        }
                    }
                }
            }
        }
        when (slot) {
            ArmorPieceSlot.HELMET -> helmetSpellJob = requestJob
            ArmorPieceSlot.CHEST -> chestSpellJob = requestJob
            ArmorPieceSlot.BOOTS -> bootsSpellJob = requestJob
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
        when (slot) {
            AccessoryPieceSlot.CAPE -> capeSpellJob?.cancel()
            AccessoryPieceSlot.BAG -> bagSpellJob?.cancel()
            AccessoryPieceSlot.MOUNT -> accessoryStatsJob?.cancel()
        }
        _uiState.update { current ->
            when (slot) {
                AccessoryPieceSlot.CAPE -> current.copy(
                    selectedCape = accessory,
                    selectedAccessoryId = accessory.id,
                    capeSpellGroups = emptyList(),
                    isLoadingCapeSpells = true,
                    capeSpellsError = null,
                    accessorySpellGroups = emptyList(),
                    isLoadingAccessorySpells = true,
                    accessorySpellsError = null
                )
                AccessoryPieceSlot.BAG -> current.copy(
                    selectedBag = accessory,
                    selectedAccessoryId = accessory.id,
                    bagSpellGroups = emptyList(),
                    isLoadingBagSpells = true,
                    bagSpellsError = null,
                    accessorySpellGroups = emptyList(),
                    isLoadingAccessorySpells = true,
                    accessorySpellsError = null
                )
                AccessoryPieceSlot.MOUNT -> current.copy(
                    selectedMount = accessory,
                    selectedAccessoryId = accessory.id,
                    accessoryStats = emptyList(),
                    isLoadingAccessoryStats = true,
                    accessoryStatsError = null
                )
            }
        }
        when (slot) {
            AccessoryPieceSlot.CAPE,
            AccessoryPieceSlot.BAG -> {
                val requestJob = viewModelScope.launch {
                    try {
                        val spells = repository.getAccessorySpells(accessory.id)
                        _uiState.update { current ->
                            when (slot) {
                                AccessoryPieceSlot.CAPE -> {
                                    if (current.selectedCape?.id != accessory.id) {
                                        current
                                    } else {
                                        current.copy(
                                            capeSpellGroups = spells,
                                            isLoadingCapeSpells = false,
                                            capeSpellsError = null
                                        )
                                    }
                                }
                                AccessoryPieceSlot.BAG -> {
                                    if (current.selectedBag?.id != accessory.id) {
                                        current
                                    } else {
                                        current.copy(
                                            bagSpellGroups = spells,
                                            isLoadingBagSpells = false,
                                            bagSpellsError = null
                                        )
                                    }
                                }
                                else -> current
                            }.let { updated ->
                                if (updated.selectedAccessoryId == accessory.id) {
                                    updated.copy(
                                        accessorySpellGroups = spells,
                                        isLoadingAccessorySpells = false,
                                        accessorySpellsError = null
                                    )
                                } else {
                                    updated
                                }
                            }
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        _uiState.update { current ->
                            when (slot) {
                                AccessoryPieceSlot.CAPE -> {
                                    if (current.selectedCape?.id != accessory.id) current
                                    else current.copy(
                                        isLoadingCapeSpells = false,
                                        capeSpellsError = e.message?: "Could not load cape spells"
                                    )
                                }
                                AccessoryPieceSlot.BAG -> {
                                    if (current.selectedBag?.id != accessory.id) current
                                    else current.copy(
                                        isLoadingBagSpells = false,
                                        bagSpellsError = e.message?: "Could not load bag spells"
                                    )
                                }
                                else -> current
                            }.let { updated ->
                                if (updated.selectedAccessoryId == accessory.id) {
                                    updated.copy(
                                        isLoadingAccessorySpells = false,
                                        accessorySpellsError = e.message?: "Could not load accessory spells"
                                    )
                                } else {
                                    updated
                                }
                            }
                        }
                    }
                }
                when (slot) {
                    AccessoryPieceSlot.CAPE -> capeSpellJob = requestJob
                    AccessoryPieceSlot.BAG -> bagSpellJob = requestJob
                    else -> Unit
                }
            }
            AccessoryPieceSlot.MOUNT -> {
                accessoryStatsJob = viewModelScope.launch {
                    try {
                        val stats = repository.getAccessoryStats(accessory.id)
                        if (_uiState.value.selectedMount?.id == accessory.id) {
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
                        if (_uiState.value.selectedMount?.id == accessory.id) {
                            _uiState.update {
                                it.copy(
                                    isLoadingAccessoryStats = false,
                                    accessoryStatsError = e.message?: "Could not load mount stats"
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