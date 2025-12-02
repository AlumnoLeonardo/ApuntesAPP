package com.example.apuntesapp;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * ModeloLibro
 * Representa la información útil de un libro para la app.
 */
public class ModeloLibro {

    private String titulo;
    private String autor;
    private String miniaturaUrl;

    public ModeloLibro(String titulo, String autor, String miniaturaUrl) {
        this.titulo = titulo;
        this.autor = autor;
        this.miniaturaUrl = miniaturaUrl;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getMiniaturaUrl() {
        return miniaturaUrl;
    }

    // ------------------ CLASES PARA JSON DE GOOGLE BOOKS ------------------

    public static class LibroRespuesta {
        @SerializedName("items")
        public List<Item> items;
    }

    public static class Item {
        @SerializedName("id")
        public String id;

        @SerializedName("volumeInfo")
        public VolumeInfo volumeInfo;
    }

    public static class VolumeInfo {
        @SerializedName("title")
        public String title;

        @SerializedName("authors")
        public List<String> authors;

        @SerializedName("imageLinks")
        public ImageLinks imageLinks;
    }

    public static class ImageLinks {
        @SerializedName("thumbnail")
        public String thumbnail;
    }

    /**
     * Helper para convertir un Item de Google Books a nuestro ModeloLibro simple.
     */
    public static ModeloLibro desdeItem(Item item) {
        if (item == null || item.volumeInfo == null) return null;
        String titulo = item.volumeInfo.title;
        String autor = (item.volumeInfo.authors != null && !item.volumeInfo.authors.isEmpty())
                ? item.volumeInfo.authors.get(0)
                : "Autor desconocido";
        String thumb = item.volumeInfo.imageLinks != null
                ? item.volumeInfo.imageLinks.thumbnail
                : null;

        return new ModeloLibro(titulo, autor, thumb);
    }
}
