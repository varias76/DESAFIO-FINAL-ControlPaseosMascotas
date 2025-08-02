package com.vinkarias.controlpaseosmascotas.datos


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AccesoDatosPaseos {

    // Obtener todos los paseos (más recientes primero) [cite: 72]
    @Query("SELECT * FROM paseos_mascotas ORDER BY fecha DESC")
    fun obtenerTodosLosPaseos(): Flow<List<EntidadPaseoMascota>> // [cite: 73, 74]

    // Agregar un nuevo paseo [cite: 75]
    @Insert
    suspend fun insertarPaseo(paseo: EntidadPaseoMascota) // [cite: 76, 77]

    // Actualizar un paseo (ej: marcarlo como pagado) [cite: 78]
    @Update
    suspend fun actualizarPaseo(paseo: EntidadPaseoMascota) // [cite: 79, 80]

    // Calcular total ganado (solo pagados) [cite: 81]
    @Query("SELECT SUM(montoTotal) FROM paseos_mascotas WHERE estaPagado = 1")
    fun obtenerTotalGanado(): Flow<Double?> // [cite: 82, 83]
}