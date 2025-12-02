package com.example.apuntesapp;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apuntesapp.databinding.ActivityEditarNotaBinding;

public class EditarNotaActivity extends AppCompatActivity {

    private ActivityEditarNotaBinding binding;
    private RepositorioNotas repositorioNotas;
    private ModeloNota notaActual;
    private long idNota;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditarNotaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repositorioNotas = new RepositorioNotas(this);

        idNota = getIntent().getLongExtra("idNota", -1);
        if (idNota == -1) {
            Toast.makeText(this, "Error: nota no encontrada", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        cargarNota();
        configurarBotones();
    }

    private void cargarNota() {
        notaActual = repositorioNotas.obtenerNotaPorId(idNota);

        if (notaActual == null) {
            Toast.makeText(this, "Error al cargar nota", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.etTitulo.setText(notaActual.getTitulo());
        binding.etContenido.setText(notaActual.getContenidoTexto());
    }

    private void configurarBotones() {

        // GUARDAR CAMBIOS
        binding.btnGuardarCambios.setOnClickListener(v -> {

            String nuevoTitulo = binding.etTitulo.getText().toString().trim();
            String nuevoContenido = binding.etContenido.getText().toString().trim();

            if (nuevoTitulo.isEmpty()) {
                Toast.makeText(this, "El título no puede estar vacío", Toast.LENGTH_SHORT).show();
                return;
            }

            notaActual.setTitulo(nuevoTitulo);
            notaActual.setContenidoTexto(nuevoContenido);
            notaActual.setFechaModificacion(String.valueOf(System.currentTimeMillis()));

            int filas = repositorioNotas.actualizarNota(notaActual);

            if (filas > 0) {
                Toast.makeText(this, "Nota actualizada correctamente", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK); // Para refrescar DetalleNotaActivity
                finish();
            } else {
                Toast.makeText(this, "Error al actualizar la nota", Toast.LENGTH_SHORT).show();
            }
        });

        // CANCELAR
        binding.btnCancelar.setOnClickListener(v -> finish());
    }
}
