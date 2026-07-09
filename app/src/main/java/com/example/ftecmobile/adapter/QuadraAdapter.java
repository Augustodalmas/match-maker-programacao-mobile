package com.example.ftecmobile.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.ftecmobile.R;
import com.example.ftecmobile.database.Entity.PropriedadeEntity;
import com.example.ftecmobile.database.Entity.QuadraEntity;

import java.util.List;
import java.util.Map;

public class QuadraAdapter extends RecyclerView.Adapter<QuadraAdapter.ViewHolder> {

    public interface OnQuadraClickListener {
        void onQuadraClick(QuadraEntity quadra);
    }

    private final List<QuadraEntity> lista;
    private final Map<Integer, PropriedadeEntity> propriedadesPorId;
    private final OnQuadraClickListener listener;

    public QuadraAdapter(List<QuadraEntity> lista, Map<Integer, PropriedadeEntity> propriedadesPorId, OnQuadraClickListener listener) {
        this.lista = lista;
        this.propriedadesPorId = propriedadesPorId;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtNome, txtPreco, txtHorario, txtEndereco;
        Button btnEditar, btnExcluir;

        public ViewHolder(View v) {
            super(v);
            txtNome = v.findViewById(R.id.txtNome);
            txtPreco = v.findViewById(R.id.txtPreco);
            txtHorario = v.findViewById(R.id.txtHorario);
            txtEndereco = v.findViewById(R.id.txtEndereco);
            btnEditar = v.findViewById(R.id.btnEditar);
            btnExcluir = v.findViewById(R.id.btnExcluir);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_quadra, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder h, int position) {
        QuadraEntity quadra = lista.get(position);

        h.txtNome.setText(quadra.getNome() != null ? quadra.getNome() : "Quadra sem nome");
        h.txtPreco.setText(String.format("R$ %.2f/hora", quadra.getPreco()));
        h.txtHorario.setText(quadra.getDescricao() != null ? quadra.getDescricao() : "");

        PropriedadeEntity propriedade = propriedadesPorId.get(quadra.getIdPropriedade());
        if (propriedade != null) {
            String endereco = propriedade.getRua() + ", " + propriedade.getNumero()
                    + " - " + propriedade.getBairro() + ", " + propriedade.getCidade()
                    + "/" + propriedade.getEstado();
            h.txtEndereco.setText(endereco);
        } else {
            h.txtEndereco.setText("Endereço não encontrado");
        }

        // Editar/excluir quadra ainda não implementado como botões próprios —
        // clicar no card inteiro já abre a tela de edição.
        h.btnEditar.setVisibility(View.GONE);
        h.btnExcluir.setVisibility(View.GONE);

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onQuadraClick(quadra);
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }
}
