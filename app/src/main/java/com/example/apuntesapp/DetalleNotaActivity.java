package com.example.apuntesapp;

import android.Manifest;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.apuntesapp.databinding.ActivityDetalleNotaBinding;

import java.io.File;

/**
 * DetalleNotaActivity
 * Muestra la nota, permite tomar foto y exportar a Word.
 */
public class DetalleNotaActivity extends AppCompatActivity {

    private static final int REQ_CAMARA = 3001;

    private ActivityDetalleNotaBinding binding;
    private RepositorioNotas repositorioNotas;
    private ModeloNota notaActual;

    private final ActivityResultLauncher<Intent> camaraLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    String rutaFoto = CamaraUtil.getUltimaRutaFoto();
                    if (rutaFoto != null) {
                        notaActual.setRutaImagen(rutaFoto);
                        // Actualizar en BD
                        repositorioNotas.editarNota(notaActual);
                        mostrarImagen(rutaFoto);
                    }
                } else {
                    Toast.makeText(this, "Foto cancelada", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetalleNotaBinding.inflate(getLayoutInflater());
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

        binding.btnTomarFoto.setOnClickListener(v -> tomarFoto());
        binding.btnEditarNota.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditarNotaActivity.class);
            intent.putExtra("idNota", notaActual.getId());
            startActivity(intent);
        });

        binding.btnExportarWord.setOnClickListener(v -> exportarAWord());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar por si se editó la nota
        notaActual = repositorioNotas.obtenerNotaPorId(notaActual.getId());
        if (notaActual != null) {
            cargarDatosEnUI();
        }
    }

    private void cargarDatosEnUI() {
        binding.tvTituloNota.setText(notaActual.getTitulo());
        binding.tvContenidoNota.setText(notaActual.getContenidoTexto());
        binding.tvTranscripcionNota.setText(notaActual.getTranscripcionAudio());

        if (notaActual.getRutaImagen() != null && !notaActual.getRutaImagen().isEmpty()) {
            mostrarImagen(notaActual.getRutaImagen());
        }
    }

    private void mostrarImagen(String ruta) {
        File imgFile = new File(ruta);
        if (imgFile.exists()) {
            binding.ivImagenNota.setImageBitmap(
                    BitmapFactory.decodeFile(imgFile.getAbsolutePath())
            );
        }
    }

    private void tomarFoto() {
        if (!PermisosUtil.tienePermiso(this, Manifest.permission.CAMERA)) {
            PermisosUtil.solicitarPermiso(this, Manifest.permission.CAMERA, REQ_CAMARA);
            return;
        }
        try {
            Intent intentCamara = CamaraUtil.crearIntentCamara(this);
            if (intentCamara != null) {
                camaraLauncher.launch(intentCamara);
            } else {
                Toast.makeText(this, "No se pudo crear archivo de imagen", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al abrir la cámara", Toast.LENGTH_SHORT).show();
        }
    }

    private void exportarAWord() {
        AyudanteExportarWord.exportarNotaAWord(
                this,
                notaActual,
                new AyudanteExportarWord.CallbackExportacion() {
                    @Override
                    public void onExito(File archivoDocx) {
                        Toast.makeText(DetalleNotaActivity.this,
                                "Documento guardado en: " + archivoDocx.getAbsolutePath(),
                                Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onError(String mensajeError) {
                        Toast.makeText(DetalleNotaActivity.this,
                                "Error al exportar: " + mensajeError,
                                Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CAMARA) {
            if (PermisosUtil.todosLosPermisosConcedidos(grantResults)) {
                tomarFoto();
            } else {
                Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
