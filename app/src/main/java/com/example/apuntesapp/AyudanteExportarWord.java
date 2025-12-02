package com.example.apuntesapp;

import android.content.Context;
import android.os.Environment;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

/**
 * AyudanteExportarWord
 * Crea un archivo .docx con texto e imagen de la nota.
 */
public class AyudanteExportarWord {

    public interface CallbackExportacion {
        void onExito(File archivoDocx);
        void onError(String mensajeError);
    }

    public static void exportarNotaAWord(Context context,
                                         ModeloNota nota,
                                         CallbackExportacion callback) {
        XWPFDocument document = new XWPFDocument();
        try {
            // Título
            XWPFParagraph tituloParrafo = document.createParagraph();
            XWPFRun runTitulo = tituloParrafo.createRun();
            runTitulo.setBold(true);
            runTitulo.setFontSize(16);
            runTitulo.setText(nota.getTitulo() != null ? nota.getTitulo() : "Nota sin título");
            runTitulo.addBreak();

            // Contenido
            XWPFParagraph contenidoParrafo = document.createParagraph();
            XWPFRun runContenido = contenidoParrafo.createRun();
            runContenido.setFontSize(12);
            runContenido.setText(nota.getContenidoTexto() != null ? nota.getContenidoTexto() : "");
            runContenido.addBreak();

            // Transcripción (si existe)
            if (nota.getTranscripcionAudio() != null && !nota.getTranscripcionAudio().isEmpty()) {
                XWPFParagraph parrafoAudio = document.createParagraph();
                XWPFRun runAudio = parrafoAudio.createRun();
                runAudio.setItalic(true);
                runAudio.setText("Transcripción de audio:");
                runAudio.addBreak();
                runAudio.setText(nota.getTranscripcionAudio());
                runAudio.addBreak();
            }

            // Imagen (si la ruta es válida)
            if (nota.getRutaImagen() != null && !nota.getRutaImagen().isEmpty()) {
                File imgFile = new File(nota.getRutaImagen());
                if (imgFile.exists()) {
                    FileInputStream is = new FileInputStream(imgFile);
                    XWPFParagraph imgParrafo = document.createParagraph();
                    XWPFRun runImg = imgParrafo.createRun();
                    runImg.addBreak();
                    runImg.addPicture(
                            is,
                            XWPFDocument.PICTURE_TYPE_JPEG,
                            imgFile.getName(),
                            400 * 9525,   // ancho aprox.
                            300 * 9525    // alto aprox.
                    );
                    is.close();
                }
            }

            // Directorio destino
            File directorioDocs = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
            if (directorioDocs == null) {
                directorioDocs = context.getFilesDir();
            }

            String nombreArchivo = "Nota_" + nota.getId() + ".docx";
            File archivoDocx = new File(directorioDocs, nombreArchivo);

            FileOutputStream fos = new FileOutputStream(archivoDocx);
            document.write(fos);
            fos.close();
            document.close();

            if (callback != null) {
                callback.onExito(archivoDocx);
            }

        } catch (Exception e) {
            e.printStackTrace();
            if (callback != null) {
                callback.onError(e.getMessage());
            }
        }
    }
}
