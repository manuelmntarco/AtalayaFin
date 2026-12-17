package com.atalayafin.app.ui.seguimiento;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.atalayafin.app.R;
import com.atalayafin.app.model.Activo;
import com.atalayafin.app.repository.ActivosRepository;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class AnyadirFavoritoDialog extends DialogFragment {

    // Vistas del layout
    private EditText etBuscar;
    private RecyclerView recyclerActivos;
    private TextView tvSinResultados;

    private ActivosDisponiblesAdapter adapter;
    private ActivosRepository repository;

    // Listener para avisar al Fragment cuando se selecciona un activo
    public interface OnFavoritoSeleccionadoListener {
        void onFavoritoSeleccionado(String idExterno);
    }

    private OnFavoritoSeleccionadoListener listener;

    public void setOnFavoritoSeleccionadoListener(
            OnFavoritoSeleccionadoListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View vista = getLayoutInflater().inflate(
                R.layout.dialogo_anyadir_favorito, null);

        // 1. Obtener referencias a las vistas
        etBuscar         = vista.findViewById(R.id.etBuscar);
        recyclerActivos  = vista.findViewById(R.id.recyclerActivos);
        tvSinResultados  = vista.findViewById(R.id.tvSinResultados);

        // 2. Inicializar el repositorio
        repository = new ActivosRepository(requireContext());

        // 3. Configurar la lista
        configurarRecyclerView();

        // 4. Configurar el campo de búsqueda
        configurarBuscador();

        // 5. Cargar los activos del backend
        cargarActivos();

        // El título, los botones y el fondo siguen el tema (claro u oscuro)
        return new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.anyadir_titulo)
                .setView(vista)
                .setNegativeButton(R.string.anyadir_cancelar, null)
                .create();
    }

    private void configurarRecyclerView() {
        adapter = new ActivosDisponiblesAdapter(
                new ArrayList<>(),
                this::seleccionarActivo);

        recyclerActivos.setAdapter(adapter);
        recyclerActivos.setLayoutManager(
                new LinearLayoutManager(getContext()));
    }

    private void configurarBuscador() {
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                adapter.filtrar(s.toString());
                actualizarVisibilidad();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void cargarActivos() {
        repository.obtenerActivos(new ActivosRepository.OnActivosListener() {
            @Override
            public void onExito(List<Activo> activos) {
                if (!isAdded()) return; // diálogo cerrado mientras carga
                adapter.actualizarLista(activos);
                actualizarVisibilidad();
            }

            @Override
            public void onError(String mensaje) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), mensaje,
                        Toast.LENGTH_SHORT).show();
                dismiss();
            }
        });
    }

    private void seleccionarActivo(Activo activo) {
        if (listener != null) {
            listener.onFavoritoSeleccionado(activo.getId());
        }
        dismiss();
    }

    private void actualizarVisibilidad() {
        if (adapter.estaVacia()) {
            recyclerActivos.setVisibility(View.GONE);
            tvSinResultados.setVisibility(View.VISIBLE);
        } else {
            recyclerActivos.setVisibility(View.VISIBLE);
            tvSinResultados.setVisibility(View.GONE);
        }
    }
}