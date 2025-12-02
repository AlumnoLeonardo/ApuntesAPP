package com.example.apuntesapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.example.apuntesapp.databinding.ActivityDetalleNotaBinding;

import java.io.File;

public class DetalleNotaActivity extends AppCompatActivity {

    private ActivityDetalleNotaBinding binding;
    private RepositorioNotas repositorioNotas;

    private long idNota;
    private ModeloNota notaActual;

    private static final int REQUEST_CAMARA = 2001;
    private File archivoFoto;

    // Launcher moderno para abrir cámara
    private final ActivityResultLauncher<Intent> lanzadorCamara =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {

                if (result.getResultCode() == RESULT_OK) {

                    if (archivoFoto != null && archivoFoto.exists()) {

                        // Cargar imagen a ImageView
                        Bitmap img = BitmapFactory.decodeFile(archivoFoto.getAbsolutePath());
                        binding.ivImagenNota.setImageBitmap(img);

                        // Guardar ruta en la nota
                        notaActual.setRutaImagen(archivoFoto.getAbsolutePath());
                        notaActual.setFechaModificacion(String.valueOf(System.currentTimeMillis()));

                        repositorioNotas.actualizarNota(notaActual);

                        Toast.makeText(this, "Imagen guardada correctamente", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetalleNotaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repositorioNotas = new RepositorioNotas(this);

        idNota = getIntent().getLongExtra("idNota", -1);
        if (idNota == -1) {
            finish();
            return;
        }

        cargarNota();
        configurarEventos();
    }

    // ---------------------------------------------------------------------------
    // CARGAR NOTA
    // ---------------------------------------------------------------------------
    private void cargarNota() {

        notaActual = repositorioNotas.obtenerNotaPorId(idNota);

        if (notaActual == null) {
            Toast.makeText(this, "No se encontró la nota", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.tvTituloNota.setText(notaActual.getTitulo());
        binding.tvContenidoNota.setText(notaActual.getContenidoTexto());
        binding.tvTranscripcionNota.setText(notaActual.getTranscripcionAudio());

        if (notaActual.getRutaImagen() != null) {
            File imgFile = new File(notaActual.getRutaImagen());
            if (imgFile.exists()) {
                Bitmap img = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                binding.ivImagenNota.setImageBitmap(img);
            }
        }
    }

    // ---------------------------------------------------------------------------
    // EVENTOS DE BOTONES
    // ---------------------------------------------------------------------------
    private void configurarEventos() {

        binding.btnTomarFoto.setOnClickListener(v -> pedirPermisoCamara());

        binding.btnExportarWord.setOnClickListener(v -> exportarWord());

        binding.btnEditarNota.setOnClickListener(v -> {
            Intent i = new Intent(this, EditarNotaActivity.class);
            i.putExtra("idNota", notaActual.getId());
            startActivity(i);
        });
    }

    // ---------------------------------------------------------------------------
    // PERMISOS DE CÁMARA
    // ---------------------------------------------------------------------------
    private void pedirPermisoCamara() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMARA);

        } else {
            abrirCamara();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {

        if (requestCode == REQUEST_CAMARA &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            abrirCamara();

        } else {
            Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show();
        }
    }

    // ---------------------------------------------------------------------------
    // ABRIR CÁMARA SI TIENE PERMISO
    // ---------------------------------------------------------------------------
    private void abrirCamara() {

        try {
            archivoFoto = crearArchivoImagen();

            if (archivoFoto == null) {
                Toast.makeText(this, "Error creando archivo para la foto", Toast.LENGTH_SHORT).show();
                return;
            }

            Uri fotoUri = FileProvider.getUriForFile(
                    this,
                    "com.example.apuntesapp.fileprovider",
                    archivoFoto
            );

            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, fotoUri);

            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

            lanzadorCamara.launch(intent);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al abrir cámara", Toast.LENGTH_SHORT).show();
        }
    }

    // Crear archivo donde se guardará la foto
    private File crearArchivoImagen() {

        File dir = getExternalFilesDir("imagenes_notas");
        if (!dir.exists()) dir.mkdirs();

        return new File(dir, "IMG_" + System.currentTimeMillis() + ".jpg");
    }

    // ---------------------------------------------------------------------------
    // EXPORTAR WORD
    // ---------------------------------------------------------------------------
    private void exportarWord() {

        if (notaActual == null) {
            Toast.makeText(this, "Error interno", Toast.LENGTH_SHORT).show();
            return;
        }

        AyudanteExportarWord.exportar(this, notaActual,
                new AyudanteExportarWord.CallbackExportacion() {
                    @Override
                    public void enExito(File archivoWord) {
                        Toast.makeText(DetalleNotaActivity.this,
                                "Archivo Word generado:\n" + archivoWord.getAbsolutePath(),
                                Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void enError(String mensaje) {
                        Toast.makeText(DetalleNotaActivity.this,
                                "Error: " + mensaje,
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
