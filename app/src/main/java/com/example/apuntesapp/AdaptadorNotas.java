package com.example.apuntesapp;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.apuntesapp.databinding.ItemNotaBinding;

import java.util.List;

/**
 * AdaptadorNotas
 * Muestra las notas guardadas desde SQLite.
 */
public class AdaptadorNotas extends RecyclerView.Adapter<AdaptadorNotas.NotaViewHolder> {

    public interface OnNotaClickListener {
        void onNotaClick(ModeloNota nota);
    }

    private List<ModeloNota> listaNotas;
    private final OnNotaClickListener listener;

    public AdaptadorNotas(List<ModeloNota> listaNotas, OnNotaClickListener listener) {
        this.listaNotas = listaNotas;
        this.listener = listener;
    }

    public void actualizar(List<ModeloNota> nuevasNotas) {
        this.listaNotas = nuevasNotas;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNotaBinding binding = ItemNotaBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new NotaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull NotaViewHolder holder, int position) {
        ModeloNota nota = listaNotas.get(position);
        holder.enlazar(nota, listener);
    }

    @Override
    public int getItemCount() {
        return listaNotas != null ? listaNotas.size() : 0;
    }

    static class NotaViewHolder extends RecyclerView.ViewHolder {

        private final ItemNotaBinding binding;

        public NotaViewHolder(ItemNotaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void enlazar(ModeloNota nota, OnNotaClickListener listener) {

            binding.tvTituloNota.setText(nota.getTitulo());
            binding.tvFechaNota.setText(nota.getFechaCreacion());

            // Evento de clic
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onNotaClick(nota);
            });
        }
    }
}
