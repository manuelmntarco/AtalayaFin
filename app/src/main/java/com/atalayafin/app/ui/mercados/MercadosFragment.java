package com.atalayafin.app.ui.mercados;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.atalayafin.app.R;
import com.atalayafin.app.model.Activo;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class MercadosFragment extends Fragment {

    private MercadosViewModel viewModel;
    private MercadosAdapter adapter;
    private ProgressBar progressBar;
    private HorizontalScrollView scrollFiltros;
    private ChipGroup grupoFiltros;
    private List<Activo> listaCompleta = new ArrayList<>();

    public MercadosFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View vista = inflater.inflate(R.layout.fragment_mercados, container, false);

        progressBar = vista.findViewById(R.id.progressBar);
        scrollFiltros = vista.findViewById(R.id.scrollFiltros);
        RecyclerView recyclerView = vista.findViewById(R.id.recyclerActivos);
        grupoFiltros = vista.findViewById(R.id.grupoFiltros);

        adapter = new MercadosAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        adapter.setOnActivoClickListener(activo -> abrirDetalle(activo));

        viewModel = new ViewModelProvider(this).get(MercadosViewModel.class);

        cargarActivos();

        grupoFiltros.setOnCheckedStateChangeListener((grupo, marcados) -> aplicarFiltro());

        return vista;
    }

    private void abrirDetalle(Activo activo) {
        Bundle args = new Bundle();
        args.putString("idExterno",   activo.getId());
        args.putString("simbolo",     activo.getSimbolo());
        args.putString("nombre",      activo.getNombre());
        args.putFloat("precioActual", (float) activo.getPrecioActual());
        args.putFloat("variacion24h", (float) activo.getVariacion24h());
        args.putFloat("cambio24h",    (float) activo.getCambio24h());
        args.putFloat("maximo24h",    (float) activo.getMaximo24h());
        args.putFloat("minimo24h",    (float) activo.getMinimo24h());

        Navigation.findNavController(requireView())
                .navigate(R.id.action_mercados_to_detalle, args);
    }

    private void cargarActivos() {
        progressBar.setVisibility(View.VISIBLE);

        viewModel.obtenerActivos().observe(getViewLifecycleOwner(), activos -> {
            progressBar.setVisibility(View.GONE);

            if (activos != null) {
                listaCompleta = activos;
                aplicarFiltro();
            } else {
                Toast.makeText(getContext(),
                        "Error al cargar los datos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Muestra la lista segun el chip marcado. El aspecto del chip lo gestiona el ChipGroup
    private void aplicarFiltro() {
        int marcado = grupoFiltros.getCheckedChipId();
        List<Activo> filtrados = listaCompleta;

        if (marcado == R.id.chipGanadoras) {
            filtrados = listaCompleta.stream()
                    .filter(a -> a.getVariacion24h() > 0)
                    .sorted(Comparator.comparingDouble(Activo::getVariacion24h).reversed())
                    .collect(Collectors.toList());
        } else if (marcado == R.id.chipPerdedoras) {
            filtrados = listaCompleta.stream()
                    .filter(a -> a.getVariacion24h() < 0)
                    .sorted(Comparator.comparingDouble(Activo::getVariacion24h))
                    .collect(Collectors.toList());
        } else if (marcado == R.id.chipTopCap) {
            filtrados = listaCompleta.stream()
                    .sorted(Comparator.comparingLong(Activo::getCapitalizacion).reversed())
                    .collect(Collectors.toList());
        }

        adapter.setActivos(filtrados);

        // Deja el chip marcado a la vista
        View chip = grupoFiltros.findViewById(marcado);
        if (chip != null) {
            scrollFiltros.post(() -> scrollFiltros.smoothScrollTo(chip.getLeft(), 0));
        }
    }
}
