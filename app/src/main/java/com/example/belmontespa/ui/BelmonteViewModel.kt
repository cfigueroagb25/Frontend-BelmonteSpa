package com.example.belmontespa.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.example.belmontespa.data.local.*
import com.example.belmontespa.data.remote.*
import com.example.belmontespa.data.repository.*
import com.example.belmontespa.data.model.*
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.util.UUID

/** La API es la fuente de verdad. Room es únicamente una copia de viajes de la sesión actual. */
class BelmonteViewModel(application: Application) : AndroidViewModel(application) {
    private val db = BelmonteDatabase.obtener(application)
    private val dao = db.viajeDao()
    private val conexion = RetrofitClient()
    private val usuarioRepository = UsuarioRepository(conexion.crearApi(UsuarioApi::class.java))
    private val cotizacionRepository = CotizacionRepository(conexion.crearApi(CotizacionApi::class.java))
    private val reservaRepository = ReservaRepository(conexion.crearApi(ReservaApi::class.java))
    private val pagoRepository = PagoRepository(conexion.crearApi(PagoApi::class.java))
    private val cancelacionRepository = CancelacionRepository(conexion.crearApi(CancelacionApi::class.java))
    private val viajeRepository = ViajeRepository(conexion.crearApi(ViajeApi::class.java))
    private val conductorRepository = ConductorRepository(conexion.crearApi(ConductorApi::class.java))
    private val vehiculoRepository = VehiculoRepository(conexion.crearApi(VehiculoApi::class.java))
    private val tarifaRepository = TarifaRepository(conexion.crearApi(TarifaApi::class.java))
    private val historialRepository = HistorialRepository(conexion.crearApi(HistorialApi::class.java))
    val viajes = mutableStateListOf<Viaje>()
    val reservas = mutableStateListOf<ReservaEntity>()
    val conductores = mutableStateListOf<ConductorResumen>()
    val listaConductores = mutableStateListOf<ConductorDto>()
    val flota = mutableStateListOf<VehiculoEntity>()
    val vehiculos get() = flota.filter { it.activo }.map { VehiculoResumen(it.id, it.nombre, it.capacidad) }
    var tarifa by mutableStateOf(TarifaEntity()); private set
    var cotizacion by mutableStateOf<CotizacionEntity?>(null); private set
    var rolActual by mutableStateOf<Rol?>(null); private set
    var usuarioId by mutableStateOf(""); private set
    val conductorActual get() = usuarioId
    var mensajeLogin by mutableStateOf<String?>(null); private set
    var pantalla by mutableStateOf("inicio"); private set
    var mensaje by mutableStateOf("Conéctate al servidor Belmonte."); private set
    var qrContenido by mutableStateOf<String?>(null); private set
    var qrDetalle by mutableStateOf(""); private set
    var estaGuardando by mutableStateOf(false); private set
    var errorOperacion by mutableStateOf<String?>(null); private set
    fun cerrarErrorOperacion() { errorOperacion = null }
    private val refundKeys = mutableMapOf<Pair<Int,Int>,String>()

    init { viewModelScope.launch { runCatching { dao.borrarTodos() } } }

    private fun limpiarSesion() {
        conexion.token = null; rolActual = null; usuarioId = ""; pantalla = "inicio"; cotizacion = null
        viajes.clear(); reservas.clear(); conductores.clear(); listaConductores.clear(); flota.clear(); tarifa = TarifaEntity()
        qrContenido = null; qrDetalle = ""; errorOperacion = null; refundKeys.clear()
    }
    private fun errorTexto(e: Exception): String {
        if (e is HttpException) {
            val detalle = runCatching { JsonParser.parseString(e.response()?.errorBody()?.string() ?: "{}").asJsonObject.get("mensaje")?.asString }.getOrNull()
            return detalle ?: when(e.code()) {401 -> "Credenciales inválidas o sesión expirada.";403 -> "No tienes permiso para realizar esta operación.";409 -> "Conflicto con el estado actual.";503 -> "Servicio no disponible.";else -> "Error del servidor (${e.code()})."}
        }
        if (e is java.io.InterruptedIOException) return "El servidor tardó demasiado en responder. Consulta el estado antes de repetir la operación."
        return if(e is java.io.IOException) "No hay conexión con el backend. Revisa la red y el puerto 8080." else e.message ?: "No fue posible completar la operación."
    }
    private fun operacion(login: Boolean = false, bloque: suspend () -> Unit) {
        if (estaGuardando) return
        estaGuardando = true
        errorOperacion = null
        viewModelScope.launch {
            try { bloque() }
            catch(e: CancellationException) { throw e }
            catch(e: Exception) {
                val texto = errorTexto(e)
                if(e is HttpException && e.code() == 401 && !login) {
                    limpiarSesion(); runCatching { dao.borrarTodos() }; mensajeLogin = "Sesión expirada. Ingresa nuevamente."
                } else if(login) mensajeLogin = texto else { mensaje = texto; errorOperacion = texto }
            } finally { estaGuardando = false }
        }
    }
    fun autenticar(rol: Rol, correo: String, clave: String) = operacion(login=true) {
        mensajeLogin = null
        val u = usuarioRepository.login(LoginDto(correo.trim(), clave))
        if(u.rol != rol) { mensajeLogin = "La cuenta no corresponde al perfil seleccionado."; return@operacion }
        val token = u.token ?: error("El servidor no devolvió token")
        dao.borrarTodos(); limpiarSesion(); conexion.token = token; usuarioId = u.id; rolActual = u.rol
        mensaje = "Sesión iniciada como ${u.rol.etiqueta}."
        try { sincronizar() } catch(e: CancellationException) { throw e } catch(e: Exception) { mensaje = errorTexto(e) }
    }
    fun registrar(nombre: String, correo: String, clave: String) = operacion(login=true) {
        usuarioRepository.registro(RegistroDto(nombre.trim(), correo.trim(), clave)); mensajeLogin = "Cuenta creada. Ingresa como viajero."
    }
    fun limpiarErrorLogin() { mensajeLogin = null }
    fun salir() { if(estaGuardando) return; limpiarSesion(); mensajeLogin = null; viewModelScope.launch { runCatching { dao.borrarTodos() } } }
    fun irA(pagina: String) { if (estaGuardando) return; pantalla = pagina; if(pagina != "nueva") recargar() }
    fun recargar() = operacion { sincronizar(); mensaje = "Información actualizada desde el servidor." }
    private suspend fun sincronizar() {
        val rol = rolActual ?: return
        val v = viajeRepository.viajes()
        val r = if(rol != Rol.CONDUCTOR) reservaRepository.reservas().map { it.local() } else emptyList()
        val d = if(rol == Rol.ADMINISTRADOR) conductorRepository.conductores() else emptyList()
        val f = if(rol == Rol.ADMINISTRADOR) vehiculoRepository.vehiculos() else emptyList()
        val t = if(rol == Rol.ADMINISTRADOR) tarifaRepository.tarifa() else null
        viajes.clear(); viajes.addAll(v); reservas.clear(); reservas.addAll(r)
        listaConductores.clear(); listaConductores.addAll(d)
        conductores.clear(); conductores.addAll(d.filter { it.activo }.map { ConductorResumen(it.id,it.nombre) })
        flota.clear(); flota.addAll(f); t?.let { tarifa = it }
        // La caché no autoriza operaciones ni se muestra sin una sesión autenticada.
        db.withTransaction { dao.borrarTodos(); dao.guardarTodos(v.map(ViajeEntity::desdeModelo)) }
    }
    fun crearSolicitud(datos: SolicitudDatos) = operacion {
        require(datos.pasajero.isNotBlank()) { "Ingresa el nombre del pasajero." }
        require(datos.pasajeros in 1..12) { "La cantidad de pasajeros debe ser entre 1 y 12." }
        require(datos.origen != datos.destino) { "Origen y destino deben ser distintos." }
        val fechaHora = runCatching { java.time.LocalDateTime.of(java.time.LocalDate.parse(datos.fecha), java.time.LocalTime.parse(datos.hora)) }.getOrNull()
        require(fechaHora != null && fechaHora.isAfter(java.time.LocalDateTime.now(java.time.ZoneId.of("America/Santiago")))) { "Ingresa una fecha y hora futuras en formato AAAA-MM-DD y HH:mm." }
        cotizacion = cotizacionRepository.cotizar(datos).local()
        mensaje = "Cotización emitida por el servidor. Acepta para crear la reserva."
    }
    fun descartarCotizacion() { cotizacion = null }
    fun aceptarCotizacion() = operacion {
        val q = cotizacion ?: return@operacion
        val guardada = reservaRepository.reservar(ReservaRequest(q.id)).local()
        reservas.removeAll { it.reservaId == guardada.reservaId }
        reservas.add(guardada)
        cotizacion = null; pantalla = "viajes"; mensaje = "Reserva pendiente de pago."
        sincronizar()
    }
    fun abrirPago(id: Int) = operacion {
        val p = pagoRepository.iniciarPago(id)
        if(p.estado != "PENDIENTE") { sincronizar(); mensaje = "Estado del pago: ${p.estado}"; return@operacion }
        val path = p.checkoutPath ?: error("La pasarela no devolvió enlace")
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(conexion.checkout(path))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        getApplication<Application>().startActivity(intent)
        mensaje = "Completa el pago de prueba en el navegador y luego pulsa Verificar pago."
    }
    fun verificarPago(id: Int) = operacion { val p = pagoRepository.verificarPago(id); sincronizar(); mensaje = "Resultado verificado por el backend: ${p.estado}" }
    fun solicitarCancelacion(id: Int, motivo: String) = operacion { cancelacionRepository.cancelar(id, CancelacionRequest(motivo)); sincronizar(); mensaje = "Solicitud de cancelación registrada." }
    fun guardarVehiculo(id: String, nombre: String, capacidad: Int, activo: Boolean) = operacion { vehiculoRepository.vehiculo(id,VehiculoEntity(id,nombre,capacidad,activo)); sincronizar(); mensaje = "Vehículo actualizado." }
    fun cambiarDisponibilidad(id: String, activo: Boolean) = operacion { conductorRepository.disponibilidad(id,DisponibilidadRequest(activo)); sincronizar(); mensaje = "Disponibilidad actualizada." }
    fun actualizarTarifa(base: Int, km: Int, pasajero: Int) = operacion { tarifaRepository.tarifa(TarifaEntity(base=base,kilometro=km,pasajero=pasajero)); sincronizar(); mensaje = "Tarifa actualizada." }
    fun registrarReembolso(id: Int, monto: Int) = operacion {
        val k = id to monto; val ref = refundKeys.getOrPut(k) { UUID.randomUUID().toString() }
        cancelacionRepository.reembolsar(id,ReembolsoRequest(ref,monto)); sincronizar(); refundKeys.remove(k); mensaje = "Reembolso de prueba registrado."
    }
    fun asignar(viajeId: Int, conductorId: String, vehiculoId: String) = operacion { viajeRepository.asignar(viajeId,AsignacionRequest(conductorId,vehiculoId)); sincronizar(); mensaje = "Asignación guardada." }
    fun iniciar(viajeId: Int) = operacion { viajeRepository.estado(viajeId,EstadoRequest("EN_CURSO")); sincronizar(); mensaje = "Viaje iniciado." }
    fun finalizar(viajeId: Int) = operacion { viajeRepository.estado(viajeId,EstadoRequest("FINALIZADO")); sincronizar(); mensaje = "Viaje finalizado." }
    /** Admite un QR de texto libre o uno con el formato BELMONTE:VIAJE:<id>. */
    fun procesarCodigoQr(contenido: String) {
        val valor = contenido.trim()
        qrContenido = valor
        val id = Regex("^BELMONTE:VIAJE:(\\d+)$", RegexOption.IGNORE_CASE)
            .matchEntire(valor)?.groupValues?.getOrNull(1)?.toIntOrNull()
        qrDetalle = when {
            valor.isBlank() -> "El lector no devolvió contenido para este código."
            id == null -> "El código QR se leyó correctamente. No corresponde al formato interno de viaje Belmonte."
            else -> {
                val viaje = viajes.firstOrNull { it.id == id && when (rolActual) {
                    Rol.ADMINISTRADOR -> true
                    Rol.CONDUCTOR -> it.conductorId == conductorActual
                    Rol.SOLICITANTE -> it.solicitanteId == usuarioId
                    null -> false
                } }
                if (viaje == null) {
                    "No se encontró el viaje #$id en los viajes autorizados de esta sesión."
                } else {
                    "Viaje #${viaje.id} · Estado: ${viaje.estado.etiqueta}\n" +
                        "${viaje.datos.origen.nombre} → ${viaje.datos.destino.nombre}\n" +
                        "Fecha: ${viaje.datos.fecha} · Hora: ${viaje.datos.hora}"
                }
            }
        }
    }

    fun mostrarErrorQr(detalle: String) {
        qrContenido = "Lector QR no disponible"
        qrDetalle = detalle
    }

    fun cerrarResultadoQr() {
        qrContenido = null
        qrDetalle = ""
    }

}
