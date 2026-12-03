package edu.sv.ues.dam235.sabortours.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class NombresTest {

    @Test public void primerNombre() {
        assertEquals("José", Nombres.primerNombre("José Manuel Carballo Méndez"));
        assertEquals("ana", Nombres.primerNombre("  ana  "));
        assertEquals("", Nombres.primerNombre(null));
        assertEquals("", Nombres.primerNombre("   "));
    }

    @Test public void iniciales() {
        assertEquals("JM", Nombres.iniciales("José Manuel Carballo"));
        assertEquals("A", Nombres.iniciales("ana"));
        assertEquals("?", Nombres.iniciales(null));
    }

    @Test public void saludo() {
        assertEquals("¡Hola, Manu!", Nombres.saludo("Manu Carballo"));
        assertEquals("¡Hola!", Nombres.saludo(null));
    }
}