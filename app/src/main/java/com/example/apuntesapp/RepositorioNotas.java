package com.example.apuntesapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class RepositorioNotas extends SQLiteOpenHelper {

    private static final String BD_NOMBRE = "apuntes.db";
    private static final int BD_VERSION = 1;

    private static final String TABLA = "notas";

    private static final String COL_ID = "id";
    private static final String COL_TITULO = "titulo";
    private static final String COL_CONTENIDO = "contenidoTexto";
    private static final String COL_IMAGEN = "rutaImagen";
    private static final String COL_AUDIO = "rutaAudio";
    private static final String COL_TRANSCRIPCION = "transcripcionAudio";
    private static final String COL_FECHA_CREACION = "fechaCreacion";
    private static final String COL_FECHA_MODIFICACION = "fechaModificacion";

    public RepositorioNotas(Context context) {
        super(context, BD_NOMBRE, null, BD_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLA + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITULO + " TEXT NOT NULL, "
                + COL_CONTENIDO + " TEXT, "
                + COL_IMAGEN + " TEXT, "
                + COL_AUDIO + " TEXT, "
                + COL_TRANSCRIPCION + " TEXT, "
                + COL_FECHA_CREACION + " TEXT, "
                + COL_FECHA_MODIFICACION + " TEXT"
                + ")";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int o, int n) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLA);
        onCreate(db);
    }

    // =====================================================
    // INSERTAR
    // =====================================================
    public long insertarNota(ModeloNota nota) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_TITULO, nota.getTitulo());
        values.put(COL_CONTENIDO, nota.getContenidoTexto());
        values.put(COL_IMAGEN, nota.getRutaImagen());
        values.put(COL_AUDIO, nota.getRutaAudio());
        values.put(COL_TRANSCRIPCION, nota.getTranscripcionAudio());
        values.put(COL_FECHA_CREACION, nota.getFechaCreacion());
        values.put(COL_FECHA_MODIFICACION, nota.getFechaModificacion());

        return db.insert(TABLA, null, values);
    }

    // Alias compatible
    public long crearNota(ModeloNota nota) {
        return insertarNota(nota);
    }

    // =====================================================
    // OBTENER UNA NOTA POR ID
    // =====================================================
    public ModeloNota obtenerNotaPorId(long idNota) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.query(
                TABLA,
                null,
                COL_ID + "=?",
                new String[]{String.valueOf(idNota)},
                null,
                null,
                null
        );

        if (c != null && c.moveToFirst()) {
            ModeloNota n = new ModeloNota();

            n.setId(c.getLong(c.getColumnIndexOrThrow(COL_ID)));
            n.setTitulo(c.getString(c.getColumnIndexOrThrow(COL_TITULO)));
            n.setContenidoTexto(c.getString(c.getColumnIndexOrThrow(COL_CONTENIDO)));
            n.setRutaImagen(c.getString(c.getColumnIndexOrThrow(COL_IMAGEN)));
            n.setRutaAudio(c.getString(c.getColumnIndexOrThrow(COL_AUDIO)));
            n.setTranscripcionAudio(c.getString(c.getColumnIndexOrThrow(COL_TRANSCRIPCION)));
            n.setFechaCreacion(c.getString(c.getColumnIndexOrThrow(COL_FECHA_CREACION)));
            n.setFechaModificacion(c.getString(c.getColumnIndexOrThrow(COL_FECHA_MODIFICACION)));

            c.close();
            return n;
        }

        return null;
    }

    // =====================================================
    // LISTAR TODAS LAS NOTAS
    // =====================================================
    public List<ModeloNota> listarNotas() {
        List<ModeloNota> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.query(TABLA, null, null, null, null, null,
                COL_ID + " DESC");

        while (c.moveToNext()) {
            ModeloNota n = new ModeloNota();

            n.setId(c.getLong(c.getColumnIndexOrThrow(COL_ID)));
            n.setTitulo(c.getString(c.getColumnIndexOrThrow(COL_TITULO)));
            n.setContenidoTexto(c.getString(c.getColumnIndexOrThrow(COL_CONTENIDO)));
            n.setRutaImagen(c.getString(c.getColumnIndexOrThrow(COL_IMAGEN)));
            n.setRutaAudio(c.getString(c.getColumnIndexOrThrow(COL_AUDIO)));
            n.setTranscripcionAudio(c.getString(c.getColumnIndexOrThrow(COL_TRANSCRIPCION)));
            n.setFechaCreacion(c.getString(c.getColumnIndexOrThrow(COL_FECHA_CREACION)));
            n.setFechaModificacion(c.getString(c.getColumnIndexOrThrow(COL_FECHA_MODIFICACION)));

            lista.add(n);
        }

        c.close();
        return lista;
    }

    // =====================================================
    // ACTUALIZAR NOTA
    // =====================================================
    public int actualizarNota(ModeloNota nota) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();

        v.put(COL_TITULO, nota.getTitulo());
        v.put(COL_CONTENIDO, nota.getContenidoTexto());
        v.put(COL_IMAGEN, nota.getRutaImagen());
        v.put(COL_AUDIO, nota.getRutaAudio());
        v.put(COL_TRANSCRIPCION, nota.getTranscripcionAudio());
        v.put(COL_FECHA_CREACION, nota.getFechaCreacion());
        v.put(COL_FECHA_MODIFICACION, nota.getFechaModificacion());

        return db.update(TABLA, v, COL_ID + "=?",
                new String[]{String.valueOf(nota.getId())});
    }

    // =====================================================
    // ELIMINAR UNA NOTA
    // =====================================================
    public int eliminarNota(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLA, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    // =====================================================
    // ELIMINAR TODAS LAS NOTAS
    // =====================================================
    public int eliminarTodas() {
        SQLiteDatabase db = getWritableDatabase();
        int total = db.delete(TABLA, null, null);  // borrar TODAS
        db.close();
        return total;
    }
}
