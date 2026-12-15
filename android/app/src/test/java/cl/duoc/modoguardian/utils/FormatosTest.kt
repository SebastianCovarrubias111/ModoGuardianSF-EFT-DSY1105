package cl.duoc.modoguardian.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatosTest {
    @Test fun clp() = assertEquals("$450.000", Formatos.clp(450000.0))
    @Test fun indicadores() {
        assertEquals("$ 38.000,50", Formatos.indicador(38000.5, "Pesos"))
        assertEquals("US$ 1,10", Formatos.indicador(1.1, "Dólar"))
        assertEquals("0,5 %", Formatos.indicador(0.5, "Porcentaje"))
    }
    @Test fun coordenadas() {
        assertEquals("Sin ubicación", Formatos.coordenadas(null, 1.0))
        assertEquals("-33.44890, -70.66930", Formatos.coordenadas(-33.4489, -70.6693))
    }
    @Test fun fecha() {
        assertEquals("15-12-2026 10:20", Formatos.fecha("2026-12-15T10:20:30.123"))
        assertEquals("15-12-2026", Formatos.fecha("2026-12-15"))
        assertEquals("—", Formatos.fecha(null))
        assertEquals("—", Formatos.fecha("abc"))
    }
    @Test fun iniciales() {
        assertEquals("SC", Formatos.iniciales("Sebastián  Covarrubias Pérez"))
        assertEquals("?", Formatos.iniciales("  "))
    }
}
