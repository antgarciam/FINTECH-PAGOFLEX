package cl.duocuc.miregistro.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duocuc.miregistro.R
import cl.duocuc.miregistro.model.Compromiso
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompromisosScreen(
    compromisos: List<Compromiso>,
    puedePagar: (Compromiso) -> Boolean,
    onVolver: () -> Unit,
    onPagar: (Compromiso) -> Unit
) {
    var compromisoSeleccionado by remember { mutableStateOf<Compromiso?>(null) }
    var mostrarConfirmacion by remember { mutableStateOf(false) }
    var filtroEstado by remember { mutableStateOf("Todos") }

    // Controla qué empresas están expandidas (por defecto todas abiertas al cargar)
    val empresasExpandidas = remember { mutableStateMapOf<String, Boolean>() }

    val cantidadPagados = compromisos.count { it.estado.equals("Pagado", ignoreCase = true) }
    val cantidadVencidos = compromisos.count { it.estado.equals("Vencido", ignoreCase = true) }
    val cantidadPendientes = compromisos.count { it.estado.equals("Pendiente", ignoreCase = true) }

    val compromisosFiltrados = when (filtroEstado) {
        "Pagados" -> compromisos.filter { it.estado.equals("Pagado", ignoreCase = true) }
        "Vencidos" -> compromisos.filter { it.estado.equals("Vencido", ignoreCase = true) }
        "Pendientes" -> compromisos.filter { it.estado.equals("Pendiente", ignoreCase = true) }
        else -> compromisos
    }

    // Agrupación por empresa
    val compromisosPorEmpresa = remember(compromisosFiltrados) {
        compromisosFiltrados.groupBy { it.empresa.ifBlank { "Sin empresa" } }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Mis compromisos", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(painter = painterResource(R.drawable.ic_volver), contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "Consulta tus cuotas agrupadas por empresa.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 12.dp),
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Filtrar compromisos",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = filtroEstado == "Todos",
                        onClick = { filtroEstado = "Todos" },
                        label = { Text("Todos (${compromisos.size})") }
                    )
                    FilterChip(
                        selected = filtroEstado == "Pagados",
                        onClick = { filtroEstado = "Pagados" },
                        label = { Text("Pagados ($cantidadPagados)") }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = filtroEstado == "Vencidos",
                        onClick = { filtroEstado = "Vencidos" },
                        label = { Text("Vencidos ($cantidadVencidos)") }
                    )
                    FilterChip(
                        selected = filtroEstado == "Pendientes",
                        onClick = { filtroEstado = "Pendientes" },
                        label = { Text("Pendientes ($cantidadPendientes)") }
                    )
                }
            }

            if (compromisosPorEmpresa.isEmpty()) {
                Text(
                    text = if (compromisos.isEmpty()) "No tienes compromisos registrados." else "No tienes compromisos en este estado.",
                    modifier = Modifier.padding(vertical = 16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    compromisosPorEmpresa.forEach { (empresa, listaCuotas) ->
                        val estaExpandida = empresasExpandidas.getOrPut(empresa) { true }
                        val saldoPendiente = listaCuotas
                            .filter { !it.estado.equals("Pagado", ignoreCase = true) }
                            .sumOf { it.monto }

                        item(key = "header_$empresa") {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { empresasExpandidas[empresa] = !estaExpandida },
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = empresa,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${listaCuotas.size} cuota(s) • Por pagar: ${formatearMonto(saldoPendiente)}",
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
                            items(items = listaCuotas, key = { it.id }) { compromiso ->
                                val pagoPermitido = puedePagar(compromiso)
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 8.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = compromiso.concepto,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "Cuota ${compromiso.cuota}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        HorizontalDivider()

                                        Text(
                                            text = "Monto: ${formatearMonto(compromiso.monto)}",
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(text = "Vencimiento: ${compromiso.vencimiento}")
                                        Text(text = "Folio: ${compromiso.folio}")
                                        Text(
                                            text = "Estado: ${compromiso.estado}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = when (compromiso.estado.lowercase()) {
                                                "vencido" -> MaterialTheme.colorScheme.error
                                                "pagado" -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.onSurface
                                            },
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )

                                        if (compromiso.estado.equals("Pendiente", ignoreCase = true) && !pagoPermitido) {
                                            Text(
                                                text = "Pago bloqueado: tienes una cuota vencida en esta empresa.",
                                                color = MaterialTheme.colorScheme.error,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }

                                        Spacer(modifier = Modifier.padding(top = 4.dp))

                                        Button(
                                            onClick = {
                                                compromisoSeleccionado = compromiso
                                                mostrarConfirmacion = true
                                            },
                                            enabled = pagoPermitido,
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        ) {
                                            Text(
                                                text = when {
                                                    compromiso.estado.equals("Pagado", ignoreCase = true) -> "Pagado"
                                                    !pagoPermitido -> "Pago bloqueado"
                                                    compromiso.estado.equals("Vencido", ignoreCase = true) -> "Pagar deuda vencida"
                                                    else -> "Pagar"
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onVolver,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(text = "Volver", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (mostrarConfirmacion && compromisoSeleccionado != null) {
        val compromiso = compromisoSeleccionado!!
        AlertDialog(
            onDismissRequest = { mostrarConfirmacion = false; compromisoSeleccionado = null },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            title = { Text("Confirmar pago") },
            text = {
                Column {
                    Text("Empresa: ${compromiso.empresa}")
                    Text("Concepto: ${compromiso.concepto}")
                    Text("Monto total: ${formatearMonto(compromiso.monto)}")
                    Spacer(modifier = Modifier.padding(top = 8.dp))
                    Text("¿Deseas confirmar este pago simulado?")
                }
            },
            confirmButton = {
                Button(
                    onClick = { onPagar(compromiso); mostrarConfirmacion = false; compromisoSeleccionado = null },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) { Text("Confirmar pago") }
            },
            dismissButton = {
                OutlinedButton(onClick = { mostrarConfirmacion = false; compromisoSeleccionado = null }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }
}

private fun formatearMonto(monto: Double): String {
    val formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"))
    return formato.format(monto)
}