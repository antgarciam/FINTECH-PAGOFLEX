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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FormatoYNotificacionesTest {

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
    fun normalizarRut_limpiaPuntosEspaciosYFormateaDigitoVerificador() {
        assertEquals("19876543-2", viewModel.normalizarRut("  19.876.543-2  "))
        assertEquals("15678432-K", viewModel.normalizarRut("15.678.432-k"))
        assertEquals("8765432-1", viewModel.normalizarRut("87654321"))
    }

    @Test
    fun preguntasSeguridad_contieneOpcionesPredefinidasNoVacias() {
        val preguntas = viewModel.preguntasSeguridad

        assertEquals(4, preguntas.size)
        assertTrue(preguntas.all { it.isNotBlank() && it.endsWith("?") })
    }

    @Test
    fun limpiarMensajes_reiniciaTodosLosEstadosDeErrorYExito() {
        viewModel.ejecutarLogin(rut = "12345678-9", contrasena = "")
        assertNotNull(viewModel.errorRut.value)
        assertNotNull(viewModel.errorPassword.value)

        viewModel.limpiarMensajes()

        assertNull(viewModel.errorRut.value)
        assertNull(viewModel.errorPassword.value)
        assertNull(viewModel.errorCorreo.value)
        assertNull(viewModel.errorNombre.value)
        assertNull(viewModel.errorGeneral.value)
        assertNull(viewModel.mensajeExito.value)
    }

    @Test
    fun notificaciones_iniciaVaciaYNoLanzaExcepcionConUsuarioSinSesion() {
        assertTrue(viewModel.notificaciones.value.isEmpty())

        viewModel.cargarNotificaciones(0L)

        assertTrue(viewModel.notificaciones.value.isEmpty())
    }

    @Test
    fun resetFlagsAuth_reiniciaBanderasDeRegistroYRecuperacion() {
        viewModel.resetFlagsAuth()

        assertFalse(viewModel.registroExitoso.value)
        assertFalse(viewModel.recuperacionExitosa.value)
        assertNull(viewModel.mensajeExito.value)
    }
}