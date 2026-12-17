package com.atalayafin.app.ui.registro;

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

public class RegistroActivity extends AppCompatActivity {

    private EditText etNombre, etEmail, etPassword, etPassword2;
    private Button btnCrearCuenta;
    private TextView tvIrLogin;
    private ProgressBar progressBar;
    private RegistroViewModel viewModel;
    private GestorSesion gestorSesion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        gestorSesion = new GestorSesion(this);

        etNombre = findViewById(R.id.etNombre);
        etEmail = findViewById(R.id.etEmailRegistro);
        etPassword = findViewById(R.id.etPasswordRegistro);
        etPassword2 = findViewById(R.id.etPassword2);
        btnCrearCuenta = findViewById(R.id.btnCrearCuenta);
        tvIrLogin = findViewById(R.id.tvIrLogin);
        progressBar = findViewById(R.id.progressBarRegistro);

        viewModel = new ViewModelProvider(this).get(RegistroViewModel.class);

        viewModel.getUsuarioRegistrado().observe(this, usuario -> {
            gestorSesion.guardarSesion(
                    usuario.getId(),
                    usuario.getNombre(),
                    usuario.getEmail(),
                    usuario.getToken()
            );
            Toast.makeText(this, "Cuenta creada correctamente", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        viewModel.getError().observe(this, mensaje -> {
            Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
        });

        viewModel.getCargando().observe(this, estaCargando -> {
            progressBar.setVisibility(estaCargando ? View.VISIBLE : View.GONE);
            btnCrearCuenta.setEnabled(!estaCargando);
        });

        btnCrearCuenta.setOnClickListener(v -> {
            viewModel.registrar(
                    etNombre.getText().toString(),
                    etEmail.getText().toString(),
                    etPassword.getText().toString(),
                    etPassword2.getText().toString()
            );
        });

        // La tecla ✓ del teclado en el último campo equivale a pulsar "Crear cuenta"
        // (salvo si ya se está enviando, para no lanzar dos peticiones)
        etPassword2.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE && btnCrearCuenta.isEnabled()) {
                btnCrearCuenta.performClick();
                return true;
            }
            return false;
        });

        tvIrLogin.setOnClickListener(v -> {
            finish();
        });
    }
}