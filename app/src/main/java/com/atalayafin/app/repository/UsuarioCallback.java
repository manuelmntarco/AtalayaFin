package com.atalayafin.app.repository;

// Interfaz para que el repositorio avise exito o error tras login

import com.atalayafin.app.model.Usuario;

public interface UsuarioCallback {
    void onExito(Usuario usuario);
    void onError(String mensaje);
}