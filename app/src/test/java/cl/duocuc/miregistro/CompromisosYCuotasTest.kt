package cl.duocuc.miregistro

import android.app.Application
import cl.duocuc.miregistro.viewmodel.UsuariosViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CompromisosYCuotasTest {

    private lateinit var viewModel: UsuariosViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = UsuariosViewModel(Application())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun generarVistaPreviaCuotas_calculaMontoYFechasMensualesCorrectamente() {
        val cuotas = viewModel.generarVistaPreviaCuotas(
            montoTotal = 300000,
            numeroCuotas = 3,
            fechaInicio = "10-05-2026"
        )

        assertEquals(3, cuotas.size)
        assertEquals(100000.0, cuotas[0].monto, 0.01)
        assertEquals("10-06-2026", cuotas[0].vencimiento)
        assertEquals("10-07-2026", cuotas[1].vencimiento)
        assertEquals("10-08-2026", cuotas[2].vencimiento)
        assertEquals("Pendiente", cuotas[0].estado)
    }

    @Test
    fun generarVistaPreviaCuotas_conMontoOCuotasInvalidas_retornaListaVacia() {
        assertTrue(viewModel.generarVistaPreviaCuotas(0, 3, "10-05-2026").isEmpty())
        assertTrue(viewModel.generarVistaPreviaCuotas(150000, 0, "10-05-2026").isEmpty())
        assertTrue(viewModel.generarVistaPreviaCuotas(150000, 3, "fecha-mala").isEmpty())
    }

    @Test
    fun crearCompromisoConCuotas_conRutInvalido_activaErrorRutEnViewModel() {
        var llamado = false
        viewModel.crearCompromisoConCuotas(
            rutCliente = "12345678-9",
            empresa = "Enel Distribución",
            concepto = "Convenio deuda eléctrica",
            montoTotal = 180000,
            numeroCuotas = 6,
            fechaInicio = "15-06-2026",
            onCreado = { llamado = true }
        )

        assertNotNull(viewModel.errorRut.value)
        assertEquals(false, llamado)
    }

    @Test
    fun crearCompromisoConCuotas_conRutValidoNoRegistrado_activaErrorRutNoEncontrado() {
        viewModel.crearCompromisoConCuotas(
            rutCliente = "27044812-7",
            empresa = "Aguas Andinas",
            concepto = "Repactación boleta",
            montoTotal = 90000,
            numeroCuotas = 3,
            fechaInicio = "20-06-2026",
            onCreado = {}
        )

        assertNotNull(viewModel.errorRut.value)
        assertNull(viewModel.errorGeneral.value)
    }

    @Test
    fun calcularMetricasCobranza_sinCuotasCargadas_retornaCienPorCientoYCeros() {
        val metricas = viewModel.calcularMetricasCobranza()

        assertEquals("PagoFlex", metricas.empresa)
        assertEquals("100%", metricas.tasaCobranza)
        assertEquals("0", metricas.totalRecaudado)
        assertEquals(0, metricas.pagados)
        assertEquals(0, metricas.pendientes)
        assertEquals(0, metricas.vencidos)
    }
}