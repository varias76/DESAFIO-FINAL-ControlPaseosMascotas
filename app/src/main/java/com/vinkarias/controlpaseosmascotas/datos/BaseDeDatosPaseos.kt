package com.vinkarias.controlpaseosmascotas.datos



import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import java.util.Date

@Database(
    entities = [EntidadPaseoMascota::class], //
    version = 1,                             //
    exportSchema = false                     //
)
@TypeConverters(ConvertidoresDeTipo::class) //
abstract class BaseDeDatosPaseos : RoomDatabase() {

    abstract fun accesoDatosPaseos(): AccesoDatosPaseos // [cite: 114]

    companion object { // Bloque para definir miembros estáticos y el patrón Singleton [cite: 115, 131]
        @Volatile // [cite: 116]
        private var INSTANCIA: BaseDeDatosPaseos? = null // La instancia única de la base de datos

        fun obtenerBaseDeDatos(context: Context): BaseDeDatosPaseos { // [cite: 118]
            // Si la instancia ya existe, la devuelve. Sino, la crea de forma segura.
            return INSTANCIA ?: synchronized(this) { //
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    BaseDeDatosPaseos::class.java,
                    "base_datos_paseos" // Nombre del archivo de la base de datos [cite: 123]
                ).build() // [cite: 124]
                INSTANCIA = instancia // Asigna la instancia recién creada
                instancia // Devuelve la instancia
            }
        }
    }
}