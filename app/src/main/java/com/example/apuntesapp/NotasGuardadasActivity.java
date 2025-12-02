package com.example.apuntesapp;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.apuntesapp.databinding.ActivityNotasGuardadasBinding;

import java.util.List;

/**
 * NotasGuardadasActivity
 * Muestra las notas almacenadas en la BD.
 */
public class NotasGuardadasActivity extends AppCompatActivity {

    private ActivityNotasGuardadasBinding binding;
    private RepositorioNotas repositorioNotas;
    private List<ModeloNota> listaNotas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNotasGuardadasBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repositorioNotas = new RepositorioNotas(this);

        configurarRecycler();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarNotas();
    }

    private void configurarRecycler() {
        binding.recyclerNotas.setLayoutManager(new LinearLayoutManager(this));
    }

    private void cargarNotas() {
        listaNotas = repositorioNotas.listarNotas();

        binding.recyclerNotas.setAdapter(
                new AdaptadorNotas(listaNotas, nota -> {
                    Intent intent = new Intent(this, DetalleNotaActivity.class);
                    intent.putExtra("idNota", nota.getId());
                    startActivity(intent);
                })
        );
    }
}
