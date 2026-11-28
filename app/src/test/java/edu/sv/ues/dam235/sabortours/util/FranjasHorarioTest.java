package edu.sv.ues.dam235.sabortours.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;

public class FranjasHorarioTest {

    private static final String FUTURA = "2099-01-01";   // no es "hoy": no se descartan franjas pasadas

    @Test public void horarioNormalTermina_UnaHoraAntesDelCierre() {
        List<String> f = Franjas.generar("09:00", "21:00", FUTURA);
        assertEquals("09:00", f.get(0));
        assertEquals("20:00", f.get(f.size() - 1));
        assertEquals(23, f.size());
    }

    @Test public void cierreAMedianocheNoPasaDeLas23() {
        List<String> f = Franjas.generar("16:00", "00:00", FUTURA);
        assertEquals("16:00", f.get(0));
        assertEquals("23:00", f.get(f.size() - 1));
        assertEquals(15, f.size());
    }

    @Test public void cierreDeMadrugadaLlegaHastaLas2330() {
        List<String> f = Franjas.generar("18:00", "02:00", FUTURA);
        assertEquals("23:30", f.get(f.size() - 1));
        assertEquals(12, f.size());
    }

    @Test public void aMinConvierteHoras() {
        assertEquals(0, Horario.aMin("00:00"));
        assertEquals(1170, Horario.aMin("19:30"));
        assertEquals(0, Horario.aMin(null));
        assertEquals(0, Horario.aMin("sin dos puntos"));
    }

    @Test public void hora12() {
        assertEquals("7:00 PM", Formatos.hora12("19:00"));
        assertEquals("12:00 AM", Formatos.hora12("00:00"));
        assertEquals("basura", Formatos.hora12("basura"));
    }

    @Test public void validadorNombreYPassword() {
        assertFalse(Validador.nombreValido("ab"));
        assertFalse(Validador.nombreValido("  ab "));
        assertTrue(Validador.nombreValido("Ana"));
        assertFalse(Validador.nombreValido(null));
        assertFalse(Validador.passwordValida("1234567"));
        assertTrue(Validador.passwordValida("12345678"));
        assertFalse(Validador.passwordValida(null));
    }
}