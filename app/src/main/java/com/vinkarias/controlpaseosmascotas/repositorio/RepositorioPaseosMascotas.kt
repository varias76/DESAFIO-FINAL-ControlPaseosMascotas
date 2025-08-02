package com.vinkarias.controlpaseosmascotas.repositorio


import com.vinkarias.controlpaseosmascotas.datos.AccesoDatosPaseos
import com.vinkarias.controlpaseosmascotas.datos.EntidadPaseoMascota
import kotlinx.coroutines.flow.Flow

class RepositorioPaseosMascotas(private val accesoDatosPaseos: AccesoDatosPaseos) { // [cite: 137]

    fun obtenerTodosLosPaseos(): Flow<List<EntidadPaseoMascota>> {
        return accesoDatosPaseos.obtenerTodosLosPaseos() // [cite: 138, 139]
    }

    suspend fun agregarPaseo(paseo: EntidadPaseoMascota) {
        accesoDatosPaseos.insertarPaseo(paseo) // [cite: 141, 142]
    }

    suspend fun actualizarPaseo(paseo: EntidadPaseoMascota) {
        accesoDatosPaseos.actualizarPaseo(paseo) // [cite: 79]
    }

    fun obtenerTotalGanado(): Flow<Double?> {
        return accesoDatosPaseos.obtenerTotalGanado() // [cite: 82]
    }
    // ... aquí irían más funciones si tuvieras más operaciones CRUD
}