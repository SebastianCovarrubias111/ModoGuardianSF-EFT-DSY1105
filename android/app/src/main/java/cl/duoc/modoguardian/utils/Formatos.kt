package cl.duoc.modoguardian.utils

import java.text.NumberFormat
import java.util.Locale

/** Formateo de datos para mostrar en pantalla (lógica pura, probada con JUnit). */
object Formatos {
    private val localeCl = Locale("es", "CL")

    fun clp(monto: Double): String = "$" + NumberFormat.getIntegerInstance(localeCl).format(Math.round(monto))

    fun indicador(valor: Double, unidad: String): String = when (unidad.lowercase()) {
        "porcentaje" -> String.format(localeCl, "%.1f %%", valor)
        "dólar" -> String.format(localeCl, "US$ %,.2f", valor)
        else -> String.format(localeCl, "$ %,.2f", valor)
    }

    fun coordenadas(lat: Double?, lng: Double?): String =
        if (lat == null || lng == null) "Sin ubicación" else String.format(Locale.US, "%.5f, %.5f", lat, lng)

    /** "2026-12-15T10:20:30.123" -> "15-12-2026 10:20" */
    fun fecha(iso: String?): String {
        if (iso.isNullOrBlank() || iso.length < 10) return "—"
        val (a, m, d) = iso.substring(0, 10).split("-").let { if (it.size == 3) it else return iso }
        val hora = if (iso.length >= 16) " " + iso.substring(11, 16) else ""
        return "$d-$m-$a$hora"
    }

    fun iniciales(nombre: String): String =
        nombre.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.take(2).joinToString("") { it.first().uppercase() }
            .ifEmpty { "?" }
}
