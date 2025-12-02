package com.example.apuntesapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.apuntesapp.databinding.ActivityNuevaNotaBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * NuevaNotaActivity
 * Versión actualizada:
 * - Crea nota
 * - Integra búsqueda de libros en Google Books API
 * - Permite insertar datos del libro seleccionado en el título/contenido.
 */
public class NuevaNotaActivity extends AppCompatActivity {

    private ActivityNuevaNotaBinding binding;
    private RepositorioNotas repositorioNotas;

    // Campos para cámara y audio (se pueden rellenar desde otras Activities)
    private String rutaImagen = null;
    private String rutaAudio = null;
    private String transcripcionAudio = null;

    private AdaptadorLibros adaptadorLibros;
    private LibroAPIService libroAPIService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNuevaNotaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repositorioNotas = new RepositorioNotas(this);

        configurarRetrofit();
        configurarRecyclerLibros();
        configurarEventos();
    }

    private void configurarRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://www.googleapis.com/books/v1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        libroAPIService = retrofit.create(LibroAPIService.class);
    }

    private void configurarRecyclerLibros() {
        adaptadorLibros = new AdaptadorLibros(
                new ArrayList<>(),
                libro -> {
                    // Insertar datos del libro en la nota
                    binding.etTitulo.setText(libro.getTitulo());
                    String contenidoActual = binding.etContenido.getText().toString();
                    String extra = "\n\nAutor: " + libro.getAutor();
                    binding.etContenido.setText(contenidoActual + extra);
                }
        );
        binding.recyclerLibros.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerLibros.setAdapter(adaptadorLibros);
    }

    private void configurarEventos() {
        binding.btnGuardarNota.setOnClickListener(v -> guardarNota());

        binding.btnBuscarLibro.setOnClickListener(v -> buscarLibros());

        // TODO: en el futuro puedes conectar botones para cámara y audio
        // binding.btnTomarFoto.setOnClickListener(...)
        // binding.btnGrabarAudio.setOnClickListener(...)
    }

    private void buscarLibros() {
        String tituloBusqueda = binding.etBuscarLibro.getText().toString().trim();
        if (TextUtils.isEmpty(tituloBusqueda)) {
            binding.etBuscarLibro.setError("Ingrese un título de libro");
            return;
        }

        String query = "intitle:" + tituloBusqueda;

        libroAPIService.buscarLibrosPorTitulo(query, 10)
                .enqueue(new Callback<ModeloLibro.LibroRespuesta>() {
                    @Override
                    public void onResponse(Call<ModeloLibro.LibroRespuesta> call,
                                           Response<ModeloLibro.LibroRespuesta> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().items != null) {
                            java.util.List<ModeloLibro> lista = response.body().items.stream()
                                    .map(ModeloLibro::desdeItem)
                                    .filter(java.util.Objects::nonNull)
                                    .collect(Collectors.toList());

                            adaptadorLibros.actualizarDatos(lista);
                        } else {
                            Toast.makeText(NuevaNotaActivity.this,
                                    "Sin resultados", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ModeloLibro.LibroRespuesta> call, Throwable t) {
                        Toast.makeText(NuevaNotaActivity.this,
                                "Error al buscar libros: " + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void guardarNota() {
        String titulo = binding.etTitulo.getText().toString().trim();
        String contenido = binding.etContenido.getText().toString().trim();

        if (TextUtils.isEmpty(titulo)) {
            binding.etTitulo.setError("Ingrese un título");
            return;
        }

        String fechaActual = obtenerFechaActual();

        ModeloNota nota = new ModeloNota();
        nota.setTitulo(titulo);
        nota.setContenidoTexto(contenido);
        nota.setRutaImagen(rutaImagen);
        nota.setRutaAudio(rutaAudio);
        nota.setTranscripcionAudio(transcripcionAudio);
        nota.setFechaCreacion(fechaActual);
        nota.setFechaModificacion(fechaActual);

        long id = repositorioNotas.crearNota(nota);

        if (id > 0) {
            Toast.makeText(this, "Nota guardada con éxito", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error al guardar la nota", Toast.LENGTH_SHORT).show();
        }
    }

    private String obtenerFechaActual() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }
}
