package cl.duocuc.miregistro.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duocuc.miregistro.R
import cl.duocuc.miregistro.api.CuotaDto
import cl.duocuc.miregistro.model.Usuario
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioUsuarioScreen(
    usuario: Usuario?,
    cuotas: List<CuotaDto>,
    onPagarCuota: (CuotaDto) -> Unit,
    onIrPerfil: () -> Unit,
    onIrHistorial: () -> Unit,
    onIrReportes: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val formatoClp = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"))

    var filtro by remember { mutableStateOf("Por pagar") }
    var busquedaEmpresa by remember { mutableStateOf("") }
    var cuotaConfirmar by remember { mutableStateOf<CuotaDto?>(null) }
    val empresasExpandidas = remember { mutableStateMapOf<String, Boolean>() }

    val porPagar = cuotas.filter { !it.estado.equals("Pagado", ignoreCase = true) }
    val pagadas = cuotas.filter { it.estado.equals("Pagado", ignoreCase = true) }
    val totalDeuda = porPagar.sumOf { it.monto }

    // Determina qué cuota es la siguiente habilitada por cada compromiso
    val cuotasHabilitadasKeys = remember(cuotas) {
        cuotas
            .filter { !it.estado.equals("Pagado", ignoreCase = true) }
            .groupBy {
                "${it.empresa.trim().uppercase()}_${it.concepto.trim().uppercase()}_${it.totalCuotas}"
            }
            .values
            .mapNotNull { grupoCompromiso ->
                val primera = grupoCompromiso.minByOrNull { it.cuotaActual }
                primera?.let {
                    "${it.idCuota}_${it.empresa.trim().uppercase()}_${it.concepto.trim().uppercase()}_${it.cuotaActual}"
                }
            }
            .toSet()
    }

    val listaVisible = when (filtro) {
        "Pagadas" -> pagadas
        "Todas" -> porPagar + pagadas
        else -> porPagar
    }.filter {
        busquedaEmpresa.isBlank() || it.empresa.contains(busquedaEmpresa.trim(), ignoreCase = true)
    }

    // Agrupa por empresa normalizada (evita duplicados por espacios o mayúsculas)
    val cuotasPorEmpresa = remember(listaVisible) {
        listaVisible
            .sortedWith(
                compareBy(
                    { it.empresa.trim().uppercase() },
                    { it.concepto.trim().uppercase() },
                    { it.cuotaActual }
                )
            )
            .groupBy { it.empresa.trim().uppercase().ifBlank { "SIN EMPRESA" } }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "PagoFlex",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = usuario?.nombre ?: "Cliente",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Usuario Final · ${usuario?.ciudad ?: ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                NavigationDrawerItem(
                    label = { Text("Mis compromisos por pagar") },
                    icon = { Icon(Icons.Outlined.Payments, contentDescription = null) },
                    selected = true,
                    onClick = { scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Historial de pagos") },
                    icon = { Icon(Icons.Outlined.History, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onIrHistorial()
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Mi perfil y seguridad") },
                    icon = { Icon(Icons.Outlined.AccountCircle, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onIrPerfil()
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Reportar incidencia") },
                    icon = { Icon(Icons.Outlined.Warning, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onIrReportes()
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                NavigationDrawerItem(
                    label = { Text("Cerrar sesión") },
                    icon = { Icon(Icons.Outlined.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onCerrarSesion()
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Mis Pagos Pendientes", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(painterResource(R.drawable.ic_menu), contentDescription = "Menú")
                        }
                    },
                    actions = {
                        IconButton(onClick = onIrPerfil) {
                            Icon(Icons.Outlined.AccountCircle, contentDescription = "Mi perfil")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Total por pagar",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                        Text(
                            text = formatoClp.format(totalDeuda),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = if (porPagar.isEmpty()) "Estás al día con todos tus compromisos"
                            else "${porPagar.size} cuota(s) en ${cuotasPorEmpresa.size} empresa(s) · Toca una empresa para ver cuotas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        )
                    }
                }

                // Buscador para cuando hay muchas empresas
                OutlinedTextField(
                    value = busquedaEmpresa,
                    onValueChange = { busquedaEmpresa = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    placeholder = { Text("Buscar empresa") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (busquedaEmpresa.isNotEmpty()) {
                            IconButton(onClick = { busquedaEmpresa = "" }) {
                                Icon(Icons.Outlined.Clear, contentDescription = "Limpiar")
                            }
                        }
                    }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = filtro == "Por pagar",
                        onClick = { filtro = "Por pagar" },
                        label = { Text("Por pagar (${porPagar.size})") }
                    )
                    FilterChip(
                        selected = filtro == "Pagadas",
                        onClick = { filtro = "Pagadas" },
                        label = { Text("Pagadas (${pagadas.size})") }
                    )
                    FilterChip(
                        selected = filtro == "Todas",
                        onClick = { filtro = "Todas" },
                        label = { Text("Todas (${cuotas.size})") }
                    )
                }

                if (cuotasPorEmpresa.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Text(
                            text = "No se encontraron empresas o compromisos.",
                            modifier = Modifier.padding(20.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        cuotasPorEmpresa.forEach { (empresaKey, cuotasEmpresa) ->
                            // Colapsado por defecto (false) para mantener la pantalla limpia incluso con 100 empresas
                            val estaExpandida = empresasExpandidas[empresaKey] ?: false
                            val nombreMostrar = cuotasEmpresa.firstOrNull()?.empresa?.trim().orEmpty().ifBlank { empresaKey }
                            val montoPendienteEmpresa = cuotasEmpresa
                                .filter { !it.estado.equals("Pagado", ignoreCase = true) }
                                .sumOf { it.monto }

                            item(key = "empresa_$empresaKey") {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { empresasExpandidas[empresaKey] = !estaExpandida },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = nombreMostrar,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${cuotasEmpresa.size} cuota(s) · Pendiente: ${formatoClp.format(montoPendienteEmpresa)}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        Text(
                                            text = if (estaExpandida) "▲" else "▼",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            if (estaExpandida) {
                                items(
                                    items = cuotasEmpresa,
                                    key = { "${it.idCuota}_${it.empresa}_${it.concepto}_${it.cuotaActual}" }
                                ) { cuota ->
                                    val yaPagada = cuota.estado.equals("Pagado", ignoreCase = true)
                                    val claveCuota = "${cuota.idCuota}_${cuota.empresa.trim().uppercase()}_${cuota.concepto.trim().uppercase()}_${cuota.cuotaActual}"
                                    val esSiguienteHabilitada = claveCuota in cuotasHabilitadasKeys

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 10.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = cuota.concepto,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = formatoClp.format(cuota.monto),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (yaPagada) MaterialTheme.colorScheme.secondary
                                                    else MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Text(
                                                text = "Cuota ${cuota.cuotaActual}/${cuota.totalCuotas} · Vence: ${cuota.vencimiento}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            when {
                                                yaPagada -> {
                                                    OutlinedButton(
                                                        onClick = {},
                                                        enabled = false,
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Text("Cuota pagada")
                                                    }
                                                }
                                                esSiguienteHabilitada -> {
                                                    Button(
                                                        onClick = { cuotaConfirmar = cuota },
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Icon(
                                                            Icons.Outlined.Payments,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(modifier = Modifier.size(8.dp))
                                                        Text("Pagar ahora", fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                                else -> {
                                                    OutlinedButton(
                                                        onClick = {},
                                                        enabled = false,
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Icon(
                                                            Icons.Outlined.Lock,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.size(6.dp))
                                                        Text("Bloqueada (paga cuota anterior)")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (cuotaConfirmar != null) {
        val cuota = cuotaConfirmar!!
        AlertDialog(
            onDismissRequest = { cuotaConfirmar = null },
            title = { Text("Confirmar pago rápido") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Empresa: ${cuota.empresa}")
                    Text("Concepto: ${cuota.concepto}")
                    Text("Cuota: ${cuota.cuotaActual}/${cuota.totalCuotas}")
                    Text(
                        text = "Total a pagar: ${formatoClp.format(cuota.monto)}",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        cuotaConfirmar = null
                        onPagarCuota(cuota)
                    }
                ) {
                    Text("Confirmar pago")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { cuotaConfirmar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}