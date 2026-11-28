package com.example.albionarmory.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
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

data class NewBuildUiState(
    // CATEGORIES
    val categories: List<CategoryData> = emptyList(),
    val isLoadingCategories: Boolean = true,
    val categoriesError: String? = null,

    val armorCategories: List<CategoryData> = emptyList(),
    val isLoadingArmorCategories: Boolean = false,
    val armorCategoriesError: String? = null,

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
    val armorSpellsError: String? = null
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