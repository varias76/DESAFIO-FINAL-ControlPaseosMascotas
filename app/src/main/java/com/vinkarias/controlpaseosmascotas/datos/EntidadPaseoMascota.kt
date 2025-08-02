package com.vinkarias.controlpaseosmascotas.datos


import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "paseos_mascotas")
data class EntidadPaseoMascota(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,                    // ID único automático [cite: 53]
    val nombreMascota: String,           // "Firulais" [cite: 54]
    val tipoMascota: String,             // "Perro", "Gato", etc. [cite: 55]
    val nombreCliente: String,           // "María González" [cite: 56]
    val duracionHoras: Double,           // 2.5 horas [cite: 57]
    val tarifaPorHora: Double,           // $5000 por hora [cite: 58]
    val montoTotal: Double,              // 2.5 × $5000 = $12500 [cite: 59]
    val estaPagado: Boolean,             // true/false [cite: 60]
    val fecha: Date,                     // Cuándo fue el paseo [cite: 61]
    val notas: String = ""               // Comentarios extra [cite: 62]
)