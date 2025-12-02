package com.example.apuntesapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * RepositorioNotas
 * Encargado de todas las operaciones CRUD sobre la tabla de notas.
 */
public class RepositorioNotas extends SQLiteOpenHelper {

    private static final String NOMBRE_BD = "apuntesapp.db";
    private static final int VERSION_BD = 1;

    public static final String TABLA_NOTAS = "notas";

    public static final String COLUMNA_ID = "id";
    public static final String COLUMNA_TITULO = "titulo";
    public static final String COLUMNA_CONTENIDO_TEXTO = "contenidoTexto";
    public static final String COLUMNA_RUTA_IMAGEN = "rutaImagen";
    public static final String COLUMNA_RUTA_AUDIO = "rutaAudio";
    public static final String COLUMNA_TRANSCRIPCION_AUDIO = "transcripcionAudio";
    public static final String COLUMNA_FECHA_CREACION = "fechaCreacion";
    public static final String COLUMNA_FECHA_MODIFICACION = "fechaModificacion";

    private static final String SQL_CREAR_TABLA_NOTAS =
            "CREATE TABLE " + TABLA_NOTAS + " (" +
                    COLUMNA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMNA_TITULO + " TEXT NOT NULL, " +
                    COLUMNA_CONTENIDO_TEXTO + " TEXT, " +
                    COLUMNA_RUTA_IMAGEN + " TEXT, " +
                    COLUMNA_RUTA_AUDIO + " TEXT, " +
                    COLUMNA_TRANSCRIPCION_AUDIO + " TEXT, " +
                    COLUMNA_FECHA_CREACION + " TEXT, " +
                    COLUMNA_FECHA_MODIFICACION + " TEXT" +
                    ");";

    public RepositorioNotas(Context context) {
        super(context, NOMBRE_BD, null, VERSION_BD);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREAR_TABLA_NOTAS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_NOTAS);
        onCreate(db);
    }

    // Crear nota
    public long crearNota(ModeloNota nota) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(COLUMNA_TITULO, nota.getTitulo());
        valores.put(COLUMNA_CONTENIDO_TEXTO, nota.getContenidoTexto());
        valores.put(COLUMNA_RUTA_IMAGEN, nota.getRutaImagen());
        valores.put(COLUMNA_RUTA_AUDIO, nota.getRutaAudio());
        valores.put(COLUMNA_TRANSCRIPCION_AUDIO, nota.getTranscripcionAudio());
        valores.put(COLUMNA_FECHA_CREACION, nota.getFechaCreacion());
        valores.put(COLUMNA_FECHA_MODIFICACION, nota.getFechaModificacion());

        long idInsertado = db.insert(TABLA_NOTAS, null, valores);
        db.close();
        return idInsertado;
    }

    // Editar nota
    public int editarNota(ModeloNota nota) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(COLUMNA_TITULO, nota.getTitulo());
        valores.put(COLUMNA_CONTENIDO_TEXTO, nota.getContenidoTexto());
        valores.put(COLUMNA_RUTA_IMAGEN, nota.getRutaImagen());
        valores.put(COLUMNA_RUTA_AUDIO, nota.getRutaAudio());
        valores.put(COLUMNA_TRANSCRIPCION_AUDIO, nota.getTranscripcionAudio());
        valores.put(COLUMNA_FECHA_MODIFICACION, nota.getFechaModificacion());

        int filasAfectadas = db.update(
                TABLA_NOTAS,
                valores,
                COLUMNA_ID + " = ?",
                new String[]{String.valueOf(nota.getId())}
        );
        db.close();
        return filasAfectadas;
    }

    // Eliminar nota
    public int eliminarNota(long idNota) {
        SQLiteDatabase db = this.getWritableDatabase();
        int filasEliminadas = db.delete(
                TABLA_NOTAS,
                COLUMNA_ID + " = ?",
                new String[]{String.valueOf(idNota)}
        );
        db.close();
        return filasEliminadas;
    }

    // Obtener una nota por ID
    public ModeloNota obtenerNotaPorId(long idNota) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLA_NOTAS,
                null,
                COLUMNA_ID + " = ?",
                new String[]{String.valueOf(idNota)},
                null,
                null,
                null
        );

        ModeloNota nota = null;
        if (cursor != null && cursor.moveToFirst()) {
            nota = cursorDesdeCursor(cursor);
        }

        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return nota;
    }

    // Listar todas las notas
    public List<ModeloNota> listarNotas() {
        List<ModeloNota> listado = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLA_NOTAS,
                null,
                null,
                null,
                null,
                null,
                COLUMNA_FECHA_CREACION + " DESC"
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                ModeloNota nota = cursorDesdeCursor(cursor);
                listado.add(nota);
            } while (cursor.moveToNext());
        }

        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return listado;
    }

    // Conversión Cursor → ModeloNota
    private ModeloNota cursorDesdeCursor(Cursor cursor) {
        ModeloNota nota = new ModeloNota();
        nota.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMNA_ID)));
        nota.setTitulo(cursor.getString(cursor.getColumnIndexOrThrow(COLUMNA_TITULO)));
        nota.setContenidoTexto(cursor.getString(cursor.getColumnIndexOrThrow(COLUMNA_CONTENIDO_TEXTO)));
        nota.setRutaImagen(cursor.getString(cursor.getColumnIndexOrThrow(COLUMNA_RUTA_IMAGEN)));
        nota.setRutaAudio(cursor.getString(cursor.getColumnIndexOrThrow(COLUMNA_RUTA_AUDIO)));
        nota.setTranscripcionAudio(cursor.getString(cursor.getColumnIndexOrThrow(COLUMNA_TRANSCRIPCION_AUDIO)));
        nota.setFechaCreacion(cursor.getString(cursor.getColumnIndexOrThrow(COLUMNA_FECHA_CREACION)));
        nota.setFechaModificacion(cursor.getString(cursor.getColumnIndexOrThrow(COLUMNA_FECHA_MODIFICACION)));
        return nota;
    }
}
