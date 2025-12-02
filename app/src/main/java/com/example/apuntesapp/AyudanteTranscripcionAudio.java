package com.example.apuntesapp;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

/**
 * AyudanteTranscripcionAudio
 * Simula la transcripción de un archivo de audio .3gp a texto.
 * En un futuro se puede conectar a un servicio real.
 */
public class AyudanteTranscripcionAudio {

    public interface CallbackTranscripcion {
        void enTranscripcionCompleta(String textoTranscrito);
        void enError(String mensajeError);
    }

    /**
     * Simula la transcripción asíncrona.
     *
     * @param context    Contexto de la app
     * @param rutaAudio  Ruta del archivo .3gp
     * @param callback   Callback con el resultado
     */
    public static void transcribirAudioSimulado(Context context,
                                                String rutaAudio,
                                                CallbackTranscripcion callback) {
        // Aquí podrías validar que el archivo exista, etc.
        if (rutaAudio == null || rutaAudio.isEmpty()) {
            if (callback != null) {
                callback.enError("Ruta de audio vacía.");
            }
            return;
        }

        // Simulación: esperamos 2 segundos y devolvemos un texto genérico.
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (callback != null) {
                String textoFalso = "Transcripción simulada del archivo: " + rutaAudio;
                callback.enTranscripcionCompleta(textoFalso);
            }
        }, 2000);
    }
}
