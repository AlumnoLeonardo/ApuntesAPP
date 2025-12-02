package com.example.apuntesapp;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.apuntesapp.databinding.ActivityNotasGuardadasBinding;
import com.example.apuntesapp.databinding.ItemNotaBinding;

import java.util.List;

/**
 * NotasGuardadasActivity
 * Muestra las notas almacenadas en la BD.
 */
public class NotasGuardadasActivity extends AppCompatActivity {

    private ActivityNotasGuardadasBinding binding;
    private RepositorioNotas repositorioNotas;
    private List<ModeloNota> listaNotas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNotasGuardadasBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repositorioNotas = new RepositorioNotas(this);

        configurarRecycler();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarNotas();
    }

    private void configurarRecycler() {
        binding.recyclerNotas.setLayoutManager(new LinearLayoutManager(this));
    }

    private void cargarNotas() {
        listaNotas = repositorioNotas.listarNotas();
        binding.recyclerNotas.setAdapter(new NotasAdapter(listaNotas, nota -> {
            Intent intent = new Intent(this, DetalleNotaActivity.class);
            intent.putExtra("idNota", nota.getId());
            startActivity(intent);
        }));
    }

    // ---------------- ADAPTER INTERNO ----------------

    public interface OnNotaClickListener {
        void onNotaClick(ModeloNota nota);
    }

    private static class NotasAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<NotasAdapter.NotaViewHolder> {

        private final List<ModeloNota> notas;
        private final OnNotaClickListener listener;

        public NotasAdapter(List<ModeloNota> notas, OnNotaClickListener listener) {
            this.notas = notas;
            this.listener = listener;
        }

        @Override
        public NotaViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            ItemNotaBinding itemBinding = ItemNotaBinding.inflate(
                    android.view.LayoutInflater.from(parent.getContext()),
                    parent,
                    false
            );
            return new NotaViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(NotaViewHolder holder, int position) {
            ModeloNota nota = notas.get(position);
            holder.enlazar(nota, listener);
        }

        @Override
        public int getItemCount() {
            return notas != null ? notas.size() : 0;
        }

        static class NotaViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
            private final ItemNotaBinding binding;

            public NotaViewHolder(ItemNotaBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }

            public void enlazar(ModeloNota nota, OnNotaClickListener listener) {
                binding.tvTituloNota.setText(nota.getTitulo());
                binding.tvFechaNota.setText(nota.getFechaCreacion());
                binding.getRoot().setOnClickListener(v -> {
                    if (listener != null) listener.onNotaClick(nota);
                });
            }
        }
    }
}
