package edu.sv.ues.dam235.sabortours.ui.perfil;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import edu.sv.ues.dam235.sabortours.R;
import edu.sv.ues.dam235.sabortours.data.repository.UsuarioRepository;
import edu.sv.ues.dam235.sabortours.util.ImagenUtil;
import edu.sv.ues.dam235.sabortours.util.Nombres;
import edu.sv.ues.dam235.sabortours.util.Sesion;
import edu.sv.ues.dam235.sabortours.util.Tema;
import edu.sv.ues.dam235.sabortours.util.Validador;

public class PerfilFragment extends Fragment {

    private TextInputEditText etNombre, etTelefono;
    private TextView tvCorreo, tvIniciales, tvQuitarFoto, tvFotoInfo;
    private ShapeableImageView ivFoto;
    private MaterialButton btnFoto, btnGuardar;

    private UsuarioRepository repo;
    private String fotoActual = null;        // data URI de la foto (guardada o recién elegida)
    private boolean fotoCambiada = false;    // la foto solo se envía a Firestore si cambió
    private boolean cargado = false;         // los campos se llenan una sola vez, para no pisar lo que escribes

    private final ActivityResultLauncher<PickVisualMediaRequest> selectorFoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) procesarFoto(uri);
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_perfil, container, false);
        repo = new UsuarioRepository(requireContext());

        etNombre = v.findViewById(R.id.etPerfilNombre);
        etTelefono = v.findViewById(R.id.etPerfilTelefono);
        tvCorreo = v.findViewById(R.id.tvPerfilCorreo);
        tvIniciales = v.findViewById(R.id.tvPerfilIniciales);
        tvQuitarFoto = v.findViewById(R.id.tvPerfilQuitarFoto);
        tvFotoInfo = v.findViewById(R.id.tvPerfilFotoInfo);
        ivFoto = v.findViewById(R.id.ivPerfilFoto);
        btnFoto = v.findViewById(R.id.btnPerfilFoto);
        btnGuardar = v.findViewById(R.id.btnPerfilGuardar);

        // Room es la fuente de datos de la pantalla
        repo.usuario().observe(getViewLifecycleOwner(), u -> {
            if (u == null) return;
            tvCorreo.setText(u.correo);
            if (!cargado) {
                etNombre.setText(u.nombre);
                etTelefono.setText(u.telefono);
                fotoActual = u.fotoUrl;
                cargado = true;
            }
            mostrarAvatar();
        });

        btnFoto.setOnClickListener(x -> selectorFoto.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));
        tvQuitarFoto.setOnClickListener(x -> {
            fotoActual = null;
            fotoCambiada = true;
            tvFotoInfo.setText("Foto quitada. Pulsa Guardar cambios.");
            mostrarAvatar();
        });
        btnGuardar.setOnClickListener(x -> guardar());
        v.findViewById(R.id.btnCambiarCorreo).setOnClickListener(x -> dialogoCorreo());

        // Modo oscuro: la elección queda guardada y ya no depende del sistema
        MaterialSwitch swOscuro = v.findViewById(R.id.swModoOscuro);
        swOscuro.setChecked(Tema.esOscuro(requireContext()));
        swOscuro.setOnCheckedChangeListener((b, marcado) -> Tema.establecer(requireContext(), marcado));

        v.findViewById(R.id.btnCerrarSesion).setOnClickListener(x -> Sesion.cerrar(requireActivity()));
        return v;
    }

    private static String texto(TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    private void mostrarAvatar() {
        if (!isAdded() || getView() == null) return;
        boolean hayFoto = fotoActual != null;
        tvIniciales.setText(Nombres.iniciales(texto(etNombre)));
        ivFoto.setVisibility(hayFoto ? View.VISIBLE : View.GONE);
        tvQuitarFoto.setVisibility(hayFoto ? View.VISIBLE : View.GONE);
        if (hayFoto) Glide.with(this).load(fotoActual).into(ivFoto);
        else Glide.with(this).clear(ivFoto);
    }

    private void procesarFoto(Uri uri) {
        btnFoto.setEnabled(false);
        tvFotoInfo.setText("Procesando foto…");
        ImagenUtil.procesar(requireContext(), uri, new ImagenUtil.Resultado() {
            @Override public void ok(String dataUri, int bytes) {
                if (!isAdded() || getView() == null) return;
                fotoActual = dataUri;
                fotoCambiada = true;
                mostrarAvatar();
                tvFotoInfo.setText("✔ Foto lista (" + (bytes / 1024) + " KB). Pulsa Guardar cambios.");
                btnFoto.setEnabled(true);
            }
            @Override public void error(String mensaje) {
                if (!isAdded() || getView() == null) return;
                tvFotoInfo.setText("");
                btnFoto.setEnabled(true);
                Toast.makeText(getContext(), mensaje, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void guardar() {
        String nombre = texto(etNombre);
        String telefono = texto(etTelefono);

        if (!Validador.nombreValido(nombre)) { etNombre.setError("Escribe tu nombre (mínimo 3 letras)"); return; }
        if (!telefono.isEmpty() && !telefono.matches("[0-9+()\\s-]{8,20}")) {
            etTelefono.setError("Teléfono no válido (8 a 20 caracteres)");
            return;
        }

        btnGuardar.setEnabled(false);
        repo.guardarPerfil(nombre, telefono, fotoActual, fotoCambiada, new UsuarioRepository.Resultado() {
            @Override public void ok() {
                if (!isAdded() || getView() == null) return;
                fotoCambiada = false;
                tvFotoInfo.setText("");
                btnGuardar.setEnabled(true);
                mostrarAvatar();
                Toast.makeText(getContext(), "Perfil actualizado", Toast.LENGTH_SHORT).show();
            }
            @Override public void error(String mensaje) {
                if (!isAdded() || getView() == null) return;
                btnGuardar.setEnabled(true);
                Toast.makeText(getContext(), mensaje, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void dialogoCorreo() {
        View vista = getLayoutInflater().inflate(R.layout.dialog_cambiar_correo, null);
        TextInputEditText etNuevo = vista.findViewById(R.id.etNuevoCorreo);
        TextInputEditText etPass = vista.findViewById(R.id.etPasswordActual);

        AlertDialog dialogo = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Cambiar correo")
                .setView(vista)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Enviar enlace", null)   // se define abajo para no cerrar si hay error
                .create();
        dialogo.show();

        Button btnOk = dialogo.getButton(AlertDialog.BUTTON_POSITIVE);
        btnOk.setOnClickListener(x -> {
            String nuevo = texto(etNuevo);
            String pass = etPass.getText() == null ? "" : etPass.getText().toString();
            if (!Validador.correoValido(nuevo)) { etNuevo.setError("Correo no válido"); return; }
            if (pass.isEmpty()) { etPass.setError("Escribe tu contraseña actual"); return; }

            btnOk.setEnabled(false);
            repo.cambiarCorreo(nuevo, pass, new UsuarioRepository.Resultado() {
                @Override public void ok() {
                    dialogo.dismiss();
                    if (!isAdded()) return;
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle("Revisa tu correo")
                            .setMessage("Enviamos un enlace a " + nuevo + ". Ábrelo para confirmar el cambio. "
                                    + "Después, inicia sesión con el correo nuevo.")
                            .setPositiveButton("Entendido", null)
                            .show();
                }
                @Override public void error(String mensaje) {
                    btnOk.setEnabled(true);
                    if (isAdded()) Toast.makeText(getContext(), mensaje, Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}