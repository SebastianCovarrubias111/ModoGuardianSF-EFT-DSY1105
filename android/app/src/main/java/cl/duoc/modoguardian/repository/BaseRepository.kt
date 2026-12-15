package cl.duoc.modoguardian.repository

import cl.duoc.modoguardian.data.network.dto.ErrorDto
import cl.duoc.modoguardian.domain.model.AppError
import cl.duoc.modoguardian.domain.model.Resultado
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Clase base abstracta de todos los repositorios (herencia).
 * Centraliza el manejo de excepciones de red y las traduce a [AppError].
 */
abstract class BaseRepository {

    private val gson = Gson()

    protected suspend fun <T> llamar(bloque: suspend () -> T): Resultado<T> =
        try {
            Resultado.Exito(bloque())
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            Resultado.Error(errorHttp(e.code(), e.response()?.errorBody()?.string()))
        } catch (e: IOException) {
            Resultado.Error(AppError.SinConexion)
        } catch (e: Exception) {
            Resultado.Error(AppError.Desconocido(e.message ?: "Ocurrió un error inesperado."))
        }

    /** Para respuestas DELETE (204 sin cuerpo) que retornan retrofit2.Response. */
    protected fun verificar(respuesta: retrofit2.Response<*>) {
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }

    internal fun errorHttp(codigo: Int, cuerpo: String?): AppError {
        val dto = try {
            cuerpo?.let { gson.fromJson(it, ErrorDto::class.java) }
        } catch (e: Exception) {
            null
        }
        val mensaje = dto?.mensaje
        return when (codigo) {
            400 -> AppError.Validacion(mensaje ?: "Datos inválidos", dto?.campos.orEmpty())
            401 -> if (mensaje.isNullOrBlank() || mensaje == "Debe iniciar sesión") AppError.SesionExpirada
                   else AppError.Servidor(401, mensaje)
            403 -> AppError.SinPermiso
            404 -> AppError.NoEncontrado(mensaje ?: "El registro no existe.")
            409 -> AppError.Validacion(mensaje ?: "El registro ya existe")
            else -> AppError.Servidor(codigo, mensaje ?: "Error del servidor ($codigo)")
        }
    }
}
