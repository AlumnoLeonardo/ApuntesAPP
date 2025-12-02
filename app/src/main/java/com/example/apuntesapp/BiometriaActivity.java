package com.example.apuntesapp;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apuntesapp.databinding.ActivityBiometriaBinding;

/**
 * BiometriaActivity
 * Maneja la lógica de autenticación biométrica (huella / rostro).
 * En esta versión inicial solo dejamos preparado el botón para "simular".
 */
public class BiometriaActivity extends AppCompatActivity {

    private ActivityBiometriaBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBiometriaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnActivarBiometria.setOnClickListener(v -> activarBiometria());
        binding.btnAutenticarBiometria.setOnClickListener(v -> autenticarBiometria());
    }

    private void activarBiometria() {
        // TODO: Configurar almacenamiento de preferencia biométrica
        Toast.makeText(this, "Biometría activada (simulado)", Toast.LENGTH_SHORT).show();
    }

    private void autenticarBiometria() {
        // TODO: Implementar BiometricPrompt real.
        Toast.makeText(this, "Autenticación biométrica exitosa (simulada)", Toast.LENGTH_SHORT).show();
        // Podríamos redirigir al PrincipalActivity después
        // startActivity(new Intent(this, PrincipalActivity.class));
    }
}
