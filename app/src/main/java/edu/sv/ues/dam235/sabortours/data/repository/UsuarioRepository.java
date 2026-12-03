package edu.sv.ues.dam235.sabortours.data.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import java.util.HashMap;
import java.util.Map;
import edu.sv.ues.dam235.sabortours.data.local.AppDatabase;
import edu.sv.ues.dam235.sabortours.data.local.Usuario;

public class UsuarioRepository {

    public interface Resultado {
        void ok();
        void error(String mensaje);
    }

    private final AppDatabase db;
    private final FirebaseFirestore fs = FirebaseFirestore.getInstance();

    public UsuarioRepository(Context context) {
        this.db = AppDatabase.get(context);
    }

    private static String uid() { return FirebaseAuth.getInstance().getUid(); }

    // Las pantallas leen solo de Room
    public LiveData<Usuario> usuario() {
        String uid = uid();
        return db.usuarioDao().observar(uid == null ? "" : uid);
    }

    /** Guarda nombre, teléfono y (solo si cambió) la foto. Necesita internet: no deja cambios a medias. */
    public void guardarPerfil(String nombre, String telefono, String fotoUrl,
                              boolean fotoCambiada, Resultado cb) {
        String uid = uid();
        if (uid == null) { cb.error("Tu sesión ya no es válida. Inicia sesión de nuevo."); return; }
        DocumentReference ref = fs.collection("usuarios").document(uid);

        fs.runTransaction(tx -> {
            DocumentSnapshot actual = tx.get(ref);   // leer exige conexión
            if (!actual.exists()) throw new IllegalStateException("No existe el perfil");
            Map<String, Object> cambios = new HashMap<>();
            cambios.put("nombre", nombre);
            cambios.put("telefono", telefono);
            if (fotoCambiada) cambios.put("fotoUrl", fotoUrl == null ? FieldValue.delete() : fotoUrl);
            tx.update(ref, cambios);
            return null;
        }).addOnSuccessListener(r -> {
            AppDatabase.io.execute(() -> {
                db.usuarioDao().actualizarDatos(uid, nombre, telefono);
                if (fotoCambiada) db.usuarioDao().actualizarFoto(uid, fotoUrl);
            });
            cb.ok();
        }).addOnFailureListener(e -> cb.error(mensajeFirestore(e)));
    }

    /** Pide la contraseña actual y envía un enlace de confirmación al correo nuevo. */
    public void cambiarCorreo(String nuevoCorreo, String password, Resultado cb) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.getEmail() == null) {
            cb.error("Tu sesión ya no es válida. Inicia sesión de nuevo.");
            return;
        }
        AuthCredential credencial = EmailAuthProvider.getCredential(user.getEmail(), password);
        user.reauthenticate(credencial)
                .addOnSuccessListener(v -> user.verifyBeforeUpdateEmail(nuevoCorreo)
                        .addOnSuccessListener(x -> cb.ok())
                        .addOnFailureListener(e -> cb.error(mensajeAuth(e))))
                .addOnFailureListener(e -> cb.error(e instanceof FirebaseAuthInvalidCredentialsException
                        ? "La contraseña no es correcta" : mensajeAuth(e)));
    }

    private static String mensajeFirestore(Exception e) {
        if (e instanceof FirebaseFirestoreException) {
            FirebaseFirestoreException.Code c = ((FirebaseFirestoreException) e).getCode();
            if (c == FirebaseFirestoreException.Code.UNAVAILABLE)
                return "Sin conexión. Guardar el perfil necesita internet.";
            if (c == FirebaseFirestoreException.Code.PERMISSION_DENIED)
                return "No tienes permiso para guardar estos cambios.";
        }
        return "No se pudo guardar el perfil. Intenta de nuevo.";
    }

    private static String mensajeAuth(Exception e) {
        if (e instanceof FirebaseNetworkException) return "Sin conexión a internet";
        if (e instanceof FirebaseAuthUserCollisionException) return "Ese correo ya pertenece a otra cuenta";
        return "No se pudo cambiar el correo. Intenta de nuevo.";
    }
}