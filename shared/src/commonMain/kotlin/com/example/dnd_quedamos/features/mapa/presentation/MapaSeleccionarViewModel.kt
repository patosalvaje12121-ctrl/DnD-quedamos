package com.example.dnd_quedamos.features.mapa.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dnd_quedamos.features.evento.domain.model.DataEvento
import com.example.dnd_quedamos.features.evento.presentation.CamposEvento
import com.example.dnd_quedamos.features.mapa.domain.usecase.ManagerMapaUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.maplibre.compose.location.LocationPuck
import org.maplibre.compose.location.LocationState
import org.maplibre.spatialk.geojson.Position

data class MapaSelUiState(
    val ubicacionSeleccionada: Position? = null,
    val usuarioActualId: Int? = null,
    val mensajeFeedback: String? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val posicion: Position? = null
)

class MapaSeleccionarViewModel(
    private val managerMapaUseCase: ManagerMapaUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapaSelUiState())
    val uiState: StateFlow<MapaSelUiState> = _uiState.asStateFlow()

    fun iniciar(inicial: Position?) {
        _uiState.value = MapaSelUiState(ubicacionSeleccionada = inicial)
    }

    fun seleccionarUbicacion(posicion: Position) {
        _uiState.update { it.copy(ubicacionSeleccionada = posicion) }
    }

    fun limpiarUbicacion() {
        _uiState.update { it.copy(ubicacionSeleccionada = null) }
    }
}