package cl.duoc.modoguardian.domain.validation

/**
 * Reglas de validación de formularios. Devuelven null si el valor es válido
 * o el mensaje de error que se muestra bajo el campo.
 * Son las mismas reglas que valida el backend con Bean Validation.
 */
object Validadores {

    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val TELEFONO = Regex("^\\+?\\d{8,12}$")
    private val RUT = Regex("^\\d{7,8}-[\\dkK]$")
    private val CODIGO = Regex("^\\d{6}$")

    fun nombre(valor: String): String? = when {
        valor.isBlank() -> "El nombre es obligatorio"
        valor.trim().length < 3 -> "Debe tener al menos 3 caracteres"
        valor.trim().length > 80 -> "Máximo 80 caracteres"
        else -> null
    }

    fun email(valor: String): String? = when {
        valor.isBlank() -> "El correo es obligatorio"
        !EMAIL.matches(valor.trim()) -> "Ingresa un correo válido"
        else -> null
    }

    fun password(valor: String): String? = when {
        valor.isEmpty() -> "La contraseña es obligatoria"
        valor.length < 8 -> "Debe tener al menos 8 caracteres"
        !valor.any { it.isUpperCase() } -> "Debe incluir una mayúscula"
        !valor.any { it.isLowerCase() } -> "Debe incluir una minúscula"
        !valor.any { it.isDigit() } -> "Debe incluir un número"
        else -> null
    }

    fun passwordLogin(valor: String): String? = if (valor.isEmpty()) "La contraseña es obligatoria" else null

    fun confirmacion(password: String, confirmacion: String): String? = when {
        confirmacion.isEmpty() -> "Confirma la contraseña"
        password != confirmacion -> "Las contraseñas no coinciden"
        else -> null
    }

    /** Teléfono opcional. */
    fun telefono(valor: String): String? =
        if (valor.isBlank() || TELEFONO.matches(valor.trim())) null else "Entre 8 y 12 dígitos (ej: 912345678)"

    /** RUT chileno con formato 12345678-9 y dígito verificador correcto (módulo 11). */
    fun rut(valor: String): String? {
        val v = valor.trim().replace(".", "")
        if (v.isBlank()) return "El RUT es obligatorio"
        if (!RUT.matches(v)) return "Formato: 12345678-9"
        val (cuerpo, dv) = v.split("-")
        return if (digitoVerificador(cuerpo) == dv.uppercase()) null else "El dígito verificador no es válido"
    }

    fun digitoVerificador(cuerpo: String): String {
        var suma = 0
        var multiplo = 2
        for (c in cuerpo.reversed()) {
            suma += c.digitToInt() * multiplo
            multiplo = if (multiplo == 7) 2 else multiplo + 1
        }
        return when (val r = 11 - (suma % 11)) {
            11 -> "0"
            10 -> "K"
            else -> r.toString()
        }
    }

    fun obligatorio(valor: String, campo: String): String? =
        if (valor.isBlank()) "$campo es obligatorio" else null

    fun descripcion(valor: String): String? = when {
        valor.isBlank() -> "La descripción es obligatoria"
        valor.trim().length < 3 -> "Debe tener al menos 3 caracteres"
        valor.length > 255 -> "Máximo 255 caracteres"
        else -> null
    }

    fun monto(valor: String): String? {
        val n = valor.replace(".", "").replace(",", ".").toDoubleOrNull()
        return when {
            valor.isBlank() -> "El monto es obligatorio"
            n == null -> "Ingresa solo números"
            n < 1 -> "El monto debe ser mayor a 0"
            else -> null
        }
    }

    fun codigo(valor: String): String? = if (CODIGO.matches(valor.trim())) null else "El código tiene 6 dígitos"

    fun parsearMonto(valor: String): Double = valor.replace(".", "").replace(",", ".").toDouble()
}
