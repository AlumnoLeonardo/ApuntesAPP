package com.example.apuntesapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apuntesapp.databinding.ActivityRegistroUsuarioBinding;

/**
 * RegistroUsuarioActivity
 * Permite registrar un nuevo usuario (a futuro se puede guardar en SQLite).
 */
public class RegistroUsuarioActivity extends AppCompatActivity {

    private ActivityRegistroUsuarioBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegistroUsuarioBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnRegistrar.setOnClickListener(v -> registrarUsuario());
    }

    private void registrarUsuario() {
        String nombre = binding.etNombre.getText().toString().trim();
        String correo = binding.etCorreo.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirmacion = binding.etConfirmarPassword.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)) {
            binding.etNombre.setError("Ingrese su nombre");
            return;
        }

        if (TextUtils.isEmpty(correo)) {
            binding.etCorreo.setError("Ingrese su correo");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            binding.etPassword.setError("Ingrese una contraseña");
            return;
        }

        if (!password.equals(confirmacion)) {
            binding.etConfirmarPassword.setError("Las contraseñas no coinciden");
            return;
        }

        // TODO: Guardar usuario en BD o SharedPreferences
        Toast.makeText(this, "Usuario registrado (simulado)", Toast.LENGTH_SHORT).show();
        finish();
    }
}
