package cl.duoc.modoguardian.repository

import cl.duoc.modoguardian.data.network.aDominio
import cl.duoc.modoguardian.data.network.api.UsuariosApi
import cl.duoc.modoguardian.data.network.dto.CambiarRolRequest
import cl.duoc.modoguardian.data.network.dto.CrearUsuarioRequest
import cl.duoc.modoguardian.domain.model.Resultado
import cl.duoc.modoguardian.domain.model.Rol
import cl.duoc.modoguardian.domain.model.Usuario

/** Administración de usuarios y roles (ADMIN gestiona, SUPERVISOR solo consulta). */
class UsuarioRepository(private val api: UsuariosApi) : BaseRepository() {

    suspend fun listar(): Resultado<List<Usuario>> = llamar { api.listar().map { it.aDominio() } }

    suspend fun crear(nombre: String, email: String, password: String, telefono: String, rol: Rol): Resultado<Usuario> = llamar {
        api.crear(CrearUsuarioRequest(nombre.trim(), email.trim(), password, telefono.trim().ifBlank { null }, rol.name)).aDominio()
    }

    suspend fun cambiarRol(id: Long, rol: Rol, activo: Boolean): Resultado<Usuario> = llamar {
        api.cambiarRol(id, CambiarRolRequest(rol.name, activo)).aDominio()
    }

    suspend fun eliminar(id: Long): Resultado<Unit> = llamar { verificar(api.eliminar(id)) }
}
