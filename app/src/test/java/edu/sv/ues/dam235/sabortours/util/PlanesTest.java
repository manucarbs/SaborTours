package edu.sv.ues.dam235.sabortours.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PlanesTest {

    @Test public void pesosDeLosPlanes() {
        assertEquals(2, Planes.peso("premium"));
        assertEquals(1, Planes.peso("standard"));
        assertEquals(0, Planes.peso("basico"));
        assertEquals(0, Planes.peso(null));
    }

    @Test public void preciosEnCentavos() {
        assertEquals(999, Planes.centavos("premium"));
        assertEquals(499, Planes.centavos("standard"));
        assertEquals(0, Planes.centavos("basico"));
    }
}