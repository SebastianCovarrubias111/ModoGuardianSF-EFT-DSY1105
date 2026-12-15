package cl.duoc.modoguardian.domain

import cl.duoc.modoguardian.domain.validation.Validadores
import org.junit.Assert.*
import org.junit.Test

class ValidadoresTest {

    @Test fun nombre() {
        assertNotNull(Validadores.nombre(""))
        assertNotNull(Validadores.nombre("Al"))
        assertNotNull(Validadores.nombre("a".repeat(81)))
        assertNull(Validadores.nombre("Sebastián Covarrubias"))
    }

    @Test fun email() {
        assertEquals("El correo es obligatorio", Validadores.email(" "))
        assertNotNull(Validadores.email("correo@"))
        assertNotNull(Validadores.email("sin-arroba.cl"))
        assertNull(Validadores.email("seba.cova@duocuc.cl"))
    }

    @Test fun passwordReglasCompletas() {
        assertEquals("La contraseña es obligatoria", Validadores.password(""))
        assertEquals("Debe tener al menos 8 caracteres", Validadores.password("Ab1"))
        assertEquals("Debe incluir una mayúscula", Validadores.password("abcdefg1"))
        assertEquals("Debe incluir una minúscula", Validadores.password("ABCDEFG1"))
        assertEquals("Debe incluir un número", Validadores.password("Abcdefgh"))
        assertNull(Validadores.password("Clave1234"))
        assertNotNull(Validadores.passwordLogin(""))
        assertNull(Validadores.passwordLogin("x"))
    }

    @Test fun confirmacion() {
        assertNotNull(Validadores.confirmacion("Clave1234", ""))
        assertEquals("Las contraseñas no coinciden", Validadores.confirmacion("Clave1234", "Clave12345"))
        assertNull(Validadores.confirmacion("Clave1234", "Clave1234"))
    }

    @Test fun telefonoOpcional() {
        assertNull(Validadores.telefono(""))
        assertNull(Validadores.telefono("+56912345678"))
        assertNotNull(Validadores.telefono("123"))
    }

    @Test fun rutConDigitoVerificador() {
        assertEquals("El RUT es obligatorio", Validadores.rut(""))
        assertEquals("Formato: 12345678-9", Validadores.rut("12345678"))
        assertNull(Validadores.rut("12.345.678-5"))
        assertEquals("El dígito verificador no es válido", Validadores.rut("12345678-9"))
        assertEquals("K", Validadores.digitoVerificador("10000013"))
        assertEquals("0", Validadores.digitoVerificador("10000004"))
        assertNull(Validadores.rut("10000013-k"))
    }

    @Test fun pedidoCampos() {
        assertNotNull(Validadores.descripcion(""))
        assertNotNull(Validadores.descripcion("ab"))
        assertNotNull(Validadores.descripcion("a".repeat(256)))
        assertNull(Validadores.descripcion("Caja"))
        assertNotNull(Validadores.monto(""))
        assertEquals("Ingresa solo números", Validadores.monto("abc"))
        assertEquals("El monto debe ser mayor a 0", Validadores.monto("0"))
        assertNull(Validadores.monto("15.000"))
        assertEquals(15000.0, Validadores.parsearMonto("15.000"), 0.0)
        assertNotNull(Validadores.obligatorio(" ", "Campo"))
        assertNull(Validadores.obligatorio("x", "Campo"))
    }

    @Test fun codigoRecuperacion() {
        assertNull(Validadores.codigo("123456"))
        assertNotNull(Validadores.codigo("12345"))
        assertNotNull(Validadores.codigo("abcdef"))
    }
}
