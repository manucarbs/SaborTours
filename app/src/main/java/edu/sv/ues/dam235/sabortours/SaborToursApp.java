package edu.sv.ues.dam235.sabortours;

import android.app.Application;
import edu.sv.ues.dam235.sabortours.util.Tema;

public class SaborToursApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Tema.aplicarGuardado(this);
    }
}