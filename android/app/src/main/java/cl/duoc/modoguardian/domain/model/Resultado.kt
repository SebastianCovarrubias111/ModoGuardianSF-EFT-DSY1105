package cl.duoc.modoguardian.domain.model

/**
 * Jerarquía de errores de la app (clase sellada = herencia + polimorfismo):
 * cada subtipo entrega su propio mensaje para el usuario.
 */
sealed class AppError(open val mensaje: String) {
    data object SinConexion : AppError("No hay conexión con el servidor. Revisa tu red e inténtalo de nuevo.")
    data object SesionExpirada : AppError("Tu sesión expiró. Vuelve a iniciar sesión.")
    data object SinPermiso : AppError("No tienes permisos para realizar esta acción.")
    data class NoEncontrado(override val mensaje: String = "El registro no existe.") : AppError(mensaje)
    data class Validacion(override val mensaje: String, val campos: Map<String, String> = emptyMap()) : AppError(mensaje)
    data class Servidor(val codigo: Int, override val mensaje: String) : AppError(mensaje)
    data class Desconocido(override val mensaje: String = "Ocurrió un error inesperado.") : AppError(mensaje)
}

/** Resultado de una operación de repositorio. */
sealed interface Resultado<out T> {
    data class Exito<T>(val datos: T) : Resultado<T>
    data class Error(val error: AppError) : Resultado<Nothing>
}

inline fun <T, R> Resultado<T>.map(transform: (T) -> R): Resultado<R> = when (this) {
    is Resultado.Exito -> Resultado.Exito(transform(datos))
    is Resultado.Error -> this
}

/** Estado genérico de pantallas con listas: carga, vacío, datos o error. */
sealed interface UiState<out T> {
    data object Cargando : UiState<Nothing>
    data object Vacio : UiState<Nothing>
    data class Exito<T>(val datos: T) : UiState<T>
    data class Error(val mensaje: String) : UiState<Nothing>
}
