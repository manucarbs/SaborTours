package edu.sv.ues.dam235.sabortours.util;

import java.util.Locale;

public class Nombres {

    /** "José Manuel Carballo" -> "José" */
    public static String primerNombre(String nombre) {
        if (nombre == null) return "";
        String limpio = nombre.trim();
        if (limpio.isEmpty()) return "";
        return limpio.split("\\s+")[0];
    }

    /** "José Manuel Carballo" -> "JM" (para el avatar sin foto) */
    public static String iniciales(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) return "?";
        String[] p = nombre.trim().split("\\s+");
        String res = p[0].substring(0, 1);
        if (p.length > 1) res += p[1].substring(0, 1);
        return res.toUpperCase(Locale.ROOT);
    }

    public static String saludo(String nombre) {
        String p = primerNombre(nombre);
        return p.isEmpty() ? "¡Hola!" : "¡Hola, " + p + "!";
    }
}