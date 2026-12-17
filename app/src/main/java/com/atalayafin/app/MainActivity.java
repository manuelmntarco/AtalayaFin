package com.atalayafin.app;

// El contenedor principal. Aloja la barra de navegacion inferior y conecta las cuatro
// pestañas con sus pantallas.

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import com.atalayafin.app.network.ApiClient;
import com.atalayafin.app.repository.GestorSesion;
import com.atalayafin.app.ui.login.LoginActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Obtiene el NavController desde el FragmentContainerView
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        NavController navController = navHostFragment.getNavController();

        // Conecta la barra inferior con el NavController
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        NavigationUI.setupWithNavController(bottomNav, navController);

        // Si el backend rechaza el token de la sesion actual, vuelve al login
        GestorSesion gestorSesion = new GestorSesion(this);
        ApiClient.getTokenCaducado().observe(this, token -> {
            if (token != null && token.equals(gestorSesion.getToken())) {
                gestorSesion.cerrarSesion();
                startActivity(new Intent(this, LoginActivity.class)
                        .putExtra(LoginActivity.EXTRA_SESION_CADUCADA, true)
                        .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                | Intent.FLAG_ACTIVITY_CLEAR_TASK));
            }
        });
    }
}