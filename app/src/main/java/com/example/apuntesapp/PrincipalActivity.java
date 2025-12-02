package com.example.apuntesapp;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apuntesapp.databinding.ActivityPrincipalBinding;

/**
 * PrincipalActivity
 * Pantalla principal después del login/biometría.
 * Desde aquí el usuario navega a crear notas, ver notas, etc.
 */
public class PrincipalActivity extends AppCompatActivity {

    private ActivityPrincipalBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPrincipalBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        configurarEventos();
    }

    private void configurarEventos() {
        binding.btnNuevaNota.setOnClickListener(v ->
                startActivity(new Intent(this, NuevaNotaActivity.class)));

        // Estas Activities se implementarán en PARTE 2
        binding.btnNotasGuardadas.setOnClickListener(v ->
                startActivity(new Intent(this, NotasGuardadasActivity.class)));

        binding.btnGrabadoraVoz.setOnClickListener(v ->
                startActivity(new Intent(this, GrabadoraVozActivity.class)));

        binding.btnConfiguracion.setOnClickListener(v ->
                startActivity(new Intent(this, ConfiguracionActivity.class)));
    }
}
