package edu.sv.ues.dam235.sabortours.ui.negocio;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import edu.sv.ues.dam235.sabortours.R;
import edu.sv.ues.dam235.sabortours.util.Formatos;

public class FranjaAdapter extends RecyclerView.Adapter<FranjaAdapter.VH> {

    private List<String> horas = new ArrayList<>();
    private Map<String, Long> ocupados = new HashMap<>();
    private int capacidad = 20;

    public void setDatos(List<String> horas, Map<String, Long> ocupados, int capacidad) {
        this.horas = horas;
        this.ocupados = ocupados;
        this.capacidad = Math.max(1, capacidad);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_franja, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        String hora = horas.get(position);
        long oc = ocupados.containsKey(hora) ? ocupados.get(hora) : 0;
        boolean lleno = oc >= capacidad;

        h.tvHora.setText(Formatos.hora12(hora));
        h.barra.setMax(capacidad);
        h.barra.setProgress((int) Math.min(oc, capacidad));
        h.barra.setIndicatorColor(ContextCompat.getColor(h.itemView.getContext(),
                lleno ? R.color.sabor_red_text : R.color.sabor_green_dark));
        h.tvCupo.setText(lleno ? "Lleno" : oc + "/" + capacidad);
    }

    @Override
    public int getItemCount() { return horas.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvHora, tvCupo;
        LinearProgressIndicator barra;

        VH(@NonNull View v) {
            super(v);
            tvHora = v.findViewById(R.id.tvFranjaHora);
            tvCupo = v.findViewById(R.id.tvFranjaCupo);
            barra = v.findViewById(R.id.piFranja);
        }
    }
}