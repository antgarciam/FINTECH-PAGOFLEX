package com.example.pagoflex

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
class AutenticacionValidacionTest {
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
    fun validarRutChileno_conDigitoVerificadorValido_retornaTrue() {
        assertTrue(viewModel.validarRutChileno("27044812-7"))
        assertTrue(viewModel.validarRutChileno("11.111.111-1"))
        assertTrue(viewModel.validarRutChileno("15678432-K"))
        assertTrue(viewModel.validarRutChileno("15678432k"))
    }

    @Test
    fun validarRutChileno_conDigitoIncorrectoOFormatoInvalido_retornaFalse() {
        assertFalse(viewModel.validarRutChileno("27044812-0"))
        assertFalse(viewModel.validarRutChileno("12345678-9"))
        assertFalse(viewModel.validarRutChileno("1234567"))
        assertFalse(viewModel.validarRutChileno("abcdefgh-k"))
    }

    @Test
    fun normalizarRut_eliminaPuntosYFormateaConGuionYMayuscula() {
        assertEquals("27044812-7", viewModel.normalizarRut("27.044.812-7"))
        assertEquals("15678432-K", viewModel.normalizarRut("15678432k"))
    }

    @Test
    fun validarContrasena_evaluaLongitudMayusculaMinusculaNumeroYSimbolo() {
        assertNull(viewModel.validarContrasena("PagoFlex2026!"))

        assertNotNull(viewModel.validarContrasena("pagoflex2026"))
        assertNotNull(viewModel.validarContrasena("Ab1!"))
        assertNotNull(viewModel.validarContrasena("PAGOFLEX2026!"))
        assertNotNull(viewModel.validarContrasena("PagoFlex!"))

    }

    @Test
    fun ejecutarRegistro_conCorreoInvalido_activaErrorCorreoEnViewModel() {
        viewModel.ejecutarRegistro(
            nombre = "Ignacio Soto",
            rut = "27044812-7",
            correo = "Correo_sin_arroba.cl",
            ciudad = "Santiago",
            preguntaSeguridad = viewModel.preguntasSeguridad.first(),
            respuestaSeguridad = "Firulais",
            pass = "pagoFlex2026!",
            confirmPass = "pagoFlex2026!"
        )

        assertNotNull(viewModel.errorCorreo.value)
        assertNull(viewModel.errorRut.value)
        assertNull(viewModel.errorPassword.value)
    }



}
