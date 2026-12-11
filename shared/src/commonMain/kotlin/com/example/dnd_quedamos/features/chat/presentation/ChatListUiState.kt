package com.example.dnd_quedamos.features.chat.presentation

import com.example.dnd_quedamos.features.chat.domain.model.DataChat

sealed interface ChatListUiState {
    data object Cargando : ChatListUiState
    data class Listo(val chats: List<DataChat>, val currentUserID : Int) : ChatListUiState
    data class Error(val mensaje: String) : ChatListUiState
}
