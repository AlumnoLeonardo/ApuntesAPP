package com.example.apuntesapp;

/**
 * ModeloNota
 * Representa una nota en la base de datos.
 * Incluye texto, ruta de imagen, ruta de audio y transcripción.
 */
public class ModeloNota {

    private long id;
    private String titulo;
    private String contenidoTexto;
    private String rutaImagen;
    private String rutaAudio;
    private String transcripcionAudio;
    private String fechaCreacion;
    private String fechaModificacion;

    public ModeloNota() {
    }

    public ModeloNota(long id,
                      String titulo,
                      String contenidoTexto,
                      String rutaImagen,
                      String rutaAudio,
                      String transcripcionAudio,
                      String fechaCreacion,
                      String fechaModificacion) {
        this.id = id;
        this.titulo = titulo;
        this.contenidoTexto = contenidoTexto;
        this.rutaImagen = rutaImagen;
        this.rutaAudio = rutaAudio;
        this.transcripcionAudio = transcripcionAudio;
        this.fechaCreacion = fechaCreacion;
        this.fechaModificacion = fechaModificacion;
    }

    // Getters y Setters

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getContenidoTexto() {
        return contenidoTexto;
    }

    public void setContenidoTexto(String contenidoTexto) {
        this.contenidoTexto = contenidoTexto;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }

    public String getRutaAudio() {
        return rutaAudio;
    }

    public void setRutaAudio(String rutaAudio) {
        this.rutaAudio = rutaAudio;
    }

    public String getTranscripcionAudio() {
        return transcripcionAudio;
    }

    public void setTranscripcionAudio(String transcripcionAudio) {
        this.transcripcionAudio = transcripcionAudio;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(String fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }
}
