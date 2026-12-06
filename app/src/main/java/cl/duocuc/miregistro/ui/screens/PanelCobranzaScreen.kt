package cl.duocuc.miregistro.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duocuc.miregistro.api.CuotaDto
import cl.duocuc.miregistro.api.UsuarioDto
import cl.duocuc.miregistro.model.MetricasCobranza
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PanelCobranzaScreen(
    metricas: MetricasCobranza,
    usuarios: List<UsuarioDto> = emptyList(),
    cuotasPorUsuario: List<Pair<Long, List<CuotaDto>>> = emptyList(),
    onVolver: () -> Unit
) {
    var rutBusqueda by remember { mutableStateOf("") }
    val formatoClp = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"))

    val rutLimpio = rutBusqueda.replace(".", "").replace("-", "").trim().uppercase()

    val usuariosFiltrados = remember(usuarios, rutLimpio) {
        if (rutLimpio.isBlank()) usuarios
        else usuarios.filter {
            it.rut.replace(".", "").replace("-", "").trim().uppercase().contains(rutLimpio)
        }
    }

    val cuotasVisibles = remember(usuariosFiltrados, cuotasPorUsuario, rutLimpio) {
        val mapa = cuotasPorUsuario.toMap()
        if (rutLimpio.isBlank()) {
            cuotasPorUsuario.flatMap { (uid, lista) ->
                val u = usuarios.find { it.id == uid }
                lista.map { Triple(u?.nombre ?: "Cliente #$uid", u?.rut ?: "", it) }
            }
        } else {
            usuariosFiltrados.flatMap { u ->
                (mapa[u.id] ?: emptyList()).map { Triple(u.nombre, u.rut, it) }
            }
        }
    }

    val pagados = cuotasVisibles.count { it.third.estado.equals("Pagado", ignoreCase = true) }
    val vencidos = cuotasVisibles.count { it.third.estado.equals("Vencido", ignoreCase = true) }
    val pendientes = cuotasVisibles.count {
        !it.third.estado.equals("Pagado", ignoreCase = true) && !it.third.estado.equals("Vencido", ignoreCase = true)
    }
    val recaudado = cuotasVisibles.filter { it.third.estado.equals("Pagado", ignoreCase = true) }.sumOf { it.third.monto }
    val tasa = if (cuotasVisibles.isEmpty()) 0 else (pagados * 100) / cuotasVisibles.size

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (rutLimpio.isBlank()) "Panel Financiero Global · ${metricas.empresa}"
                    else "Resumen Filtrado por RUT",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text("Recaudado: ${formatoClp.format(recaudado)} · Tasa de pago: $tasa%")
                Text(
                    text = "Pagados: $pagados | Pendientes: $pendientes | Vencidos: $vencidos",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        OutlinedTextField(
            value = rutBusqueda,
            onValueChange = { rutBusqueda = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            label = { Text("Filtrar compromisos por RUT cliente") },
            placeholder = { Text("Ej: 27044812-7") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
                if (rutBusqueda.isNotEmpty()) {
                    IconButton(onClick = { rutBusqueda = "" }) {
                        Icon(Icons.Outlined.Clear, contentDescription = "Limpiar")
                    }
                }
            }
        )

        if (cuotasVisibles.isEmpty()) {
            Text(
                text = if (rutLimpio.isBlank()) "Aún no hay compromisos registrados en el sistema."
                else "No se encontraron compromisos para el RUT ingresado.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = cuotasVisibles,
                    key = { "${it.second}_${it.third.idCuota}_${it.third.cuotaActual}" }
                ) { (nombreCliente, rutCliente, cuota) ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${cuota.empresa} · ${cuota.concepto}",
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = formatoClp.format(cuota.monto),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "Cliente: $nombreCliente ($rutCliente)",
                                style = MaterialTheme.typography.bodySmall
                            )
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Cuota ${cuota.cuotaActual}/${cuota.totalCuotas} · Vence: ${cuota.vencimiento}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = cuota.estado,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = when (cuota.estado.lowercase()) {
                                        "pagado" -> MaterialTheme.colorScheme.primary
                                        "vencido" -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Crear compromiso con cuotas", fontWeight = FontWeight.Bold)
        }
    }
}