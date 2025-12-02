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

/**
 * GrabadoraVozActivity
 * - Graba audio con el micrófono
 * - Guarda archivo .3gp
 * - Muestra la duración
 * - Envía el audio a AyudanteTranscripcionAudio para obtener texto.
 */
public class GrabadoraVozActivity extends AppCompatActivity {

    private static final int REQ_AUDIO = 2001;

    private ActivityGrabadoraVozBinding binding;
    private MediaRecorder mediaRecorder;
    private String rutaArchivoAudio;

    private boolean grabando = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGrabadoraVozBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        configurarEventos();
    }

    private void configurarEventos() {
        binding.btnGrabar.setOnClickListener(v -> {
            if (!grabando) {
                iniciarGrabacionConPermiso();
            } else {
                detenerGrabacion();
            }
        });

        binding.btnTranscribir.setOnClickListener(v -> {
            if (rutaArchivoAudio == null) {
                Toast.makeText(this, "No hay audio grabado", Toast.LENGTH_SHORT).show();
                return;
            }
            transcribirAudio();
        });
    }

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
            Toast.makeText(this, "Error al iniciar la grabación", Toast.LENGTH_SHORT).show();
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
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(new Date());
        File audioFile = new File(dir, "APUNTE_AUDIO_" + timeStamp + ".3gp");
        return audioFile.getAbsolutePath();
    }

    private void transcribirAudio() {
        AyudanteTranscripcionAudio.transcribirAudioSimulado(
                this,
                rutaArchivoAudio,
                new AyudanteTranscripcionAudio.CallbackTranscripcion() {
                    @Override
                    public void enTranscripcionCompleta(String textoTranscrito) {
                        binding.tvTranscripcion.setText(textoTranscrito);
                    }

                    @Override
                    public void enError(String mensajeError) {
                        Toast.makeText(GrabadoraVozActivity.this,
                                "Error: " + mensajeError,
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
        if (requestCode == REQ_AUDIO) {
            if (PermisosUtil.todosLosPermisosConcedidos(grantResults)) {
                iniciarGrabacion();
            } else {
                Toast.makeText(this, "Permiso de audio denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
