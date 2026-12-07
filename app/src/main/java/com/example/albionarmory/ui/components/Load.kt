package com.example.albionarmory.ui.components

sealed interface Load<out T> {
    data object Idle : Load<Nothing>
    data object Loading : Load<Nothing>
    data class Success<T>(val data: T) : Load<T>
    data class Error(val message: String) : Load<Nothing>
}

val <T> Load<T>.dataOrNull: T? get() = (this as? Load.Success)?.data