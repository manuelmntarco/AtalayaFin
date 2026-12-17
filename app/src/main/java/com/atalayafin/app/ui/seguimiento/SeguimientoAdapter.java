package com.atalayafin.app.ui.seguimiento;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.atalayafin.app.R;
import com.atalayafin.app.model.Activo;
import com.atalayafin.app.ui.Formato;

import java.util.List;
import java.util.Locale;

public class SeguimientoAdapter extends
        RecyclerView.Adapter<SeguimientoAdapter.ActivoViewHolder> {

    // La lista de activos que va a mostrar el adaptador
    private List<Activo> listaActivos;

    // Interfaz para avisar al Fragment cuando el usuario
    // pulsa el botón de eliminar de un activo
    public interface OnEliminarClickListener {
        void onEliminarClick(Activo activo);
    }

    private OnEliminarClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Activo activo);
    }

    private OnItemClickListener itemClickListener;

    // Constructor: recibe la lista y el listener
    public SeguimientoAdapter(List<Activo> listaActivos,
                              OnEliminarClickListener eliminarListener,
                              OnItemClickListener itemClickListener) {
        this.listaActivos      = listaActivos;
        this.listener          = eliminarListener;
        this.itemClickListener = itemClickListener;
    }

    // Método para actualizar la lista desde fuera
    // Se llamará cuando lleguen datos nuevos del ViewModel
    public void actualizarLista(List<Activo> nuevaLista) {
        this.listaActivos = nuevaLista;
        notifyDataSetChanged();
    }

    // ── Los tres métodos obligatorios del adaptador ──────────

    // 1. Crea la vista de cada fila inflando el XML del item
    @NonNull
    @Override
    public ActivoViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                               int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_activo_seguimiento, parent, false);
        return new ActivoViewHolder(vista);
    }

    // 2. Rellena cada fila con los datos del activo correspondiente
    @Override
    public void onBindViewHolder(@NonNull ActivoViewHolder holder,
                                 int position) {
        Activo activo = listaActivos.get(position);
        holder.bind(activo, listener, itemClickListener);
    }

    // 3. Devuelve cuántos items tiene la lista
    @Override
    public int getItemCount() {
        return listaActivos != null ? listaActivos.size() : 0;
    }

    // ── ViewHolder: representa cada fila de la lista ─────────
    // Guarda las referencias a las vistas del item para no
    // tener que buscarlas cada vez (mejora el rendimiento)
    static class ActivoViewHolder extends RecyclerView.ViewHolder {

        TextView tvSimbolo;
        TextView tvNombre;
        TextView tvPrecio;
        TextView tvVariacion;
        Button btnEliminar;

        public ActivoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSimbolo   = itemView.findViewById(R.id.tvSimbolo);
            tvNombre    = itemView.findViewById(R.id.tvNombre);
            tvPrecio    = itemView.findViewById(R.id.tvPrecio);
            tvVariacion = itemView.findViewById(R.id.tvVariacion);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }

        // Rellena las vistas con los datos del activo
        public void bind(Activo activo,
                         OnEliminarClickListener eliminarListener,
                         OnItemClickListener itemClickListener) {

            String simbolo = activo.getSimbolo().toUpperCase(Locale.ROOT);
            tvSimbolo.setText(activo.isDeEjemplo()
                    ? itemView.getContext().getString(R.string.seguimiento_ejemplo, simbolo)
                    : simbolo);
            tvNombre.setText(activo.getNombre());
            tvPrecio.setText(Formato.precio(activo.getPrecioActual(), activo.getMoneda()));
            tvVariacion.setText(Formato.variacion(activo.getVariacion24h()));
            Formato.colorearVariacion(tvVariacion, activo.getVariacion24h());

            btnEliminar.setContentDescription(itemView.getContext().getString(
                    R.string.seguimiento_eliminar, activo.getNombre()));

            // Clic en el botón eliminar
            btnEliminar.setOnClickListener(v ->
                    eliminarListener.onEliminarClick(activo));

            // Clic en el item completo (cualquier parte salvo el botón)
            itemView.setOnClickListener(v ->
                    itemClickListener.onItemClick(activo));
        }
    }
}