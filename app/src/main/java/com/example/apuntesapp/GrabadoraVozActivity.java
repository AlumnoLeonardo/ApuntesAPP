package com.example.apuntesapp;

import android.Manifest;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Environment;
import android.os.SystemClock;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apuntesapp.databinding.ActivityGrabadoraVozBinding;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GrabadoraVozActivity extends AppCompatActivity {

    private static final int REQ_AUDIO = 2001;

    private ActivityGrabadoraVozBinding binding;
    private MediaRecorder mediaRecorder;
    private String rutaArchivoAudio;

    private boolean grabando = false;

    private RepositorioNotas repositorioNotas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGrabadoraVozBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repositorioNotas = new RepositorioNotas(this);

        configurarBotones();
    }

    private void configurarBotones() {

        // GRABAR / DETENER
        binding.btnGrabar.setOnClickListener(v -> {
            if (!grabando) {
                iniciarGrabacionConPermiso();
            } else {
                detenerGrabacion();
            }
        });

        // TRANSCRIBIR
        binding.btnTranscribir.setOnClickListener(v -> {
            if (rutaArchivoAudio == null) {
                Toast.makeText(this, "No hay audio grabado", Toast.LENGTH_SHORT).show();
                return;
            }
            transcribirAudio();
        });

        // GUARDAR NOTA
        binding.btnGuardarNota.setOnClickListener(v -> guardarNotaDesdeTranscripcion());

        // EXPORTAR
        binding.btnExportarWord.setOnClickListener(v -> exportarTranscripcionAWord());

        // ⭐ TRADUCIR
        binding.btnTraducir.setOnClickListener(v -> traducirTexto());
    }

    // ======== GRABACIÓN ========

    private void iniciarGrabacionConPermiso() {
        if (!PermisosUtil.tienePermiso(this, Manifest.permission.RECORD_AUDIO)) {
            PermisosUtil.solicitarPermiso(this, Manifest.permission.RECORD_AUDIO, REQ_AUDIO);
            return;
        }
        iniciarGrabacion();
    }

    private void iniciarGrabacion() {
        try {
            rutaArchivoAudio = crearRutaArchivoAudio();

            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            mediaRecorder.setOutputFile(rutaArchivoAudio);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);

            mediaRecorder.prepare();
            mediaRecorder.start();

            grabando = true;
            binding.btnGrabar.setText("Detener");
            binding.cronometro.setBase(SystemClock.elapsedRealtime());
            binding.cronometro.start();

            Toast.makeText(this, "Grabando audio...", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al iniciar grabación", Toast.LENGTH_SHORT).show();
        }
    }

    private void detenerGrabacion() {
        try {
            if (mediaRecorder != null) {
                mediaRecorder.stop();
                mediaRecorder.release();
                mediaRecorder = null;
            }

            grabando = false;
            binding.btnGrabar.setText("Grabar");
            binding.cronometro.stop();

            Toast.makeText(this, "Audio guardado:\n" + rutaArchivoAudio, Toast.LENGTH_LONG).show();

        } catch (RuntimeException e) {
            e.printStackTrace();
            Toast.makeText(this, "Grabación muy corta o error al detener", Toast.LENGTH_SHORT).show();
        }
    }

    private String crearRutaArchivoAudio() {
        File dir = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        if (dir == null) dir = getFilesDir();

        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());

        File audioFile = new File(dir, "APUNTE_AUDIO_" + timeStamp + ".3gp");
        return audioFile.getAbsolutePath();
    }

    // ======== TRANSCRIPCIÓN ========

    private void transcribirAudio() {

        GoogleTranscriptor transcriptor = new GoogleTranscriptor();

        Toast.makeText(this, "Transcribiendo audio con Google...", Toast.LENGTH_SHORT).show();

        transcriptor.transcribir(
                this,
                rutaArchivoAudio,
                new GoogleTranscriptor.CallbackTranscripcion() {

                    @Override
                    public void enTexto(String texto) {
                        binding.tvTranscripcion.setText(texto);
                    }

                    @Override
                    public void enError(String error) {
                        Toast.makeText(GrabadoraVozActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
                    }
                }
        );
    }

    // ======== TRADUCIR (API REAL) ========

    private void traducirTexto() {

        String textoOriginal = binding.tvTranscripcion.getText().toString().trim();

        if (textoOriginal.isEmpty()) {
            Toast.makeText(this, "No hay texto para traducir", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService api = RetrofitClient.getService();

        api.traducir(textoOriginal, "es|en").enqueue(new Callback<TraduccionRespuesta>() {
            @Override
            public void onResponse(Call<TraduccionRespuesta> call, Response<TraduccionRespuesta> response) {
                if (response.body() != null && response.body().responseData != null) {
                    String traduccion = response.body().responseData.translatedText;
                    binding.tvTranscripcion.setText(traduccion);
                } else {
                    Toast.makeText(GrabadoraVozActivity.this, "Error en la respuesta del servidor", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TraduccionRespuesta> call, Throwable t) {
                Toast.makeText(GrabadoraVozActivity.this, "No se pudo conectar a la API", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ======== GUARDAR NOTA ========

    private void guardarNotaDesdeTranscripcion() {

        String texto = binding.tvTranscripcion.getText().toString().trim();

        if (texto.isEmpty()) {
            Toast.makeText(this, "No hay texto para guardar", Toast.LENGTH_SHORT).show();
            return;
        }

        String fecha = String.valueOf(System.currentTimeMillis());

        ModeloNota nota = new ModeloNota();
        nota.setTitulo("Nota de voz " + fecha);
        nota.setContenidoTexto(texto);
        nota.setTranscripcionAudio(texto);
        nota.setRutaAudio(rutaArchivoAudio);
        nota.setRutaImagen(null);
        nota.setFechaCreacion(fecha);
        nota.setFechaModificacion(fecha);

        long id = repositorioNotas.insertarNota(nota);

        Toast.makeText(this, "Nota guardada con ID " + id, Toast.LENGTH_LONG).show();
    }

    // ======== EXPORTAR ========

    private void exportarTranscripcionAWord() {

        String texto = binding.tvTranscripcion.getText().toString().trim();

        if (texto.isEmpty()) {
            Toast.makeText(this, "No hay texto para exportar", Toast.LENGTH_SHORT).show();
            return;
        }

        String fecha = String.valueOf(System.currentTimeMillis());

        ModeloNota nota = new ModeloNota();
        nota.setTitulo("Nota exportada");
        nota.setContenidoTexto(texto);
        nota.setTranscripcionAudio(texto);
        nota.setFechaCreacion(fecha);
        nota.setFechaModificacion(fecha);

        AyudanteExportarWord.exportar(
                this,
                nota,
                new AyudanteExportarWord.CallbackExportacion() {
                    @Override
                    public void enExito(File archivoWord) {
                        Toast.makeText(GrabadoraVozActivity.this,
                                "Archivo Word creado:\n" + archivoWord.getAbsolutePath(),
                                Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void enError(String mensaje) {
                        Toast.makeText(GrabadoraVozActivity.this,
                                "Error: " + mensaje,
                                Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    // ======== PERMISOS ========

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQ_AUDIO) {
            if (PermisosUtil.todosLosPermisosConcedidos(grantResults)) {
                iniciarGrabacion();
            } else {
                Toast.makeText(this, "Permiso de audio denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
