package com.example.apuntesapp;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * CamaraUtil
 * Utilidad para abrir la cámara, guardar la imagen en almacenamiento interno
 * y recuperar la ruta para mostrarla en la nota.
 */
public class CamaraUtil {

    // Ruta absoluta del último archivo de imagen creado
    private static String ultimaRutaFoto;

    // Debe coincidir con el "authorities" del FileProvider en el manifest.
    private static final String FILE_PROVIDER_AUTHORITY = "com.example.apuntesapp.fileprovider";

    public static Intent crearIntentCamara(Activity activity) throws IOException {
        File fotoFile = crearArchivoImagen(activity);
        if (fotoFile == null) {
            return null;
        }

        ultimaRutaFoto = fotoFile.getAbsolutePath();

        Uri fotoURI = FileProvider.getUriForFile(
                activity,
                FILE_PROVIDER_AUTHORITY,
                fotoFile
        );

        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, fotoURI);
        return takePictureIntent;
    }

    private static File crearArchivoImagen(Context context) throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(new Date());
        String nombreArchivo = "APUNTE_IMG_" + timeStamp + "_";
        File directorio = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (directorio == null) return null;
        return File.createTempFile(
                nombreArchivo,
                ".jpg",
                directorio
        );
    }

    public static String getUltimaRutaFoto() {
        return ultimaRutaFoto;
    }
}
