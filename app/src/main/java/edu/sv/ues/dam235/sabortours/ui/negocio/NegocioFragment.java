package edu.sv.ues.dam235.sabortours.ui.negocio;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.ListenerRegistration;
import java.util.Locale;
import edu.sv.ues.dam235.sabortours.R;
import edu.sv.ues.dam235.sabortours.data.local.Producto;
import edu.sv.ues.dam235.sabortours.data.local.Reserva;
import edu.sv.ues.dam235.sabortours.data.repository.NegocioRepository;
import edu.sv.ues.dam235.sabortours.data.repository.ReservaRepository;
import edu.sv.ues.dam235.sabortours.data.repository.RestauranteRepository;

public class NegocioFragment extends Fragment {

    private ReservaRepository reservaRepo;
    private ListenerRegistration escucha;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_negocio, container, false);
        NegocioRepository repo = new NegocioRepository(requireContext());
        reservaRepo = new ReservaRepository(requireContext());

        // ---------- Productos ----------
        RecyclerView rv = view.findViewById(R.id.rvProductos);
        rv.setLayoutManager(new GridLayoutManager(getContext(), 2));
        ProductoNegocioAdapter adapter = new ProductoNegocioAdapter(new ProductoNegocioAdapter.Acciones() {
            @Override
            public void editar(Producto p) {
                Intent i = new Intent(requireContext(), ProductoFormActivity.class);
                i.putExtra("id", p.id);
                i.putExtra("nombre", p.nombre);
                i.putExtra("descripcion", p.descripcion);
                i.putExtra("precio", p.precio);
                i.putExtra("disponible", p.disponible);
                startActivity(i);
            }

            @Override
            public void eliminar(Producto p) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Eliminar producto")
                        .setMessage("¿Quieres quitar «" + p.nombre + "» de tu menú?")
                        .setPositiveButton("Eliminar", (d, w) -> repo.eliminarProducto(p))
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });
        rv.setAdapter(adapter);

        TextView tvProductos = view.findViewById(R.id.tvStatProductos);
        View tvVacio = view.findViewById(R.id.tvSinProductos);
        repo.misProductos().observe(getViewLifecycleOwner(), lista -> {
            adapter.setLista(lista);
            tvVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
            tvProductos.setText(String.valueOf(lista.size()));
        });

        // ---------- Resumen del negocio (todo sale de Room) ----------
        TextView tvNombre = view.findViewById(R.id.tvNegocioNombre);
        TextView tvRating = view.findViewById(R.id.tvStatRating);
        TextView tvRatingEtiqueta = view.findViewById(R.id.tvStatRatingEtiqueta);
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid != null) {
            new RestauranteRepository(requireContext()).restaurante(uid)
                    .observe(getViewLifecycleOwner(), r -> {
                        if (r == null) return;
                        tvNombre.setText(r.nombre);
                        if (r.numResenas == 0) {
                            tvRating.setText("—");
                            tvRatingEtiqueta.setText("Sin reseñas");
                        } else {
                            tvRating.setText(String.format(Locale.US, "%.1f", r.rating));
                            tvRatingEtiqueta.setText(r.numResenas == 1 ? "1 reseña" : r.numResenas + " reseñas");
                        }
                    });
        }

        TextView tvReservas = view.findViewById(R.id.tvStatReservas);
        reservaRepo.proximasDeMiNegocio().observe(getViewLifecycleOwner(), lista -> {
            int pendientes = 0;
            for (Reserva r : lista) if ("pendiente".equals(r.estado)) pendientes++;
            tvReservas.setText(String.valueOf(pendientes));
        });

        view.findViewById(R.id.btnPublicarProducto).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ProductoFormActivity.class)));
        return view;
    }

    // Mientras la pantalla está a la vista, las reservas nuevas llegan solas
    @Override
    public void onStart() {
        super.onStart();
        escucha = reservaRepo.escucharReservasDeMiNegocio();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (escucha != null) { escucha.remove(); escucha = null; }
    }
}