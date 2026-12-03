package edu.sv.ues.dam235.sabortours.ui.negocio;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.ListenerRegistration;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import edu.sv.ues.dam235.sabortours.R;
import edu.sv.ues.dam235.sabortours.data.local.Reserva;
import edu.sv.ues.dam235.sabortours.data.local.Restaurante;
import edu.sv.ues.dam235.sabortours.data.repository.ReservaRepository;
import edu.sv.ues.dam235.sabortours.data.repository.RestauranteRepository;
import edu.sv.ues.dam235.sabortours.util.Formatos;
import edu.sv.ues.dam235.sabortours.util.Franjas;

public class AdminReservasFragment extends Fragment {

    private ReservaRepository repo;
    private ListenerRegistration escucha;

    // Pestaña Horarios
    private View panelReservas, panelHorarios;
    private TextView tvResumen, tvEstado;
    private MaterialButton btnFecha;
    private FranjaAdapter franjaAdapter;
    private Restaurante restaurante;
    private String fechaIso = Formatos.hoyIso();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_reservas, container, false);
        repo = new ReservaRepository(requireContext());
        Context app = requireContext().getApplicationContext();

        panelReservas = view.findViewById(R.id.panelReservas);
        panelHorarios = view.findViewById(R.id.panelHorarios);

        // ---------- Reservaciones ----------
        RecyclerView rv = view.findViewById(R.id.rvReservasNegocio);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        ReservaNegocioAdapter adapter = new ReservaNegocioAdapter(new ReservaNegocioAdapter.Acciones() {
            @Override
            public void aceptar(Reserva r) {
                repo.cambiarEstado(r.id, "aceptada", resultado(app, "Reserva aceptada"));
            }

            @Override
            public void rechazar(Reserva r) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Rechazar reserva")
                        .setMessage("¿Rechazar la reserva de " + r.clienteNombre + "? El lugar quedará libre otra vez.")
                        .setPositiveButton("Rechazar", (d, w) ->
                                repo.cambiarEstado(r.id, "rechazada", resultado(app, "Reserva rechazada")))
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });
        rv.setAdapter(adapter);

        View tvVacio = view.findViewById(R.id.tvSinReservasNegocio);
        repo.proximasDeMiNegocio().observe(getViewLifecycleOwner(), lista -> {
            adapter.setLista(lista);
            tvVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
        });

        // ---------- Horarios ----------
        tvResumen = view.findViewById(R.id.tvHorarioResumen);
        tvEstado = view.findViewById(R.id.tvHorarioEstado);
        btnFecha = view.findViewById(R.id.btnHorarioFecha);
        RecyclerView rvFranjas = view.findViewById(R.id.rvFranjas);
        rvFranjas.setLayoutManager(new LinearLayoutManager(getContext()));
        franjaAdapter = new FranjaAdapter();
        rvFranjas.setAdapter(franjaAdapter);

        btnFecha.setText(Formatos.fechaBonita(fechaIso));
        btnFecha.setOnClickListener(v -> elegirFecha());
        view.findViewById(R.id.btnHorarioActualizar).setOnClickListener(v -> cargarFranjas());

        String uid = FirebaseAuth.getInstance().getUid();
        if (uid != null) {
            new RestauranteRepository(requireContext()).restaurante(uid)
                    .observe(getViewLifecycleOwner(), r -> {
                        restaurante = r;
                        mostrarResumen();
                        if (panelHorarios.getVisibility() == View.VISIBLE) cargarFranjas();
                    });
        }

        // ---------- Selector de pestañas ----------
        MaterialButtonToggleGroup toggle = view.findViewById(R.id.toggleAdmin);
        toggle.addOnButtonCheckedListener((g, id, marcado) -> {
            if (!marcado) return;
            boolean horarios = id == R.id.btnAdminHorarios;
            panelReservas.setVisibility(horarios ? View.GONE : View.VISIBLE);
            panelHorarios.setVisibility(horarios ? View.VISIBLE : View.GONE);
            if (horarios) cargarFranjas();
        });
        toggle.check(R.id.btnAdminReservas);

        return view;
    }

    // Mientras la pantalla está a la vista, las reservas nuevas llegan solas
    @Override
    public void onStart() {
        super.onStart();
        escucha = repo.escucharReservasDeMiNegocio();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (escucha != null) { escucha.remove(); escucha = null; }
    }

    // ---------- Pestaña Horarios ----------

    private void mostrarResumen() {
        if (restaurante == null) return;
        tvResumen.setText("Horario: " + Formatos.hora12(restaurante.apertura) + " a "
                + Formatos.hora12(restaurante.cierre)
                + "\nCapacidad por franja: " + restaurante.capacidad + " personas"
                + "\nPara cambiarlo, ve a Configuración.");
    }

    private void elegirFecha() {
        MaterialDatePicker<Long> selector = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Fecha a consultar")
                .setSelection(utcDeIso(fechaIso))
                .build();
        selector.addOnPositiveButtonClickListener(millis -> {
            fechaIso = isoDeUtc(millis);
            btnFecha.setText(Formatos.fechaBonita(fechaIso));
            cargarFranjas();
        });
        selector.show(getParentFragmentManager(), "fechaHorarios");
    }

    private void cargarFranjas() {
        if (restaurante == null) return;
        int capacidad = restaurante.capacidad;
        List<String> franjas = Franjas.generar(restaurante.apertura, restaurante.cierre, fechaIso);

        if (franjas.isEmpty()) {
            franjaAdapter.setDatos(franjas, new HashMap<>(), capacidad);
            tvEstado.setText("No hay franjas para esta fecha.");
            return;
        }

        tvEstado.setText("Consultando…");
        String consultada = fechaIso;
        repo.cuposDelDia(restaurante.id, consultada, mapa -> {
            if (!isAdded() || !consultada.equals(fechaIso)) return;   // cambió de fecha mientras tanto
            if (mapa == null) {
                tvEstado.setText("Sin conexión: no se pudo consultar la ocupación.");
                return;
            }
            tvEstado.setText("Personas reservadas por franja de 30 minutos");
            franjaAdapter.setDatos(franjas, mapa, capacidad);
        });
    }

    // El selector de fechas trabaja en UTC a medianoche
    private static String isoDeUtc(long millisUtc) {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.format(new Date(millisUtc));
    }

    private static long utcDeIso(String iso) {
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            f.setTimeZone(TimeZone.getTimeZone("UTC"));
            return f.parse(iso).getTime();
        } catch (ParseException e) {
            return MaterialDatePicker.todayInUtcMilliseconds();
        }
    }

    private static ReservaRepository.Resultado resultado(Context app, String mensajeOk) {
        return new ReservaRepository.Resultado() {
            @Override public void ok() { Toast.makeText(app, mensajeOk, Toast.LENGTH_SHORT).show(); }
            @Override public void error(String mensaje) { Toast.makeText(app, mensaje, Toast.LENGTH_LONG).show(); }
        };
    }
}