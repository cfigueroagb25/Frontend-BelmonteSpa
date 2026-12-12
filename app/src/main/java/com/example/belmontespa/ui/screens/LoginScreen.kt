package com.example.belmontespa.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.belmontespa.R
import com.example.belmontespa.data.model.Rol
import com.example.belmontespa.ui.theme.AzulPrincipal
import com.example.belmontespa.ui.theme.Naranja
import com.example.belmontespa.ui.BelmonteViewModel
import kotlinx.coroutines.launch

private data class BannerBus(val recurso: Int, val titulo: String, val subtitulo: String)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LoginScreen(vm: BelmonteViewModel) {
    val banners = remember {
        listOf(
            BannerBus(R.drawable.bus_belmonte, "Tu destino, nuestra prioridad", "Traslados corporativos con comodidad y confianza"),
            BannerBus(R.drawable.bus_naranja, "Siempre en movimiento", "Viajes organizados para cada necesidad"),
            BannerBus(R.drawable.bus_ruta, "Conectamos tus destinos", "Una experiencia de traslado más simple")
        )
    }
    val pagerState = rememberPagerState(pageCount = { banners.size })
    val scope = rememberCoroutineScope()

    var rolSeleccionadoTexto by rememberSaveable { mutableStateOf(Rol.SOLICITANTE.name) }
    val rolSeleccionado = Rol.valueOf(rolSeleccionadoTexto)
    var correo by rememberSaveable { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var mostrarClave by rememberSaveable { mutableStateOf(false) }
    val errorLogin = vm.mensajeLogin
    var registrar by remember { mutableStateOf(false) }
    var nombreRegistro by remember { mutableStateOf("") }

    fun seleccionarRol(rol: Rol) {
        rolSeleccionadoTexto = rol.name
        correo = ""
        clave = ""
        mostrarClave = false
        vm.limpiarErrorLogin()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Carrusel local: las imágenes se empaquetan en la app y funcionan sin Internet.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(AzulPrincipal)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                pageSpacing = 0.dp
            ) { pagina ->
                val banner = banners[pagina]
                Box(Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(banner.recurso),
                        contentDescription = banner.titulo,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xD9001830)),
                                    startY = 80f
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 18.dp, end = 18.dp, bottom = 14.dp)
                    ) {
                        Text(
                            banner.titulo,
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            banner.subtitulo,
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                banners.forEachIndexed { index, _ ->
                    Box(
                        Modifier
                            .size(if (pagerState.currentPage == index) 9.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (pagerState.currentPage == index) Naranja else Color.White.copy(alpha = 0.75f))
                    )
                }
            }
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        scope.launch {
                            val anterior = (pagerState.currentPage - 1 + banners.size) % banners.size
                            pagerState.animateScrollToPage(anterior)
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) { Text("‹", fontSize = 34.sp) }
                TextButton(
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage((pagerState.currentPage + 1) % banners.size)
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) { Text("›", fontSize = 34.sp) }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "BELMONTE SpA",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = AzulPrincipal
            )
            Text(
                "Transporte de pasajeros · Iniciar sesión",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text("Selecciona tu perfil", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Rol.values().forEach { rol ->
                val seleccionado = rolSeleccionado == rol
                val color = when (rol) {
                    Rol.SOLICITANTE -> Color(0xFF1768C4)
                    Rol.CONDUCTOR -> Naranja
                    Rol.ADMINISTRADOR -> AzulPrincipal
                }
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(76.dp)
                        .clickable { seleccionarRol(rol) },
                    shape = RoundedCornerShape(15.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (seleccionado) color.copy(alpha = 0.13f) else MaterialTheme.colorScheme.surface
                    ),
                    border = if (seleccionado) androidx.compose.foundation.BorderStroke(1.5.dp, color) else null
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 3.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            when (rol) {
                                Rol.SOLICITANTE -> "●"
                                Rol.CONDUCTOR -> "◉"
                                Rol.ADMINISTRADOR -> "⚙"
                            },
                            color = color,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            when (rol) {
                                Rol.SOLICITANTE -> "Viajero"
                                Rol.CONDUCTOR -> "Conductor"
                                Rol.ADMINISTRADOR -> "Admin"
                            },
                            color = color,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it; vm.limpiarErrorLogin() },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Correo electrónico") },
            leadingIcon = { Text("✉", color = AzulPrincipal) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(14.dp)
        )
        OutlinedTextField(
            value = clave,
            onValueChange = { clave = it; vm.limpiarErrorLogin() },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Contraseña") },
            leadingIcon = { Text("◆", color = AzulPrincipal) },
            singleLine = true,
            visualTransformation = if (mostrarClave) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { mostrarClave = !mostrarClave }) {
                    Text(if (mostrarClave) "Ocultar" else "Ver")
                }
            },
            shape = RoundedCornerShape(14.dp)
        )

        if (!errorLogin.isNullOrBlank()) {
            Text(
                errorLogin,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Button(
            onClick = { vm.autenticar(rolSeleccionado, correo, clave) },
            enabled = !vm.estaGuardando && correo.isNotBlank() && clave.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Naranja, contentColor = Color.White)
        ) {
            Text("Ingresar como ${rolSeleccionado.etiqueta}", fontWeight = FontWeight.Bold)
        }

        TextButton(onClick = { registrar = true }, enabled = !vm.estaGuardando) { Text("Crear cuenta de viajero") }
        if (registrar) {
            AlertDialog(onDismissRequest = { registrar = false }, title = { Text("Registro de viajero") },
                text = { Column {
                    OutlinedTextField(nombreRegistro, { nombreRegistro = it }, label = { Text("Nombre") })
                    OutlinedTextField(correo, { correo = it }, label = { Text("Correo") })
                    OutlinedTextField(clave, { clave = it }, label = { Text("Contraseña") }, visualTransformation = PasswordVisualTransformation())
                } }, confirmButton = { TextButton(onClick = { vm.registrar(nombreRegistro, correo, clave); registrar = false }, enabled = nombreRegistro.isNotBlank() && correo.isNotBlank() && clave.length >= 8) { Text("Registrar") } },
                dismissButton = { TextButton(onClick = { registrar = false }) { Text("Cancelar") } })
        }
        Text(
            "Belmonte SpA · Tu traslado, nuestra prioridad",
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
