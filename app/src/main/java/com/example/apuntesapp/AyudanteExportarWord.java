package com.example.apuntesapp;

import android.content.Context;
import android.os.Environment;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;

import java.io.File;
import java.io.FileOutputStream;

/**
 * AyudanteExportarWord
 * Exporta una nota a un archivo Word (.docx)
 * usando Apache POI.
 */
public class AyudanteExportarWord {

    // --------------------------------------------------------------------
    // CALLBACK
    // --------------------------------------------------------------------
    public interface CallbackExportacion {
        void enExito(File archivoWord);
        void enError(String mensaje);
    }

    // --------------------------------------------------------------------
    // MÉTODO PRINCIPAL
    // --------------------------------------------------------------------
    public static void exportar(Context ctx, ModeloNota nota, CallbackExportacion callback) {

        try {
            // 1. Crear documento Word
            XWPFDocument documento = new XWPFDocument();

            // Título
            XWPFParagraph titulo = documento.createParagraph();
            XWPFRun runTitulo = titulo.createRun();
            runTitulo.setBold(true);
            runTitulo.setFontSize(22);
            runTitulo.setText(nota.getTitulo());
            runTitulo.addBreak();

            // Contenido
            XWPFParagraph contenido = documento.createParagraph();
            XWPFRun runContenido = contenido.createRun();
            runContenido.setFontSize(14);
            runContenido.setText(nota.getContenidoTexto());
            runContenido.addBreak();

            // Transcripción
            if (nota.getTranscripcionAudio() != null && !nota.getTranscripcionAudio().isEmpty()) {
                XWPFParagraph transcripcion = documento.createParagraph();
                XWPFRun runTrans = transcripcion.createRun();
                runTrans.setItalic(true);
                runTrans.setFontSize(12);
                runTrans.setText("Transcripción de audio:");
                runTrans.addBreak();
                runTrans.setText(nota.getTranscripcionAudio());
            }

            // 2. Crear archivo en almacenamiento interno
            File dir = ctx.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
            if (dir == null) {
                dir = ctx.getFilesDir();
            }

            String nombreArchivo = "Nota_" + System.currentTimeMillis() + ".docx";
            File archivoWord = new File(dir, nombreArchivo);

            FileOutputStream fos = new FileOutputStream(archivoWord);
            documento.write(fos);
            fos.close();
            documento.close();

            // 3. Callback de éxito
            if (callback != null) {
                callback.enExito(archivoWord);
            }

        } catch (Exception e) {
            e.printStackTrace();
            if (callback != null) {
                callback.enError("Error al generar Word: " + e.getMessage());
            }
        }
    }
}
