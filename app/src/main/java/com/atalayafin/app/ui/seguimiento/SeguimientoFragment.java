package com.atalayafin.app.ui.seguimiento;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.atalayafin.app.R;
import com.atalayafin.app.network.ApiClient;
import com.atalayafin.app.repository.GestorSesion;
import com.atalayafin.app.ui.login.LoginActivity;
import com.atalayafin.app.viewmodel.SeguimientoViewModel;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SeguimientoFragment extends Fragment {

    private RecyclerView recyclerSeguimiento;
    private LinearLayout layoutVacio;
    private ImageButton btnAnyadirFavorito;
    private ImageButton btnCerrarSesion;

    private SeguimientoViewModel viewModel;
    private SeguimientoAdapter adapter;
    private GestorSesion gestorSesion;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(
                R.layout.fragment_seguimiento, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Referencias a las vistas
        recyclerSeguimiento = view.findViewById(R.id.recyclerSeguimiento);
        layoutVacio         = view.findViewById(R.id.layoutVacio);
        btnAnyadirFavorito  = view.findViewById(R.id.btnAnyadirFavorito);
        btnCerrarSesion     = view.findViewById(R.id.btnCerrarSesion);

        gestorSesion = new GestorSesion(requireContext());

        // 2. Configura el RecyclerView
        configurarRecyclerView();

        // 3. Obtiene el ViewModel
        viewModel = new ViewModelProvider(this)
                .get(SeguimientoViewModel.class);

        // 4. Observa la lista de favoritos
        viewModel.getFavoritos().observe(getViewLifecycleOwner(),
                activos -> {
                    if (activos == null || activos.isEmpty()) {
                        recyclerSeguimiento.setVisibility(View.GONE);
                        layoutVacio.setVisibility(View.VISIBLE);
                    } else {
                        recyclerSeguimiento.setVisibility(View.VISIBLE);
                        layoutVacio.setVisibility(View.GONE);
                        adapter.actualizarLista(activos);
                    }
                });

        // 5. Observa mensajes de éxito
        viewModel.getMensaje().observe(getViewLifecycleOwner(),
                msg -> {
                    if (msg != null) {
                        Toast.makeText(getContext(), msg,
                                Toast.LENGTH_SHORT).show();
                    }
                });

        // 6. Observa mensajes de error
        viewModel.getError().observe(getViewLifecycleOwner(),
                err -> {
                    if (err != null) {
                        Toast.makeText(getContext(), err,
                                Toast.LENGTH_SHORT).show();
                    }
                });

        // 7. Pide los favoritos al backend
        viewModel.cargarFavoritos();

        // 8. Botón añadir favorito
        btnAnyadirFavorito.setOnClickListener(v -> abrirDialogoAnyadir());

        // 9. Botón cerrar sesión
        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());
    }

    private void configurarRecyclerView() {
        adapter = new SeguimientoAdapter(
                new ArrayList<>(),
                // Listener para eliminar
                activo -> viewModel.eliminarFavorito(activo.getId()),
                // Listener para abrir detalle
                this::abrirDetalle);

        recyclerSeguimiento.setAdapter(adapter);
        recyclerSeguimiento.setLayoutManager(
                new LinearLayoutManager(getContext()));
        recyclerSeguimiento.addItemDecoration(
                new DividerItemDecoration(
                        getContext(),
                        DividerItemDecoration.VERTICAL));
    }

    private void abrirDetalle(com.atalayafin.app.model.Activo activo) {
        // Empaquetar los datos del activo en un Bundle
        Bundle args = new Bundle();
        args.putString("idExterno",       activo.getId());
        args.putString("simbolo",         activo.getSimbolo());
        args.putString("nombre",          activo.getNombre());
        args.putFloat("precioActual",     (float) activo.getPrecioActual());
        args.putFloat("variacion24h",     (float) activo.getVariacion24h());
        args.putFloat("cambio24h",        (float) activo.getCambio24h());
        args.putFloat("maximo24h",        (float) activo.getMaximo24h());
        args.putFloat("minimo24h",        (float) activo.getMinimo24h());

        // Navegar a la pantalla de detalle pasando los argumentos
        androidx.navigation.Navigation
                .findNavController(requireView())
                .navigate(R.id.action_seguimiento_to_detalle, args);
    }

    private void abrirDialogoAnyadir() {
        AnyadirFavoritoDialog dialog = new AnyadirFavoritoDialog();

        // Cuando el usuario seleccione un activo, lo añadimos a favoritos
        dialog.setOnFavoritoSeleccionadoListener(idExterno -> {
            viewModel.anyadirFavorito(idExterno);
        });

        // Mostrar el diálogo
        dialog.show(getParentFragmentManager(), "AnyadirFavorito");
    }

    private void cerrarSesion() {
        String token = "Bearer " + gestorSesion.getToken();
        ApiClient.getUsuariosApi().logout(token).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call,
                                   @NonNull Response<Void> response) {
                finalizarSesionLocal();
            }

            @Override
            public void onFailure(@NonNull Call<Void> call,
                                  @NonNull Throwable t) {
                // Si falla la llamada, cerramos sesión local igualmente
                finalizarSesionLocal();
            }
        });
    }

    private void finalizarSesionLocal() {
        gestorSesion.cerrarSesion();
        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}