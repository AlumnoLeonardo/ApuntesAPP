package com.example.apuntesapp;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

/**
 * AyudanteTranscripcionAudio
 * Simula la transcripción de un archivo de audio.
 * Más adelante se puede conectar a Google Speech-to-Text o WHISPER.
 */
public class AyudanteTranscripcionAudio {

    // ---------------------------------------------------------
    // CALLBACK PARA ENTREGAR EL RESULTADO
    // ---------------------------------------------------------
    public interface CallbackTranscripcion {
        void enTranscripcionCompleta(String textoTranscrito);
        void enError(String mensajeError);
    }

    // ---------------------------------------------------------
    // MÉTODO PRINCIPAL (SIMULADO)
    // ---------------------------------------------------------
    public static void transcribirAudioSimulado(
            Context ctx,
            String rutaArchivoAudio,
            CallbackTranscripcion callback
    ) {
        try {
            if (rutaArchivoAudio == null || rutaArchivoAudio.isEmpty()) {
                callback.enError("Ruta de audio no válida");
                return;
            }

            // Simulación de procesamiento de 2 segundos
            new Handler(Looper.getMainLooper()).postDelayed(() -> {

                // Genera texto falso para mostrar la transcripción
                String textoFalso =
                        "Transcripción simulada de audio.\n" +
                                "Ruta: " + rutaArchivoAudio + "\n" +
                                "Puedes reemplazar este módulo por transcripción real.";

                callback.enTranscripcionCompleta(textoFalso);

            }, 2000);

        } catch (Exception e) {
            e.printStackTrace();
            callback.enError("Error interno al transcribir");
        }
    }
}
