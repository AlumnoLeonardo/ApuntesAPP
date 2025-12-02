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
    private String rutaAudio;

    private boolean grabando = false;

    private RepositorioNotas repositorio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGrabadoraVozBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repositorio = new RepositorioNotas(this);

        configurarEventos();
    }

    private void configurarEventos() {

        // GRABAR/DETENER
        binding.btnGrabar.setOnClickListener(v -> {
            if (!grabando) {
                iniciarGrabacionConPermiso();
            } else {
                detenerGrabacion();
            }
        });

        // TRANSCRIBIR
        binding.btnTranscribir.setOnClickListener(v -> {
            if (rutaAudio == null) {
                Toast.makeText(this, "No hay audio grabado", Toast.LENGTH_SHORT).show();
                return;
            }
            transcribirAudio();
        });

        // GUARDAR NOTA
        binding.btnGuardarNota.setOnClickListener(v -> guardarNota());

        // EXPORTAR WORD → almacenamiento público
        binding.btnExportarWord.setOnClickListener(v -> exportarWord());

        // TRADUCIR ESP → ENG
        binding.btnTraducir.setOnClickListener(v -> traducirTexto());
    }

    // ============================================================================================
    // GRABACIÓN
    // ============================================================================================

    private void iniciarGrabacionConPermiso() {
        if (!PermisosUtil.tienePermiso(this, Manifest.permission.RECORD_AUDIO)) {
            PermisosUtil.solicitarPermiso(this, Manifest.permission.RECORD_AUDIO, REQ_AUDIO);
            return;
        }
        iniciarGrabacion();
    }

    private void iniciarGrabacion() {
        try {
            rutaAudio = generarRutaAudio();

            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            mediaRecorder.setOutputFile(rutaAudio);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);

            mediaRecorder.prepare();
            mediaRecorder.start();

            grabando = true;
            binding.btnGrabar.setText("Detener");
            binding.cronometro.setBase(SystemClock.elapsedRealtime());
            binding.cronometro.start();

            Toast.makeText(this, "Grabando...", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al grabar", Toast.LENGTH_SHORT).show();
        }
    }

    private void detenerGrabacion() {
        try {
            mediaRecorder.stop();
            mediaRecorder.release();
            mediaRecorder = null;

            grabando = false;
            binding.btnGrabar.setText("Grabar");
            binding.cronometro.stop();

            Toast.makeText(this, "Audio guardado:\n" + rutaAudio, Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Grabación muy corta", Toast.LENGTH_SHORT).show();
        }
    }

    private String generarRutaAudio() {
        File dir = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        if (dir == null) dir = getFilesDir();

        String time = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        File archivo = new File(dir, "APUNTE_" + time + ".3gp");
        return archivo.getAbsolutePath();
    }

    // ============================================================================================
    // TRANSCRIPCIÓN
    // ============================================================================================

    private void transcribirAudio() {
        GoogleTranscriptor t = new GoogleTranscriptor();

        t.transcribir(this, rutaAudio, new GoogleTranscriptor.CallbackTranscripcion() {
            @Override
            public void enTexto(String texto) {
                binding.tvTranscripcion.setText(texto);
            }

            @Override
            public void enError(String error) {
                Toast.makeText(GrabadoraVozActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    // ============================================================================================
    // TRADUCIR TEXTO — API REAL
    // ============================================================================================

    private void traducirTexto() {
        String texto = binding.tvTranscripcion.getText().toString().trim();

        if (texto.isEmpty()) {
            Toast.makeText(this, "No hay texto para traducir", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService api = RetrofitClient.getService();

        api.traducir(texto, "es|en").enqueue(new Callback<TraduccionRespuesta>() {
            @Override
            public void onResponse(Call<TraduccionRespuesta> call, Response<TraduccionRespuesta> res) {
                if (res.body() != null && res.body().responseData != null) {
                    binding.tvTranscripcion.setText(res.body().responseData.translatedText);
                }
            }

            @Override
            public void onFailure(Call<TraduccionRespuesta> call, Throwable t) {
                Toast.makeText(GrabadoraVozActivity.this, "No se pudo conectar a la API", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ============================================================================================
    // GUARDAR NOTA
    // ============================================================================================

    private void guardarNota() {

        String texto = binding.tvTranscripcion.getText().toString().trim();
        if (texto.isEmpty()) {
            Toast.makeText(this, "Nada que guardar", Toast.LENGTH_SHORT).show();
            return;
        }

        ModeloNota nota = new ModeloNota();
        String fecha = String.valueOf(System.currentTimeMillis());

        nota.setTitulo("Nota de voz " + fecha);
        nota.setContenidoTexto(texto);
        nota.setTranscripcionAudio(texto);
        nota.setRutaAudio(rutaAudio);
        nota.setRutaImagen(null);
        nota.setFechaCreacion(fecha);
        nota.setFechaModificacion(fecha);

        repositorio.insertarNota(nota);

        Toast.makeText(this, "Nota guardada", Toast.LENGTH_SHORT).show();
    }

    // ============================================================================================
    // EXPORTAR WORD → DESCARGAS
    // ============================================================================================

    private void exportarWord() {

        String texto = binding.tvTranscripcion.getText().toString().trim();
        if (texto.isEmpty()) {
            Toast.makeText(this, "No hay texto para exportar", Toast.LENGTH_SHORT).show();
            return;
        }

        ModeloNota n = new ModeloNota();
        n.setTitulo("Nota exportada");
        n.setContenidoTexto(texto);
        n.setTranscripcionAudio(texto);

        AyudanteExportarWord.exportarAStoragePublico(
                this,
                n,
                new AyudanteExportarWord.CallbackExportacion() {
                    @Override
                    public void enExito(File archivo) {
                        Toast.makeText(GrabadoraVozActivity.this,
                                "Word descargado:\n" + archivo.getAbsolutePath(),
                                Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void enError(String mensaje) {
                        Toast.makeText(GrabadoraVozActivity.this,
                                "Error: " + mensaje, Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }
}
