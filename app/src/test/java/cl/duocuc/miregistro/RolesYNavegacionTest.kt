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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RolesYNavegacionTest {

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
    fun nombreDeRol_retornaNombreExactoSegunIdentificador() {
        assertEquals("Administrador", viewModel.nombreDeRol(1))
        assertEquals("Agente de Soporte", viewModel.nombreDeRol(2))
        assertEquals("Ejecutivo de Cobranza", viewModel.nombreDeRol(4))
        assertEquals("Usuario Final", viewModel.nombreDeRol(3))
        assertEquals("Usuario Final", viewModel.nombreDeRol(99))
    }

    @Test
    fun estadoInicial_sinSesionActiva_mantieneUsuarioNuloYRolCero() {
        assertNull(viewModel.usuarioActual.value)
        assertFalse(viewModel.loginExitoso.value)
        assertEquals(0, viewModel.obtenerRolActual())
    }

    @Test
    fun sesionBorrar_limpiaUsuarioCuotasHistorialYBanderasDeNavegacion() {
        viewModel.sesionBorrar()

        assertNull(viewModel.usuarioActual.value)
        assertTrue(viewModel.cuotasUsuario.value.isEmpty())
        assertTrue(viewModel.historialPagos.value.isEmpty())
        assertFalse(viewModel.loginExitoso.value)
        assertFalse(viewModel.registroExitoso.value)
        assertFalse(viewModel.recuperacionExitosa.value)
        assertEquals(0, viewModel.obtenerRolActual())
    }

    @Test
    fun ejecutarLogin_conCamposVacios_bloqueaNavegacionYActivaErrores() {
        viewModel.ejecutarLogin(rut = "", contrasena = "")

        assertFalse(viewModel.loginExitoso.value)
        assertNull(viewModel.usuarioActual.value)
        assertEquals(
            "El RUT es obligatorio. Ingrésalo con guión y dígito verificador (ej: 12345678-9).",
            viewModel.errorRut.value
        )
        assertEquals(
            "Debes ingresar tu contraseña para continuar.",
            viewModel.errorPassword.value
        )
    }
}