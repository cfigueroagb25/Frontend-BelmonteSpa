package com.example.belmontespa.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ViajeDao {
    @Query("DELETE FROM viajes_locales")
    suspend fun borrarTodos()
    @Query("SELECT MAX(id) FROM cotizaciones_locales")
    suspend fun ultimaCotizacion(): Int?
    @Query("SELECT * FROM cotizaciones_locales WHERE id = :id")
    suspend fun cotizacion(id: Int): CotizacionEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarCotizacion(cotizacion: CotizacionEntity)
    @Query("SELECT * FROM tarifa_local WHERE id = 1")
    suspend fun tarifaActual(): TarifaEntity?

    @Query("SELECT * FROM viajes_locales")
    suspend fun todos(): List<ViajeEntity>
    @Query("SELECT * FROM vehiculos_locales ORDER BY id")
    fun observarVehiculos(): Flow<List<VehiculoEntity>>
    @Query("SELECT * FROM vehiculos_locales WHERE id = :id")
    suspend fun vehiculo(id: String): VehiculoEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarVehiculo(vehiculo: VehiculoEntity)
    @Query("SELECT * FROM tarifa_local WHERE id = 1")
    fun observarTarifa(): Flow<TarifaEntity?>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTarifa(tarifa: TarifaEntity)
    @Insert
    suspend fun guardarReembolso(reembolso: ReembolsoEntity)

    @Query("SELECT * FROM reservas_locales ORDER BY reservaId DESC")
    fun observarReservas(): Flow<List<ReservaEntity>>

    @Query("SELECT * FROM reservas_locales WHERE reservaId = :id")
    suspend fun reserva(id: Int): ReservaEntity?

    @Query("SELECT MAX(reservaId) FROM reservas_locales")
    suspend fun ultimaReserva(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarReserva(reserva: ReservaEntity)

    @Insert
    suspend fun guardarHistorial(historial: HistorialEntity)

    @Insert
    suspend fun guardarIntento(intento: IntentoPagoEntity)

    @Query("SELECT * FROM viajes_locales WHERE id = :id")
    suspend fun buscar(id: Int): ViajeEntity?

    @Query("SELECT * FROM viajes_locales ORDER BY fecha ASC, hora ASC, id ASC")
    fun observarTodos(): Flow<List<ViajeEntity>>

    @Query("SELECT COUNT(*) FROM viajes_locales")
    suspend fun contar(): Int

    @Query("SELECT MAX(id) FROM viajes_locales")
    suspend fun ultimoId(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(viaje: ViajeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodos(viajes: List<ViajeEntity>)
}
