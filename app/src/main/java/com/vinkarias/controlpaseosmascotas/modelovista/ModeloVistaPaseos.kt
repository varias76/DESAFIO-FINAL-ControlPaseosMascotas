package com.vinkarias.controlpaseosmascotas.modelovista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vinkarias.controlpaseosmascotas.datos.EntidadPaseoMascota
import com.vinkarias.controlpaseosmascotas.repositorio.RepositorioPaseosMascotas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Date

class ModeloVistaPaseos(private val repositorio: RepositorioPaseosMascotas) : ViewModel() { // [cite: 153]

    // Estados para la interfaz que contienen la lista de paseos [cite: 154]
    private val _paseos = MutableStateFlow<List<EntidadPaseoMascota>>(emptyList()) // [cite: 155]
    val paseos: StateFlow<List<EntidadPaseoMascota>> = _paseos.asStateFlow() // [cite: 156]

    // Estados del formulario para un nuevo paseo
    private val _nombreMascota = MutableStateFlow("") // [cite: 158]
    val nombreMascota: StateFlow<String> = _nombreMascota.asStateFlow() // [cite: 159]

    private val _tipoMascota = MutableStateFlow("")
    val tipoMascota: StateFlow<String> = _tipoMascota.asStateFlow()

    private val _nombreCliente = MutableStateFlow("")
    val nombreCliente: StateFlow<String> = _nombreCliente.asStateFlow()

    private val _duracionHoras = MutableStateFlow("")
    val duracionHoras: StateFlow<String> = _duracionHoras.asStateFlow()

    private val _tarifaPorHora = MutableStateFlow("")
    val tarifaPorHora: StateFlow<String> = _tarifaPorHora.asStateFlow()

    private val _notas = MutableStateFlow("")
    val notas: StateFlow<String> = _notas.asStateFlow()

    private val _fechaPaseo = MutableStateFlow(Date()) // Por defecto, la fecha actual
    val fechaPaseo: StateFlow<Date> = _fechaPaseo.asStateFlow()

    // Estado para el total ganado
    private val _totalGanado = MutableStateFlow<Double?>(null) // [cite: 340]
    val totalGanado: StateFlow<Double?> = _totalGanado.asStateFlow() // [cite: 221]


    // Bloque de inicialización del ViewModel
    init {
        viewModelScope.launch { //
            // Recolecta todos los paseos de la base de datos automáticamente
            repositorio.obtenerTodosLosPaseos().collectLatest { listaPaseos -> // [cite: 296]
                _paseos.value = listaPaseos // [cite: 297]
            }
        }
        viewModelScope.launch {
            // Recolecta el total ganado de la base de datos automáticamente
            repositorio.obtenerTotalGanado().collectLatest { total -> // [cite: 339]
                _totalGanado.value = total ?: 0.0 // [cite: 340]
            }
        }
    }

    // --- Funciones para actualizar estados del formulario ---
    fun actualizarNombreMascota(nombre: String) {
        _nombreMascota.value = nombre // [cite: 161, 162]
    }

    fun actualizarTipoMascota(tipo: String) {
        _tipoMascota.value = tipo
    }

    fun actualizarNombreCliente(nombre: String) {
        _nombreCliente.value = nombre
    }

    fun actualizarDuracionHoras(duracion: String) {
        _duracionHoras.value = duracion
    }

    fun actualizarTarifaPorHora(tarifa: String) {
        _tarifaPorHora.value = tarifa
    }

    fun actualizarNotas(notas: String) {
        _notas.value = notas
    }

    fun actualizarFechaPaseo(fecha: Date) {
        _fechaPaseo.value = fecha
    }

    // --- Lógica de Negocio ---
    fun calcularMontoTotal(): Double { // [cite: 164, 233]
        val horas = _duracionHoras.value.toDoubleOrNull() ?: 0.0 // [cite: 166, 186, 338]
        val tarifa = _tarifaPorHora.value.toDoubleOrNull() ?: 0.0 // [cite: 167, 235]
        return horas * tarifa // [cite: 168, 236]
    }

    fun formularioEsValido(): Boolean { // [cite: 180, 261]
        return _nombreMascota.value.isNotBlank() && // [cite: 181, 262]
                _nombreCliente.value.isNotBlank() && // [cite: 182, 263]
                _duracionHoras.value.toDoubleOrNull() != null && // [cite: 183, 264]
                _tarifaPorHora.value.toDoubleOrNull() != null // [cite: 265]
    }

    fun agregarPaseo() { // [cite: 279]
        // Solo agrega si el formulario es válido
        if (!formularioEsValido()) return

        viewModelScope.launch { //
            val nuevoPaseo = EntidadPaseoMascota(
                nombreMascota = _nombreMascota.value,
                tipoMascota = _tipoMascota.value,
                nombreCliente = _nombreCliente.value,
                duracionHoras = _duracionHoras.value.toDoubleOrNull() ?: 0.0,
                tarifaPorHora = _tarifaPorHora.value.toDoubleOrNull() ?: 0.0,
                montoTotal = calcularMontoTotal(),
                estaPagado = false, // Por defecto, no pagado
                fecha = _fechaPaseo.value,
                notas = _notas.value
            )
            repositorio.agregarPaseo(nuevoPaseo) // [cite: 282]
            limpiarFormulario() // [cite: 283]
        }
    }

    fun cambiarEstadoPago(paseo: EntidadPaseoMascota) { // [cite: 250]
        viewModelScope.launch { // [cite: 251]
            val paseoActualizado = paseo.copy(estaPagado = !paseo.estaPagado) // [cite: 252, 256, 257]
            repositorio.actualizarPaseo(paseoActualizado) // [cite: 253]
        }
    }

    fun limpiarFormulario() {
        _nombreMascota.value = ""
        _tipoMascota.value = ""
        _nombreCliente.value = ""
        _duracionHoras.value = ""
        _tarifaPorHora.value = ""
        _notas.value = ""
        _fechaPaseo.value = Date()
    }
}