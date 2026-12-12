package com.example.belmontespa.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ViajeEntity::class, ReservaEntity::class, HistorialEntity::class, IntentoPagoEntity::class, ReembolsoEntity::class, VehiculoEntity::class, TarifaEntity::class, CotizacionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BelmonteDatabase : RoomDatabase() {
    abstract fun viajeDao(): ViajeDao

    companion object {
        @Volatile
        private var INSTANCE: BelmonteDatabase? = null

        fun obtener(context: Context): BelmonteDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                BelmonteDatabase::class.java,
                "belmonte_api_cache.db"
            ).build().also { INSTANCE = it }
        }
    }
}
