package edu.sv.ues.dam235.sabortours.util;

/** Planes de exposición del negocio y su precio de prueba. */
public class Planes {

    public static int peso(String plan) {
        if ("premium".equals(plan)) return 2;
        if ("standard".equals(plan)) return 1;
        return 0;
    }

    /** Precio del primer mes, en centavos de dólar. El plan básico es gratuito. */
    public static int centavos(String plan) {
        if ("premium".equals(plan)) return 999;
        if ("standard".equals(plan)) return 499;
        return 0;
    }

    public static String nombre(String plan) {
        if ("premium".equals(plan)) return "Premium";
        if ("standard".equals(plan)) return "Standard";
        return "Básico";
    }
}