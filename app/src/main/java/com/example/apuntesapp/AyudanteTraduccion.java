package com.example.apuntesapp;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

/**
 * AyudanteTraduccion
 * Simula traducciones entre español e inglés.
 * Más adelante puedes reemplazarlo por traducción real con API externa.
 */
public class AyudanteTraduccion {

    // ---------------------------------------------------------
    // CALLBACK DE RESPUESTA
    // ---------------------------------------------------------
    public interface CallbackTraduccion {
        void enTraduccionCompleta(String textoTraducido);
        void enError(String mensajeError);
    }

    // ---------------------------------------------------------
    // MÉTODO PRINCIPAL (SIMULADO)
    // ---------------------------------------------------------
    public static void traducirTextoSimulado(
            Context ctx,
            String textoEntrada,
            String idiomaDestino,
            CallbackTraduccion callback
    ) {
        try {

            if (textoEntrada == null || textoEntrada.trim().isEmpty()) {
                callback.enError("No hay texto para traducir");
                return;
            }

            // Retraso para simular llamada a API
            new Handler(Looper.getMainLooper()).postDelayed(() -> {

                String salida;

                if (idiomaDestino.equalsIgnoreCase("en")) {
                    salida = "[SIMULADO] Traducción al inglés:\n" +
                            "This is a simulated translation.";
                } else if (idiomaDestino.equalsIgnoreCase("es")) {
                    salida = "[SIMULADO] Traducción al español:\n" +
                            "Esta es una traducción simulada.";
                } else {
                    salida = "[SIMULADO] Traducción a " + idiomaDestino + "\n" +
                            "Traducción no implementada.";
                }

                callback.enTraduccionCompleta(salida);

            }, 2000);

        } catch (Exception e) {
            e.printStackTrace();
            callback.enError("Error interno al traducir");
        }
    }
}
