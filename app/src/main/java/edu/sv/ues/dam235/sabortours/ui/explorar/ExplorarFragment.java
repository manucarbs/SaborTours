package edu.sv.ues.dam235.sabortours.ui.explorar;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import edu.sv.ues.dam235.sabortours.R;
import edu.sv.ues.dam235.sabortours.data.local.Restaurante;
import edu.sv.ues.dam235.sabortours.data.repository.FavoritoRepository;
import edu.sv.ues.dam235.sabortours.data.repository.RestauranteRepository;
import edu.sv.ues.dam235.sabortours.ui.ChipsCategorias;
import edu.sv.ues.dam235.sabortours.ui.DetalleRestauranteActivity;
import edu.sv.ues.dam235.sabortours.ui.home.RestauranteAdapter;
import edu.sv.ues.dam235.sabortours.util.FiltroRestaurantes;
import edu.sv.ues.dam235.sabortours.util.Ubicacion;
import edu.sv.ues.dam235.sabortours.util.UbicacionGps;
import androidx.recyclerview.widget.GridLayoutManager;

public class ExplorarFragment extends Fragment {

    private List<Restaurante> todos = new ArrayList<>();
    private List<Restaurante> visibles = new ArrayList<>();   // los que pasan los filtros
    private RestauranteAdapter adapter;
    private RecyclerView rv;
    private View contenedorMapa;
    private TextView tvVacio;

    // Estado actual de los filtros
    private String categoria = "Todos";
    private String texto = "";
    private boolean ordenarPorRating = false;
    private boolean soloFavoritos = false;
    private Set<String> idsFav = new HashSet<>();

    // Vista de mapa (se crea la primera vez que se pide)
    private boolean verMapa = false;
    private GoogleMap gmap;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explorar, container, false);

        rv = view.findViewById(R.id.rvExplorar);
        rv.setLayoutManager(new GridLayoutManager(getContext(), 2));   // dos tarjetas por fila
        adapter = new RestauranteAdapter(true);                        // versión compacta
        rv.setAdapter(adapter);
        tvVacio = view.findViewById(R.id.tvVacio);
        contenedorMapa = view.findViewById(R.id.contenedorMapaExplorar);

        new RestauranteRepository(requireContext()).restaurantes()
                .observe(getViewLifecycleOwner(), lista -> {
                    todos = lista;
                    aplicar();
                });

        EditText etBuscar = view.findViewById(R.id.etBuscar);
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                texto = s.toString().trim();
                aplicar();
            }
        });

        ChipGroup grupo = view.findViewById(R.id.chipGroupCategorias);
        ChipsCategorias.llenar(grupo);
        grupo.setOnCheckedStateChangeListener((g, ids) -> {
            if (ids.isEmpty()) return;
            Chip chip = g.findViewById(ids.get(0));
            categoria = chip.getText().toString();
            aplicar();
        });

        Chip chipRating = view.findViewById(R.id.chipRating);
        chipRating.setOnCheckedChangeListener((b, marcado) -> {
            ordenarPorRating = marcado;
            aplicar();
        });

        FavoritoRepository favRepo = new FavoritoRepository(requireContext());
        favRepo.sincronizar();
        favRepo.idsFavoritos().observe(getViewLifecycleOwner(), ids -> {
            idsFav = new HashSet<>(ids);
            aplicar();
        });
        Chip chipFavoritos = view.findViewById(R.id.chipFavoritos);
        chipFavoritos.setOnCheckedChangeListener((b, marcado) -> {
            soloFavoritos = marcado;
            aplicar();
        });

        UbicacionGps.cambios().observe(getViewLifecycleOwner(), c -> aplicar());

        // Lista o mapa (al final, cuando todo lo demás ya existe)
        MaterialButtonToggleGroup vista = view.findViewById(R.id.toggleVista);
        vista.addOnButtonCheckedListener((g, id, marcado) -> {
            if (marcado) cambiarVista(id == R.id.btnVistaMapa);
        });
        vista.check(R.id.btnVistaLista);

        return view;
    }

    private void aplicar() {
        List<Restaurante> base = todos;
        if (soloFavoritos) {
            base = new ArrayList<>();
            for (Restaurante r : todos) if (idsFav.contains(r.id)) base.add(r);
        }
        List<Restaurante> res = FiltroRestaurantes.aplicar(base, categoria, texto, ordenarPorRating);
        visibles = res;
        adapter.setLista(res);
        tvVacio.setText(soloFavoritos && idsFav.isEmpty()
                ? "Aún no tienes favoritos. Toca el corazón en un restaurante."
                : todos.isEmpty() ? "Aún no hay restaurantes para mostrar" : "No encontramos resultados");
        tvVacio.setVisibility(res.isEmpty() ? View.VISIBLE : View.GONE);
        if (verMapa) pintarMarcadores();
    }

    // ---------- Lista / Mapa ----------

    private void cambiarVista(boolean mapa) {
        verMapa = mapa;
        rv.setVisibility(mapa ? View.GONE : View.VISIBLE);
        contenedorMapa.setVisibility(mapa ? View.VISIBLE : View.GONE);
        if (!mapa) return;
        if (gmap == null) crearMapa();
        else pintarMarcadores();
    }

    private void crearMapa() {
        SupportMapFragment fragmento = SupportMapFragment.newInstance();
        getChildFragmentManager().beginTransaction()
                .replace(R.id.contenedorMapaExplorar, fragmento)
                .commit();
        fragmento.getMapAsync(g -> {
            gmap = g;
            configurarMapa();
            pintarMarcadores();
        });
    }

    @SuppressLint("MissingPermission")
    private void configurarMapa() {
        gmap.getUiSettings().setZoomControlsEnabled(true);
        if (UbicacionGps.tienePermiso(requireContext())) gmap.setMyLocationEnabled(true);   // tu punto azul
        gmap.setOnInfoWindowClickListener(m -> {
            Object id = m.getTag();
            if (id instanceof String) {
                Intent i = new Intent(requireContext(), DetalleRestauranteActivity.class);
                i.putExtra("id", (String) id);
                startActivity(i);
            }
        });
    }

    private void pintarMarcadores() {
        if (gmap == null || !isAdded()) return;
        gmap.clear();

        LatLngBounds.Builder caja = new LatLngBounds.Builder();
        LatLng primero = null;
        int cuantos = 0;
        for (Restaurante r : visibles) {
            if (r.latitud == null || r.longitud == null) continue;   // sin ubicación: no se dibuja
            LatLng p = new LatLng(r.latitud, r.longitud);
            Marker m = gmap.addMarker(new MarkerOptions().position(p).title(r.nombre).snippet(resumen(r)));
            if (m != null) m.setTag(r.id);
            caja.include(p);
            if (primero == null) primero = p;
            cuantos++;
        }

        if (cuantos == 0) {
            gmap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(Ubicacion.lat, Ubicacion.lng), 13f));
        } else if (cuantos == 1) {
            gmap.moveCamera(CameraUpdateFactory.newLatLngZoom(primero, 15f));
        } else {
            try {
                gmap.moveCamera(CameraUpdateFactory.newLatLngBounds(caja.build(), 120));
            } catch (IllegalStateException mapaAunSinTamano) {
                gmap.moveCamera(CameraUpdateFactory.newLatLngZoom(primero, 13f));
            }
        }
    }

    private static String resumen(Restaurante r) {
        Double km = Ubicacion.distanciaKm(r.latitud, r.longitud);
        String valoracion = r.numResenas == 0 ? "Sin reseñas" : String.format(Locale.US, "%.1f", r.rating);
        return valoracion + (km == null ? "" : " · " + km + " km");
    }
}