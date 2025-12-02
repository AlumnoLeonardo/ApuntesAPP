package com.example.apuntesapp;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

/**
 * PermisosUtil
 * Manejo centralizado de permisos en tiempo de ejecución.
 */
public class PermisosUtil {

    public static boolean tienePermiso(Context context, String permiso) {
        return ContextCompat.checkSelfPermission(context, permiso)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static void solicitarPermiso(Activity activity, String permiso, int requestCode) {
        ActivityCompat.requestPermissions(activity,
                new String[]{permiso},
                requestCode);
    }

    public static void solicitarMultiplesPermisos(Activity activity, String[] permisos, int requestCode) {
        ActivityCompat.requestPermissions(activity, permisos, requestCode);
    }

    public static boolean todosLosPermisosConcedidos(int[] grantResults) {
        if (grantResults == null || grantResults.length == 0) return false;
        for (int result : grantResults) {
            if (result != PackageManager.PERMISSION_GRANTED) return false;
        }
        return true;
    }
}
