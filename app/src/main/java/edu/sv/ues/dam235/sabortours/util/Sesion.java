package edu.sv.ues.dam235.sabortours.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import edu.sv.ues.dam235.sabortours.data.local.AppDatabase;
import edu.sv.ues.dam235.sabortours.data.local.Usuario;
import edu.sv.ues.dam235.sabortours.ui.HomeActivity;
import edu.sv.ues.dam235.sabortours.ui.LoginActivity;
import edu.sv.ues.dam235.sabortours.ui.negocio.NegocioActivity;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class Sesion {

    // Convierte el documento de Firestore en un Usuario local
    public static Usuario deDocumento(String uid, DocumentSnapshot doc) {
        Usuario u = new Usuario();
        u.id = uid;
        u.nombre = doc.getString("nombre");
        u.correo = doc.getString("correo");
        u.telefono = doc.getString("telefono");
        u.rol = doc.getString("rol");
        u.fotoUrl = doc.getString("fotoUrl");
        return u;
    }

    // Guarda el perfil en Room y abre la pantalla que corresponde al rol
    public static void entrar(Activity a, Usuario u) {
        sincronizarCorreo(u);
        Context app = a.getApplicationContext();
        AppDatabase.io.execute(() -> {
            AppDatabase.get(app).usuarioDao().guardar(u);
            a.runOnUiThread(() -> irAInicio(a, u.rol));
        });
    }

    // Si el correo de Auth cambió (verifyBeforeUpdateEmail), se pone al día el perfil en Firestore
    private static void sincronizarCorreo(Usuario u) {
        FirebaseUser fu = FirebaseAuth.getInstance().getCurrentUser();
        if (fu == null || fu.getEmail() == null) return;
        if (u.correo != null && fu.getEmail().equalsIgnoreCase(u.correo)) return;
        u.correo = fu.getEmail();
        FirebaseFirestore.getInstance().collection("usuarios").document(u.id).update("correo", u.correo);
    }

    public static void irAInicio(Activity a, String rol) {
        Class<?> destino = "comerciante".equals(rol) ? NegocioActivity.class : HomeActivity.class;
        a.startActivity(new Intent(a, destino));
        a.finish();
    }

    public static void cerrar(Activity a) {
        Context app = a.getApplicationContext();
        FirebaseAuth.getInstance().signOut();
        AppDatabase.io.execute(() -> {
            AppDatabase.get(app).clearAllTables();   // no deja datos de este usuario en el teléfono
            a.runOnUiThread(() -> {
                Intent i = new Intent(a, LoginActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                a.startActivity(i);
            });
        });
    }
}