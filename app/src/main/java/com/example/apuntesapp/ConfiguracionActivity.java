package com.example.apuntesapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apuntesapp.databinding.ActivityConfiguracionBinding;

public class ConfiguracionActivity extends AppCompatActivity {

    private ActivityConfiguracionBinding binding;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityConfiguracionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefs = getSharedPreferences("config", MODE_PRIVATE);

        cargarPreferencias();
        configurarEventos();
    }

    private void cargarPreferencias() {
        boolean biometriaActiva = prefs.getBoolean("biometria", false);
        binding.switchBiometria.setChecked(biometriaActiva);
    }

    private void configurarEventos() {

        // ACTIVAR / DESACTIVAR BIOMETRÍA
        binding.switchBiometria.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("biometria", isChecked).apply();
            Toast.makeText(this,
                    isChecked ? "Biometría habilitada" : "Biometría deshabilitada",
                    Toast.LENGTH_SHORT).show();
        });

        // LIMPIAR TODAS LAS NOTAS
        binding.btnLimpiarNotas.setOnClickListener(v -> {
            RepositorioNotas repo = new RepositorioNotas(this);
            int borradas = repo.eliminarTodas();  // requiere método que ya generamos
            Toast.makeText(this, "Notas eliminadas: " + borradas, Toast.LENGTH_SHORT).show();
        });
    }
}
