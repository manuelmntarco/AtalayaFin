package com.atalayafin.app.ui.mercados;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.atalayafin.app.R;
import com.atalayafin.app.model.Activo;
import com.atalayafin.app.ui.Formato;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MercadosAdapter extends RecyclerView.Adapter<MercadosAdapter.ActivoViewHolder> {

    private List<Activo> listaActivos = new ArrayList<>();

    public interface OnActivoClickListener {
        void onActivoClick(Activo activo);
    }

    private OnActivoClickListener listener;

    public void setOnActivoClickListener(OnActivoClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ActivoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_activo, parent, false);
        return new ActivoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ActivoViewHolder holder, int position) {
        Activo activo = listaActivos.get(position);

        holder.txtNombre.setText(activo.getNombre());
        holder.txtSimbolo.setText(activo.getSimbolo().toUpperCase(Locale.ROOT));
        holder.txtPrecio.setText(Formato.precio(activo.getPrecioActual(), activo.getMoneda()));
        holder.txtVariacion.setText(Formato.variacion(activo.getVariacion24h()));
        Formato.colorearVariacion(holder.txtVariacion, activo.getVariacion24h());

        Glide.with(holder.itemView.getContext())
                .load(activo.getImagenUrl())
                .circleCrop()
                .into(holder.imgLogo);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onActivoClick(activo);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaActivos.size();
    }

    public void setActivos(List<Activo> activos) {
        this.listaActivos = activos;
        notifyDataSetChanged();
    }

    static class ActivoViewHolder extends RecyclerView.ViewHolder {
        ImageView imgLogo;
        TextView txtNombre;
        TextView txtSimbolo;
        TextView txtPrecio;
        TextView txtVariacion;

        ActivoViewHolder(@NonNull View itemView) {
            super(itemView);
            imgLogo = itemView.findViewById(R.id.imgLogo);
            txtNombre = itemView.findViewById(R.id.txtNombre);
            txtSimbolo = itemView.findViewById(R.id.txtSimbolo);
            txtPrecio = itemView.findViewById(R.id.txtPrecio);
            txtVariacion = itemView.findViewById(R.id.txtVariacion);
        }
    }
}