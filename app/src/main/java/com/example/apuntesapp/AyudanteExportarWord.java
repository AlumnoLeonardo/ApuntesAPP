package com.example.apuntesapp;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;

import java.io.File;
import java.io.FileOutputStream;

public class AyudanteExportarWord {

    public interface CallbackExportacion {
        void enExito(File archivoWord);
        void enError(String mensaje);
    }

    // ============================================================
    // 1. EXPORTAR WORD A DOCUMENTS/APUNTESAPP
    // ============================================================
    public static void exportarAStoragePublico(Context ctx, ModeloNota nota,
                                               CallbackExportacion callback) {

        try {
            // 1. Crear documento Word
            XWPFDocument documento = new XWPFDocument();

            // TÍTULO
            XWPFParagraph titulo = documento.createParagraph();
            XWPFRun runTitulo = titulo.createRun();
            runTitulo.setBold(true);
            runTitulo.setFontSize(22);
            runTitulo.setText(nota.getTitulo());
            runTitulo.addBreak();

            // CONTENIDO
            XWPFParagraph contenido = documento.createParagraph();
            XWPFRun runContenido = contenido.createRun();
            runContenido.setFontSize(14);
            runContenido.setText(nota.getContenidoTexto());
            runContenido.addBreak();

            // TRANSCRIPCIÓN
            if (nota.getTranscripcionAudio() != null) {
                XWPFParagraph trans = documento.createParagraph();
                XWPFRun runTrans = trans.createRun();
                runTrans.setItalic(true);
                runTrans.setFontSize(12);
                runTrans.setText("Transcripción de audio:");
                runTrans.addBreak();
                runTrans.setText(nota.getTranscripcionAudio());
            }

            // 2. CARPETA PÚBLICA Documents/ApuntesAPP
            File dirBase = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
            File dirApp = new File(dirBase, "ApuntesAPP");

            if (!dirApp.exists()) dirApp.mkdirs();

            String nombre = "Nota_" + System.currentTimeMillis() + ".docx";
            File archivoWord = new File(dirApp, nombre);

            FileOutputStream fos = new FileOutputStream(archivoWord);
            documento.write(fos);
            fos.close();
            documento.close();

            if (callback != null) callback.enExito(archivoWord);

        } catch (Exception e) {
            if (callback != null) callback.enError(e.getMessage());
        }
    }

    // ============================================================
    // 2. ABRIR ARCHIVO WORD AUTOMÁTICAMENTE
    // ============================================================
    public static void abrirWord(Context ctx, File archivoWord) {
        try {
            Uri uri = FileProvider.getUriForFile(
                    ctx,
                    "com.example.apuntesapp.fileprovider",
                    archivoWord
            );

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri,
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document");

            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            // Si existe una app que lo abra → abrir
            if (intent.resolveActivity(ctx.getPackageManager()) != null) {
                ctx.startActivity(intent);
            } else {
                Toast.makeText(ctx,
                        "No hay aplicaciones instaladas para abrir .docx",
                        Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            Toast.makeText(ctx,
                    "Error al abrir Word: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }
}
