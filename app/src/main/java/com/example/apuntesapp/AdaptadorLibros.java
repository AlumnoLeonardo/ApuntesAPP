package com.example.apuntesapp;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.apuntesapp.databinding.ItemLibroBinding;

import java.util.List;

/**
 * AdaptadorLibros
 * Muestra los resultados de libros de la API de Google Books.
 */
public class AdaptadorLibros extends RecyclerView.Adapter<AdaptadorLibros.LibroViewHolder> {

    public interface OnLibroClickListener {
        void onLibroClick(ModeloLibro libro);
    }

    private List<ModeloLibro> listaLibros;
    private final OnLibroClickListener listener;

    public AdaptadorLibros(List<ModeloLibro> listaLibros, OnLibroClickListener listener) {
        this.listaLibros = listaLibros;
        this.listener = listener;
    }

    public void actualizarDatos(List<ModeloLibro> nuevosLibros) {
        this.listaLibros = nuevosLibros;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LibroViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLibroBinding binding = ItemLibroBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new LibroViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LibroViewHolder holder, int position) {
        ModeloLibro libro = listaLibros.get(position);
        holder.enlazar(libro, listener);
    }

    @Override
    public int getItemCount() {
        return listaLibros != null ? listaLibros.size() : 0;
    }

    static class LibroViewHolder extends RecyclerView.ViewHolder {

        private final ItemLibroBinding binding;

        public LibroViewHolder(ItemLibroBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void enlazar(ModeloLibro libro, OnLibroClickListener listener) {
            binding.tvTituloLibro.setText(libro.getTitulo());
            binding.tvAutorLibro.setText(libro.getAutor());
            // Aquí podrías cargar la miniatura con Glide/Picasso usando libro.getMiniaturaUrl()

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onLibroClick(libro);
            });
        }
    }
}
