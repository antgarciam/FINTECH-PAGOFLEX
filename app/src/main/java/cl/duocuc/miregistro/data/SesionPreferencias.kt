package cl.duocuc.miregistro.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SesionPreferencias(context: Context) {
    private val prefs: SharedPreferences? =
        context.getSharedPreferences("sesion_pagoflex", Context.MODE_PRIVATE)
    private val memoria = mutableMapOf<String, Any?>()

    fun guardarSesion(
        token: String,
        id: Long,
        nombre: String,
        correo: String,
        rut: String,
        ciudad: String,
        rolId: Int
    ) {
        if (prefs != null) {
            prefs.edit {
                putString("jwt_token", token)
                putLong("usuario_id", id)
                putString("usuario_nombre", nombre)
                putString("usuario_correo", correo)
                putString("usuario_rut", rut)
                putString("usuario_ciudad", ciudad)
                putInt("rol_usuario", rolId)
            }
        } else {
            memoria["jwt_token"] = token
            memoria["usuario_id"] = id
            memoria["usuario_nombre"] = nombre
            memoria["usuario_correo"] = correo
            memoria["usuario_rut"] = rut
            memoria["usuario_ciudad"] = ciudad
            memoria["rol_usuario"] = rolId
        }
    }

    fun actualizarDatosLocales(nombre: String, correo: String, ciudad: String) {
        if (prefs != null) {
            prefs.edit {
                putString("usuario_nombre", nombre)
                putString("usuario_correo", correo)
                putString("usuario_ciudad", ciudad)
            }
        } else {
            memoria["usuario_nombre"] = nombre
            memoria["usuario_correo"] = correo
            memoria["usuario_ciudad"] = ciudad
        }
    }

    fun leerToken(): String? =
        prefs?.getString("jwt_token", null) ?: memoria["jwt_token"] as? String

    fun leerUsuarioId(): Long =
        prefs?.getLong("usuario_id", 0L) ?: (memoria["usuario_id"] as? Long ?: 0L)

    fun leerNombre(): String =
        prefs?.getString("usuario_nombre", "") ?: (memoria["usuario_nombre"] as? String ?: "")

    fun leerCorreo(): String =
        prefs?.getString("usuario_correo", "") ?: (memoria["usuario_correo"] as? String ?: "")

    fun leerRut(): String =
        prefs?.getString("usuario_rut", "") ?: (memoria["usuario_rut"] as? String ?: "")

    fun leerCiudad(): String =
        prefs?.getString("usuario_ciudad", "Santiago") ?: (memoria["usuario_ciudad"] as? String ?: "Santiago")

    fun leerRolId(): Int =
        prefs?.getInt("rol_usuario", 0) ?: (memoria["rol_usuario"] as? Int ?: 0)

    fun borrar() {
        prefs?.edit { clear() }
        memoria.clear()
    }
}