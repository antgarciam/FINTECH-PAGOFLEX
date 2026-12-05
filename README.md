# PagoFlex (MiRegistro) - Aplicación Android con Microservicios

## 1. Nombre del Proyecto
**PagoFlex (MiRegistro)** - Aplicación móvil desarrollada en Android Studio (Kotlin) para la gestión de compromisos, cuotas, pagos y notificaciones, conectada a una arquitectura de microservicios en Spring Boot.

## 2. Integrantes
- [Anthuan García]
- [Damian Mondaca]

## 3. Funcionalidades
- **Autenticación segura:** Inicio de sesión, registro, recuperación y cambio de contraseña con JWT.
- **Gestión de Pagos:** Visualización de cuotas, creación de compromisos y pago de cuotas.
- **Gestión de Usuarios:** Listado, actualización y desactivación de usuarios.
- **Notificaciones:** Visualización de alertas y recordatorios.
- **Reportes:** Creación, listado y actualización de reportes.
- **Consumo de APIs:** Conexión a los microservicios a través de Retrofit y OkHttp.

## 4. Endpoints Utilizados (API Externa y Microservicios)
La aplicación consume los siguientes endpoints a través de la URL base del **API Gateway** (`https://xxtdr8q8-8080.brs.devtunnels.ms/`):

### Autenticación (`AuthApiService`)
- `POST /api/auth/login` - Inicio de sesión.
- `POST /api/auth/registro` - Registro de nuevos usuarios.
- `POST /api/auth/recuperar` - Recuperación de contraseña.
- `POST /api/auth/cambiar-clave` - Cambio de contraseña (requiere token Bearer).

### Usuarios (`UsuariosApiService`)
- `GET /api/ciudades` - Listado de ciudades disponibles.
- `GET /api/usuarios` - Listado de todos los usuarios.
- `PUT /api/usuarios/{id}` - Actualización de datos de un usuario.
- `DELETE /api/usuarios/{id}` - Desactivación de un usuario.

### Pagos (`PagosApiService`)
- `GET /api/pagos/cuotas/{usuarioId}` - Listado de cuotas por usuario.
- `POST /api/pagos/compromisos` - Creación de un nuevo compromiso de pago.
- `POST /api/pagos/pagar/{cuotaId}` - Pago de una cuota específica.
- `DELETE /api/pagos/compromisos/{id}` - Desactivación de un compromiso.

### Notificaciones (`NotificacionesApiService`)
- `GET /api/notificaciones/{usuarioId}` - Listado de notificaciones por usuario.

### Reportes (`ReportesApiService`)
- `GET /api/reportes` - Listado de todos los reportes.
- `POST /api/reportes` - Creación de un nuevo reporte.
- `PUT /api/reportes/{id}` - Actualización de un reporte.

## 5. Pasos para Ejecutar
1. **Backend (Microservicios):**
   - Abrir el proyecto de Spring Boot (VS Code / IntelliJ).
   - Iniciar el **Eureka Server** (puerto 8761).
   - Iniciar el **API Gateway** (puerto 8080) y los microservicios (`autenticacion`, `usuarios`, `pagos`, `notificaciones`, `reportes`).
   - Asegurarse de que la base de datos MySQL esté corriendo.
2. **Frontend (App Android):**
   - Abrir el proyecto en Android Studio.
   - Sincronizar Gradle (Sync Project with Gradle Files).
   - Ejecutar la app en un emulador o dispositivo físico.
   - (Opcional) Si se ejecuta en emulador y no se usa DevTunnels, cambiar la `BASE_URL` en `RetrofitClient.kt` a `http://10.0.2.2:8080/`.

## 6. Captura del APK Firmado y .jks
A continuación se muestra la captura de la carpeta de entrega con el APK firmado y la llave de firma (`.jks`):

![Captura APK y JKS](./captura_apk_jks.png)

---
**Nota:** El APK firmado (`app-release.apk`) y la llave (`pagoflex.jks`) se encuentran adjuntos en la carpeta de entrega. La llave fue generada con el alias `pagoflex`.