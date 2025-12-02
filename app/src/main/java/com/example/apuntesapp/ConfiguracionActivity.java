package com.example.apuntesapp;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apuntesapp.databinding.ActivityConfiguracionBinding;

/**
 * ConfiguracionActivity
 * Ajustes generales de la aplicación.
 */
public class ConfiguracionActivity extends AppCompatActivity {

    private ActivityConfiguracionBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityConfiguracionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.switchBiometria.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // TODO: Guardar preferencia en SharedPreferences
            String mensaje = isChecked ? "Biometría habilitada" : "Biometría deshabilitada";
            Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
        });

        binding.btnLimpiarNotas.setOnClickListener(v -> {
            // TODO: Implementar limpieza real (borrar BD si el profe lo pide)
            Toast.makeText(this, "Función de limpieza (simulada)", Toast.LENGTH_SHORT).show();
        });
    }
}
