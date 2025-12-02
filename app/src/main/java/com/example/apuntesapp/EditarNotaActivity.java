package com.example.apuntesapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apuntesapp.databinding.ActivityEditarNotaBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * EditarNotaActivity
 * Permite modificar una nota ya existente.
 */
public class EditarNotaActivity extends AppCompatActivity {

    private ActivityEditarNotaBinding binding;
    private RepositorioNotas repositorioNotas;
    private ModeloNota notaActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditarNotaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repositorioNotas = new RepositorioNotas(this);

        long idNota = getIntent().getLongExtra("idNota", -1);
        if (idNota == -1) {
            Toast.makeText(this, "ID de nota inválido", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        notaActual = repositorioNotas.obtenerNotaPorId(idNota);
        if (notaActual == null) {
            Toast.makeText(this, "Nota no encontrada", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        cargarDatosEnUI();

        binding.btnGuardarCambios.setOnClickListener(v -> guardarCambios());
    }

    private void cargarDatosEnUI() {
        binding.etTitulo.setText(notaActual.getTitulo());
        binding.etContenido.setText(notaActual.getContenidoTexto());
        // Ruta imagen/audio se manejarán en DetalleNotaActivity
    }

    private void guardarCambios() {
        String nuevoTitulo = binding.etTitulo.getText().toString().trim();
        String nuevoContenido = binding.etContenido.getText().toString().trim();

        if (TextUtils.isEmpty(nuevoTitulo)) {
            binding.etTitulo.setError("Ingrese un título");
            return;
        }

        notaActual.setTitulo(nuevoTitulo);
        notaActual.setContenidoTexto(nuevoContenido);
        notaActual.setFechaModificacion(obtenerFechaActual());

        int filas = repositorioNotas.editarNota(notaActual);

        if (filas > 0) {
            Toast.makeText(this, "Nota actualizada", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error al actualizar la nota", Toast.LENGTH_SHORT).show();
        }
    }

    private String obtenerFechaActual() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }
}
