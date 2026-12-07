package com.example.albionarmory.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.albionarmory.data.local.entity.BuildEntity
import com.example.albionarmory.data.remote.AccessoryData
import com.example.albionarmory.data.remote.CategoryData
import com.example.albionarmory.data.remote.SubcategoryData
import com.example.albionarmory.data.remote.WeaponData
import com.example.albionarmory.data.remote.ArmorData
import com.example.albionarmory.data.remote.EquipmentBonus
import com.example.albionarmory.data.remote.EquipmentStat
import com.example.albionarmory.data.repository.AlbionRepository
import com.example.albionarmory.data.repository.BuildRepository
import com.example.albionarmory.ui.components.AccessoryPieceSlot
import com.example.albionarmory.ui.components.ArmorPieceSlot
import com.example.albionarmory.ui.components.WeaponPieceSlot
import com.example.albionarmory.ui.components.canEquipOffHand
import com.example.albionarmory.ui.components.getAccessorySlot
import com.example.albionarmory.ui.components.getEquipmentSlot
import com.example.albionarmory.ui.components.getWeaponSlot
import kotlinx.coroutines.Job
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
    private var weaponRequestJob: Job? = null
    private var weaponSpellJob: Job? = null
    private var weaponStatsJob: Job? = null
    private var offWeaponStatsJob: Job? = null
    private var armorRequestJob: Job? = null
    private var armorSpellJob: Job? = null
    private var helmetSpellJob: Job? = null
    private var chestSpellJob: Job? = null
    private var bootsSpellJob: Job? = null
    private var helmetStatsJob: Job? = null
    private var chestStatsJob: Job? = null
    private var bootsStatsJob: Job? = null
    private var accessoryRequestJob: Job? = null
    private var accessoryStatsJob: Job? = null
    private var accessoryCategoriesJob: Job? = null
    private var capeSpellJob: Job? = null
    private var bagSpellJob: Job? = null
    private var capeStatsJob: Job? = null
    private var bagStatsJob: Job? = null
    private var loadedBuildId: Long? = null
    init {
        loadCategories()
    }

    // WEAPON
    fun loadCategories() {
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
            } catch (e: CancellationException) {
                throw e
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

    fun resetWeaponFamilySelection() {
        weaponRequestJob?.cancel()

        _uiState.update {
            it.copy(
                selectedCategoryId = null,
                selectedSubcategoryId = null,
                weapons = emptyList(),
                isLoadingWeapons = false,
                weaponsError = null
            )
        }
    }

    fun selectFamily(
        category: CategoryData,
        subcategory: SubcategoryData
    ) {
        weaponRequestJob?.cancel()
        _uiState.update {
            it.copy(
                selectedCategoryId = category.id,
                selectedSubcategoryId = subcategory.id,
                weapons = emptyList(),
                isLoadingWeapons = true,
                weaponsError = null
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
            } catch (e: CancellationException) {
                throw e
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
        val slot = weapon.getWeaponSlot() ?: return
        when (slot) {
            WeaponPieceSlot.FIRST_HAND -> {
                weaponSpellJob?.cancel()
                _uiState.update {
                    it.copy(
                        selectedWeapon = weapon,
                        selectedWeaponId = weapon.id,
                        selectedOffWeapon = if (weapon.canEquipOffHand()) {
                            it.selectedOffWeapon
                        } else {
                            null
                        },
                        offWeaponStats = if (weapon.canEquipOffHand()) {
                            it.offWeaponStats
                        } else {
                            emptyList()
                        },
                        isLoadingOffWeaponStats = false,
                        offWeaponStatsError = null,
                        spellGroups = emptyList(),
                        isLoadingSpells = true,
                        spellsError = null
                    )
                }
                if (!weapon.canEquipOffHand()) {
                    offWeaponStatsJob?.cancel()
                }
                loadWeaponStats(weapon)
                weaponSpellJob = viewModelScope.launch {
                    try {
                        val spells = repository.getWeaponSpells(weapon.id)
                        if (_uiState.value.selectedWeapon?.id == weapon.id) {
                            _uiState.update {
                                it.copy(
                                    spellGroups = spells,
                                    isLoadingSpells = false,
                                    spellsError = null
                                )
                            }
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        if (_uiState.value.selectedWeapon?.id == weapon.id) {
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
            WeaponPieceSlot.OFF_HAND -> {
                _uiState.update {
                    it.copy(
                        selectedOffWeapon = weapon
                    )
                }
                loadWeaponStats(weapon)
            }
        }
    }

    private fun loadWeaponStats(weapon: WeaponData) {
        val slot = weapon.getWeaponSlot() ?: return
        when (slot) {
            WeaponPieceSlot.FIRST_HAND -> {
                weaponStatsJob?.cancel()
                _uiState.update {
                    it.copy(
                        weaponStats = emptyList(),
                        isLoadingWeaponStats = true,
                        weaponStatsError = null
                    )
                }
            }
            WeaponPieceSlot.OFF_HAND -> {
                offWeaponStatsJob?.cancel()
                _uiState.update {
                    it.copy(
                        offWeaponStats = emptyList(),
                        isLoadingOffWeaponStats = true,
                        offWeaponStatsError = null
                    )
                }
            }
        }
        updateCombinedBonuses()
        val requestJob = viewModelScope.launch {
            try {
                val stats = repository.getWeaponStats(weapon.id)
                _uiState.update { current ->
                    when (slot) {
                        WeaponPieceSlot.FIRST_HAND -> {
                            if (current.selectedWeapon?.id != weapon.id) {
                                current
                            } else {
                                current.copy(
                                    weaponStats = stats,
                                    isLoadingWeaponStats = false,
                                    weaponStatsError = null
                                )
                            }
                        }
                        WeaponPieceSlot.OFF_HAND -> {
                            if (current.selectedOffWeapon?.id != weapon.id) {
                                current
                            } else {
                                current.copy(
                                    offWeaponStats = stats,
                                    isLoadingOffWeaponStats = false,
                                    offWeaponStatsError = null
                                )
                            }
                        }
                    }
                }
                updateCombinedBonuses()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { current ->
                    when (slot) {
                        WeaponPieceSlot.FIRST_HAND -> {
                            if (current.selectedWeapon?.id != weapon.id) {
                                current
                            } else {
                                current.copy(
                                    isLoadingWeaponStats = false,
                                    weaponStatsError = e.message?: "Could not load weapon stats"
                                )
                            }
                        }
                        WeaponPieceSlot.OFF_HAND -> {
                            if (current.selectedOffWeapon?.id != weapon.id) {
                                current
                            } else {
                                current.copy(
                                    isLoadingOffWeaponStats = false,
                                    offWeaponStatsError = e.message?: "Could not load off-hand stats"
                                )
                            }
                        }
                    }
                }
            }
        }
        when (slot) {
            WeaponPieceSlot.FIRST_HAND -> weaponStatsJob = requestJob
            WeaponPieceSlot.OFF_HAND -> offWeaponStatsJob = requestJob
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

    fun resetArmorFamilySelection() {
        armorRequestJob?.cancel()

        _uiState.update {
            it.copy(
                selectedArmorCategoryId = null,
                selectedArmorSubcategoryId = null,
                armors = emptyList(),
                isLoadingArmors = false,
                armorsError = null,
                selectedArmorId = null,
                armorSpellGroups = emptyList(),
                isLoadingArmorSpells = false,
                armorSpellsError = null
            )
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
        loadArmorStats(armor)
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

    private fun loadArmorStats(armor: ArmorData) {
        val slot = armor.getEquipmentSlot() ?: return
        when (slot) {
            ArmorPieceSlot.HELMET -> helmetStatsJob?.cancel()
            ArmorPieceSlot.CHEST -> chestStatsJob?.cancel()
            ArmorPieceSlot.BOOTS -> bootsStatsJob?.cancel()
        }
        _uiState.update { current ->
            when (slot) {
                ArmorPieceSlot.HELMET -> current.copy(
                    helmetStats = emptyList(),
                    isLoadingHelmetStats = true,
                    helmetStatsError = null
                )
                ArmorPieceSlot.CHEST -> current.copy(
                    chestStats = emptyList(),
                    isLoadingChestStats = true,
                    chestStatsError = null
                )
                ArmorPieceSlot.BOOTS -> current.copy(
                    bootsStats = emptyList(),
                    isLoadingBootsStats = true,
                    bootsStatsError = null
                )
            }
        }
        updateCombinedBonuses()
        val requestJob = viewModelScope.launch {
            try {
                val stats = repository.getArmorStats(armor.id)
                _uiState.update { current ->
                    when (slot) {
                        ArmorPieceSlot.HELMET ->
                            if (current.selectedHelmet?.id != armor.id) current
                            else current.copy(
                                helmetStats = stats,
                                isLoadingHelmetStats = false,
                                helmetStatsError = null
                            )
                        ArmorPieceSlot.CHEST ->
                            if (current.selectedChest?.id != armor.id) current
                            else current.copy(
                                chestStats = stats,
                                isLoadingChestStats = false,
                                chestStatsError = null
                            )
                        ArmorPieceSlot.BOOTS ->
                            if (current.selectedBoots?.id != armor.id) current
                            else current.copy(
                                bootsStats = stats,
                                isLoadingBootsStats = false,
                                bootsStatsError = null
                            )
                    }
                }
                updateCombinedBonuses()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { current ->
                    when (slot) {
                        ArmorPieceSlot.HELMET ->
                            if (current.selectedHelmet?.id != armor.id) current
                            else current.copy(
                                isLoadingHelmetStats = false,
                                helmetStatsError = e.message ?: "Could not load helmet stats"
                            )
                        ArmorPieceSlot.CHEST ->
                            if (current.selectedChest?.id != armor.id) current
                            else current.copy(
                                isLoadingChestStats = false,
                                chestStatsError = e.message ?: "Could not load chest stats"
                            )
                        ArmorPieceSlot.BOOTS ->
                            if (current.selectedBoots?.id != armor.id) current
                            else current.copy(
                                isLoadingBootsStats = false,
                                bootsStatsError = e.message ?: "Could not load boots stats"
                            )
                    }
                }
            }
        }
        when (slot) {
            ArmorPieceSlot.HELMET -> helmetStatsJob = requestJob
            ArmorPieceSlot.CHEST -> chestStatsJob = requestJob
            ArmorPieceSlot.BOOTS -> bootsStatsJob = requestJob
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
        loadAccessoryEquipmentStats(accessory)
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

    private fun loadAccessoryEquipmentStats(accessory: AccessoryData) {
        val slot = accessory.getAccessorySlot() ?: return
        val job = when (slot) {
            AccessoryPieceSlot.CAPE -> capeStatsJob
            AccessoryPieceSlot.BAG -> bagStatsJob
            AccessoryPieceSlot.MOUNT -> return
        }
        job?.cancel()
        _uiState.update { current ->
            when (slot) {
                AccessoryPieceSlot.CAPE -> current.copy(
                    capeStats = emptyList(),
                    isLoadingCapeStats = true,
                    capeStatsError = null
                )
                AccessoryPieceSlot.BAG -> current.copy(
                    bagStats = emptyList(),
                    isLoadingBagStats = true,
                    bagStatsError = null
                )
                AccessoryPieceSlot.MOUNT -> current
            }
        }
        updateCombinedBonuses()
        val requestJob = viewModelScope.launch {
            try {
                val stats = repository.getAccessoryStats(accessory.id)
                _uiState.update { current ->
                    when (slot) {
                        AccessoryPieceSlot.CAPE ->
                            if (current.selectedCape?.id != accessory.id) current
                            else current.copy(
                                capeStats = stats,
                                isLoadingCapeStats = false,
                                capeStatsError = null
                            )
                        AccessoryPieceSlot.BAG ->
                            if (current.selectedBag?.id != accessory.id) current
                            else current.copy(
                                bagStats = stats,
                                isLoadingBagStats = false,
                                bagStatsError = null
                            )
                        AccessoryPieceSlot.MOUNT -> current
                    }
                }
                updateCombinedBonuses()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { current ->
                    when (slot) {
                        AccessoryPieceSlot.CAPE ->
                            if (current.selectedCape?.id != accessory.id) current
                            else current.copy(
                                isLoadingCapeStats = false,
                                capeStatsError = e.message ?: "Could not load cape stats"
                            )
                        AccessoryPieceSlot.BAG ->
                            if (current.selectedBag?.id != accessory.id) current
                            else current.copy(
                                isLoadingBagStats = false,
                                bagStatsError = e.message ?: "Could not load bag stats"
                            )
                        AccessoryPieceSlot.MOUNT -> current
                    }
                }
            }
        }
        when (slot) {
            AccessoryPieceSlot.CAPE -> capeStatsJob = requestJob
            AccessoryPieceSlot.BAG -> bagStatsJob = requestJob
            AccessoryPieceSlot.MOUNT -> Unit
        }
    }

    // EQUIPMENT
    object EquipmentStatCalculator {
        fun calculate(
            statLists: List<List<EquipmentStat>>
        ): List<EquipmentBonus> {
            val totals = mutableMapOf<Pair<String, String>, Double>()
            statLists.flatten().forEach { stat ->
                val parsed = parseStatValue(stat.value) ?: return@forEach
                val key = stat.name.trim() to parsed.second
                totals[key] = (totals[key] ?: 0.0) + parsed.first
            }
            return totals.map { (key, value) ->
                EquipmentBonus(
                    name = key.first,
                    value = value,
                    unit = key.second
                )
            }.sortedBy { it.name }
        }
        private fun parseStatValue(value: String): Pair<Double, String>? {
            val normalized = value.trim().replace(",", "")
            val number = Regex("""[-+]?\d*\.?\d+""")
                .find(normalized)
                ?.value
                ?.toDoubleOrNull()
                ?: return null
            val unit = normalized
                .replaceFirst(Regex("""[-+]?\d*\.?\d+"""), "")
                .trim()
            return number to unit
        }
    }

    private fun updateCombinedBonuses() {
        val state = _uiState.value
        val statLists: List<List<EquipmentStat>> = listOf(
            state.weaponStats
                .filter { it.enchantment == 0 }
                .flatMap { group ->
                    group.stats
                        .filter {
                            it.quality.equals("Normal", ignoreCase = true) &&
                                    it.enchantment == 0
                        }
                        .flatMap { it.stats }
                },
            state.offWeaponStats
                .filter { it.enchantment == 0 }
                .flatMap { group ->
                    group.stats
                        .filter {
                            it.quality.equals("Normal", ignoreCase = true) &&
                                    it.enchantment == 0
                        }
                        .flatMap { it.stats }
                },
            state.helmetStats
                .filter { it.enchantment == 0 }
                .flatMap { group ->
                    group.stats
                        .filter {
                            it.quality.equals("Normal", ignoreCase = true) &&
                                    it.enchantment == 0
                        }
                        .flatMap { it.stats }
                },
            state.chestStats
                .filter { it.enchantment == 0 }
                .flatMap { group ->
                    group.stats
                        .filter {
                            it.quality.equals("Normal", ignoreCase = true) &&
                                    it.enchantment == 0
                        }
                        .flatMap { it.stats }
                },
            state.bootsStats
                .filter { it.enchantment == 0 }
                .flatMap { group ->
                    group.stats
                        .filter {
                            it.quality.equals("Normal", ignoreCase = true) &&
                                    it.enchantment == 0
                        }
                        .flatMap { it.stats }
                },
            state.capeStats
                .filter { it.enchantment == 0 }
                .flatMap { group ->
                    group.stats
                        .filter {
                            it.quality.equals("Normal", ignoreCase = true) &&
                                    it.enchantment == 0
                        }
                        .flatMap { it.stats }
                },
            state.bagStats
                .filter { it.enchantment == 0 }
                .flatMap { group ->
                    group.stats
                        .filter {
                            it.quality.equals("Normal", ignoreCase = true) &&
                                    it.enchantment == 0
                        }
                        .flatMap { it.stats }
                }
        )
        val bonuses = EquipmentStatCalculator.calculate(statLists)
        _uiState.update {
            it.copy(combinedBonuses = bonuses)
        }
    }

    // DATABASE
    fun saveCurrentBuild() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSavingBuild = true,
                    saveBuildError = null,
                    savedBuildId = null
                )
            }
            try {
                val state = _uiState.value
                val build = BuildEntity(
                    firstHand = state.selectedWeapon?.name,
                    firstHandId = state.selectedWeapon?.id,
                    firstHandIcon = state.selectedWeapon?.icon,
                    secondHand = state.selectedOffWeapon?.name,
                    secondHandId = state.selectedOffWeapon?.id,
                    secondHandIcon = state.selectedOffWeapon?.icon,
                    head = state.selectedHelmet?.name,
                    headId = state.selectedHelmet?.id,
                    headIcon = state.selectedHelmet?.icon,
                    chest = state.selectedChest?.name,
                    chestId = state.selectedChest?.id,
                    chestIcon = state.selectedChest?.icon,
                    boots = state.selectedBoots?.name,
                    bootsId = state.selectedBoots?.id,
                    bootsIcon = state.selectedBoots?.icon,
                    cape = state.selectedCape?.name,
                    capeId = state.selectedCape?.id,
                    capeIcon = state.selectedCape?.icon,
                    bag = state.selectedBag?.name,
                    bagId = state.selectedBag?.id,
                    bagIcon = state.selectedBag?.icon,
                    mount = state.selectedMount?.name,
                    mountId = state.selectedMount?.id,
                    mountIcon = state.selectedMount?.icon
                )
                val buildId = buildRepository.saveBuild(build)
                _uiState.update {
                    it.copy(
                        isSavingBuild = false,
                        savedBuildId = buildId,
                        saveBuildError = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSavingBuild = false,
                        saveBuildError = e.message ?: "Failed to save build"
                    )
                }
            }
        }
    }

    fun loadSavedBuild(buildId: Long) {
        if (loadedBuildId == buildId) return
        loadedBuildId = buildId
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingSavedBuild = true,
                    savedBuildError = null
                )
            }
            try {
                val build = buildRepository.getBuildById(buildId)
                if (loadedBuildId == null) {
                    _uiState.update {
                        it.copy(
                            isLoadingSavedBuild = false,
                            savedBuildError = "Build not found."
                        )
                    }
                    return@launch
                }
                val weapon = build?.firstHandId?.let { repository.getWeaponById(it) }
                val offWeapon = build?.secondHandId?.let { repository.getWeaponById(it) }
                val helmet = build?.headId?.let { repository.getArmorById(it) }
                val chest = build?.chestId?.let { repository.getArmorById(it) }
                val boots = build?.bootsId?.let { repository.getArmorById(it) }
                val cape = build?.capeId?.let { repository.getAccessoryById(it) }
                val bag = build?.bagId?.let { repository.getAccessoryById(it) }
                val mount = build?.mountId?.let { repository.getAccessoryById(it) }
                _uiState.update {
                    it.copy(
                        weapons = listOfNotNull(weapon, offWeapon),
                        armors = listOfNotNull(helmet, chest, boots),
                        accessories = listOfNotNull(cape, bag, mount)
                    )
                }
                weapon?.let { selectWeapon(it) }
                offWeapon?.let { selectWeapon(it) }
                helmet?.let { selectArmor(it) }
                chest?.let { selectArmor(it) }
                boots?.let { selectArmor(it) }
                cape?.let { selectAccessory(it) }
                bag?.let { selectAccessory(it) }
                mount?.let { selectAccessory(it) }
                _uiState.update {
                    it.copy(isLoadingSavedBuild = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingSavedBuild = false,
                        savedBuildError = e.message ?: "Could not load saved build."
                    )
                }
            }
        }
    }

    class Factory(
        private val repository: AlbionRepository,
        private val buildRepository: BuildRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {
            if (modelClass.isAssignableFrom(BuildViewModel::class.java)) {
                return BuildViewModel(
                    repository = repository,
                    buildRepository = buildRepository
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel")
        }
    }
}
