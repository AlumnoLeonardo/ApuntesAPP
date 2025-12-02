package com.example.apuntesapp;

import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.widget.Toast;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;

/**
 * GoogleTranscriptor
 * Transcribe un archivo de audio (.3gp) usando SpeechRecognizer GRATIS.
 */
public class GoogleTranscriptor {

    public interface CallbackTranscripcion {
        void enTexto(String texto);
        void enError(String error);
    }

    private SpeechRecognizer recognizer;
    private MediaPlayer mediaPlayer;

    public void transcribir(Context context, String rutaAudio, CallbackTranscripcion callback) {

        // Verificar archivo
        if (rutaAudio == null) {
            callback.enError("Ruta de audio nula");
            return;
        }

        mediaPlayer = new MediaPlayer();
        recognizer = SpeechRecognizer.createSpeechRecognizer(context);

        // Configurar SpeechRecognizer
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-CL"); // español Chile
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);

        recognizer.setRecognitionListener(new RecognitionListener() {

            @Override public void onReadyForSpeech(Bundle params) {

                try {
                    mediaPlayer.setDataSource(rutaAudio);
                    mediaPlayer.prepare();
                    mediaPlayer.start();  // Reproduce audio para que Speech lo capture
                } catch (IOException e) {
                    callback.enError("Error al abrir audio: " + e.getMessage());
                }
            }

            @Override public void onBeginningOfSpeech() {}

            @Override public void onRmsChanged(float rmsdB) {}
            @Override public void onBufferReceived(byte[] buffer) {}
            @Override public void onEndOfSpeech() {}

            @Override
            public void onError(int error) {
                callback.enError("Error reconocimiento (" + error + ")");
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> textos =
                        results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);

                if (textos != null && !textos.isEmpty()) {
                    callback.enTexto(textos.get(0)); // Primer resultado
                } else {
                    callback.enError("No se reconoció texto");
                }
            }

            @Override
            public void onPartialResults(Bundle partialResults) {}

            @Override
            public void onEvent(int eventType, Bundle params) {}
        });

        recognizer.startListening(intent);
    }

    public void destruir() {
        if (recognizer != null) recognizer.destroy();
        if (mediaPlayer != null) mediaPlayer.release();
    }
}
