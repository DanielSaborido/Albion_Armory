package com.example.albionarmory.ui.components

import com.example.albionarmory.data.remote.EquipmentBonus
import com.example.albionarmory.data.remote.EquipmentStat

object EquipmentStatCalculator {
    fun calculate(statLists: List<List<EquipmentStat>>): List<EquipmentBonus> {
        val totals = mutableMapOf<Pair<String, String>, Double>()
        statLists.flatten().forEach { stat ->
            val parsed = parseStatValue(stat.value) ?: return@forEach
            val key = stat.name.trim() to parsed.second
            totals[key] = (totals[key] ?: 0.0) + parsed.first
        }
        return totals.map { (key, value) ->
            EquipmentBonus(name = key.first, value = value, unit = key.second)
        }.sortedBy { it.name }
    }

    private fun parseStatValue(value: String): Pair<Double, String>? {
        val normalized = value.trim().replace(",", "")
        val number = Regex("""[-+]?\d*\.?\d+""").find(normalized)?.value?.toDoubleOrNull()
            ?: return null
        val unit = normalized.replaceFirst(Regex("""[-+]?\d*\.?\d+"""), "").trim()
        return number to unit
    }
}