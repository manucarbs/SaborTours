package edu.sv.ues.dam235.sabortours.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import androidx.appcompat.app.AppCompatDelegate;

/** Modo oscuro: sigue al sistema hasta que el usuario elige; desde entonces manda su elección. */
public class Tema {

    private static final String PREFS = "preferencias";
    private static final String CLAVE = "modo_oscuro";   // si no existe, se sigue al sistema

    /** Se llama al arrancar la app. */
    public static void aplicarGuardado(Context c) {
        SharedPreferences p = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (!p.contains(CLAVE)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        } else {
            AppCompatDelegate.setDefaultNightMode(p.getBoolean(CLAVE, false)
                    ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        }
    }

    /** ¿Se está mostrando ahora el tema oscuro? (usar el contexto de una Activity) */
    public static boolean esOscuro(Context c) {
        int modo = c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return modo == Configuration.UI_MODE_NIGHT_YES;
    }

    /** Guarda la elección y cambia el tema al instante (la Activity se recrea sola). */
    public static void establecer(Context c, boolean oscuro) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(CLAVE, oscuro).apply();
        AppCompatDelegate.setDefaultNightMode(oscuro
                ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }
}