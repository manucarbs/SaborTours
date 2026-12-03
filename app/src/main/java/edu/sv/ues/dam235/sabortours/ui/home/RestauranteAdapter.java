package edu.sv.ues.dam235.sabortours.ui.home;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import edu.sv.ues.dam235.sabortours.R;
import edu.sv.ues.dam235.sabortours.data.local.Restaurante;
import edu.sv.ues.dam235.sabortours.ui.DetalleRestauranteActivity;
import edu.sv.ues.dam235.sabortours.util.FiltroRestaurantes;
import edu.sv.ues.dam235.sabortours.util.Ubicacion;

public class RestauranteAdapter extends RecyclerView.Adapter<RestauranteAdapter.ViewHolder> {

    private List<Restaurante> lista = new ArrayList<>();
    private final boolean compacto;   // true: tarjetas pequeñas para la cuadrícula de Explorar

    public RestauranteAdapter() { this(false); }

    public RestauranteAdapter(boolean compacto) { this.compacto = compacto; }

    public void setLista(List<Restaurante> nueva) {
        this.lista = nueva;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = compacto ? R.layout.item_restaurante_compacto : R.layout.item_restaurante;
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Restaurante r = lista.get(position);
        String tipo = r.tipoComida != null && !r.tipoComida.isEmpty() ? r.tipoComida : r.categoria;

        h.tvNombre.setText(r.nombre);
        h.tvDestacado.setVisibility(FiltroRestaurantes.pesoPlan(r) > 0 ? View.VISIBLE : View.GONE);
        h.tvCategoria.setText(compacto ? tipo : tipo + " · " + r.precio);

        // Calificación: en la tarjeta compacta, texto corto
        if (r.numResenas == 0) {
            h.tvRating.setText(compacto ? "Sin reseñas" : "Sin reseñas aún");
        } else if (compacto) {
            h.tvRating.setText(String.format(Locale.US, "%.1f (%d)", r.rating, r.numResenas));
        } else {
            h.tvRating.setText(String.format(Locale.US, "%.1f · %d %s", r.rating, r.numResenas,
                    r.numResenas == 1 ? "reseña" : "reseñas"));
        }

        Double km = Ubicacion.distanciaKm(r.latitud, r.longitud);
        if (km != null) {
            h.tvDistancia.setText(compacto ? km + " km" : km + " km de distancia");
            h.tvDistancia.setVisibility(View.VISIBLE);
        } else {
            h.tvDistancia.setVisibility(View.GONE);
        }

        // Sin foto no hay recuadro gris: el espacio de la imagen solo existe si hay foto
        boolean hayFoto = r.imagenUrl != null && !r.imagenUrl.isEmpty();
        h.ivImagen.setVisibility(hayFoto ? View.VISIBLE : View.GONE);
        if (hayFoto) Glide.with(h.itemView.getContext()).load(r.imagenUrl).into(h.ivImagen);
        else Glide.with(h.itemView.getContext()).clear(h.ivImagen);

        h.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), DetalleRestauranteActivity.class);
            intent.putExtra("id", r.id);   // el detalle lee todo lo demás de Room
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() { return lista.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImagen;
        TextView tvNombre, tvDestacado, tvCategoria, tvRating, tvDistancia;

        ViewHolder(@NonNull View v) {
            super(v);
            ivImagen = v.findViewById(R.id.ivRestaurante);
            tvNombre = v.findViewById(R.id.tvNombre);
            tvDestacado = v.findViewById(R.id.tvDestacado);
            tvCategoria = v.findViewById(R.id.tvCategoria);
            tvRating = v.findViewById(R.id.tvRating);
            tvDistancia = v.findViewById(R.id.tvDistancia);
        }
    }
}