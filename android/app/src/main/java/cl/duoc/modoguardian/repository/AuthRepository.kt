package cl.duoc.modoguardian.repository

import cl.duoc.modoguardian.data.database.dao.SesionDao
import cl.duoc.modoguardian.data.network.TokenHolder
import cl.duoc.modoguardian.data.network.aDominio
import cl.duoc.modoguardian.data.network.aSesionEntity
import cl.duoc.modoguardian.data.network.api.UsuariosApi
import cl.duoc.modoguardian.data.network.dto.*
import cl.duoc.modoguardian.domain.model.Resultado
import cl.duoc.modoguardian.domain.model.Sesion
import cl.duoc.modoguardian.domain.model.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Autenticación contra ms-usuarios y persistencia de la sesión en Room. */
class AuthRepository(
    private val api: UsuariosApi,
    private val sesionDao: SesionDao,
    private val tokenHolder: TokenHolder,
    private val reloj: () -> Long = System::currentTimeMillis
) : BaseRepository() {

    val sesion: Flow<Sesion?> = sesionDao.observar().map { it?.aDominio() }

    /** Carga el token guardado en Room al abrir la app. Devuelve la sesión si existe. */
    suspend fun restaurarSesion(): Sesion? {
        val guardada = sesionDao.obtener()?.aDominio()
        tokenHolder.token = guardada?.token
        return guardada
    }

    suspend fun login(email: String, password: String): Resultado<Usuario> = llamar {
        guardarSesion(api.login(LoginRequest(email.trim(), password)))
    }

    suspend fun registrar(nombre: String, email: String, password: String, telefono: String): Resultado<Usuario> = llamar {
        guardarSesion(api.registro(RegistroRequest(nombre.trim(), email.trim(), password, telefono.trim().ifBlank { null })))
    }

    /** Paso 1 de recuperación: devuelve el código si el servidor lo expone (entorno académico sin SMTP). */
    suspend fun solicitarRecuperacion(email: String): Resultado<RecuperarResponse> = llamar {
        api.recuperar(RecuperarRequest(email.trim()))
    }

    suspend fun restablecer(email: String, codigo: String, passwordNueva: String): Resultado<String> = llamar {
        api.restablecer(RestablecerRequest(email.trim(), codigo.trim(), passwordNueva)).mensaje
    }

    suspend fun actualizarPerfil(nombre: String, telefono: String, passwordActual: String, passwordNueva: String): Resultado<Usuario> = llamar {
        val dto = api.actualizarPerfil(
            ActualizarPerfilRequest(nombre.trim(), telefono.trim().ifBlank { null },
                passwordActual.ifBlank { null }, passwordNueva.ifBlank { null })
        )
        sesionDao.obtener()?.let { sesionDao.guardar(it.copy(nombre = dto.nombre, telefono = dto.telefono, rol = dto.rol)) }
        dto.aDominio()
    }

    suspend fun cerrarSesion() {
        tokenHolder.token = null
        sesionDao.borrar()
    }

    private suspend fun guardarSesion(r: AuthResponse): Usuario {
        sesionDao.guardar(r.aSesionEntity(reloj()))
        tokenHolder.token = r.token
        return r.usuario.aDominio()
    }
}
