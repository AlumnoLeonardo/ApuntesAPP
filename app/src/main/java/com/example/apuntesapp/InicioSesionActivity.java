package com.example.apuntesapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apuntesapp.databinding.ActivityInicioSesionBinding;

/**
 * InicioSesionActivity
 * Pantalla de login de usuario.
 */
public class InicioSesionActivity extends AppCompatActivity {

    private ActivityInicioSesionBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInicioSesionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        configurarEventos();
    }

    private void configurarEventos() {
        binding.btnIniciarSesion.setOnClickListener(v -> intentarInicioSesion());
        binding.tvIrARegistro.setOnClickListener(v ->
                startActivity(new Intent(this, RegistroUsuarioActivity.class)));

        binding.btnBiometria.setOnClickListener(v ->
                startActivity(new Intent(this, BiometriaActivity.class)));
    }

    private void intentarInicioSesion() {
        String email = binding.etCorreo.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            binding.etCorreo.setError("Ingrese su correo");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            binding.etPassword.setError("Ingrese su contraseña");
            return;
        }

        // TODO: implementar autenticación real (SQLite / SharedPreferences)
        // Por ahora, simplemente permite entrar.
        Toast.makeText(this, "Inicio de sesión exitoso (simulado)", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, PrincipalActivity.class));
        finish();
    }
}
