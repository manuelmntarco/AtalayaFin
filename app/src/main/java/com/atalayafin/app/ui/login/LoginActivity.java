package com.atalayafin.app.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.atalayafin.app.MainActivity;
import com.atalayafin.app.R;
import com.atalayafin.app.repository.GestorSesion;
import com.atalayafin.app.ui.registro.RegistroActivity;

public class LoginActivity extends AppCompatActivity {

    // La pone MainActivity cuando el backend rechaza la sesion
    public static final String EXTRA_SESION_CADUCADA = "sesion_caducada";

    private EditText etEmail, etPassword;
    private Button btnEntrar;
    private TextView tvIrRegistro;
    private ProgressBar progressBar;
    private LoginViewModel viewModel;
    private GestorSesion gestorSesion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        gestorSesion = new GestorSesion(this);

        // Si ya hay sesión activa, ir directo a MainActivity
        if (gestorSesion.haySesion()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        // savedInstanceState es null solo la primera vez: no repite el aviso al girar la pantalla
        if (savedInstanceState == null
                && getIntent().getBooleanExtra(EXTRA_SESION_CADUCADA, false)) {
            Toast.makeText(this, R.string.login_sesion_caducada, Toast.LENGTH_LONG).show();
        }

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnEntrar = findViewById(R.id.btnEntrar);
        tvIrRegistro = findViewById(R.id.tvIrRegistro);
        progressBar = findViewById(R.id.progressBar);

        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        viewModel.getUsuarioLogueado().observe(this, usuario -> {
            gestorSesion.guardarSesion(
                    usuario.getId(),
                    usuario.getNombre(),
                    usuario.getEmail(),
                    usuario.getToken()
            );
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        viewModel.getError().observe(this, mensaje -> {
            Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
        });

        viewModel.getCargando().observe(this, estaCargando -> {
            progressBar.setVisibility(estaCargando ? View.VISIBLE : View.GONE);
            btnEntrar.setEnabled(!estaCargando);
        });

        btnEntrar.setOnClickListener(v -> {
            viewModel.login(
                    etEmail.getText().toString(),
                    etPassword.getText().toString()
            );
        });

        // La tecla ✓ del teclado en la contraseña equivale a pulsar "Entrar"
        // (salvo si ya se está enviando, para no lanzar dos peticiones)
        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE && btnEntrar.isEnabled()) {
                btnEntrar.performClick();
                return true;
            }
            return false;
        });

        tvIrRegistro.setOnClickListener(v -> {
            startActivity(new Intent(this, RegistroActivity.class));
        });
    }
}