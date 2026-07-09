package com.example.ftecmobile.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.ftecmobile.R;
import com.example.ftecmobile.Utils.Util;
import com.example.ftecmobile.database.Entity.FeedbackEntity;
import com.example.ftecmobile.database.Entity.PartidaEntity;

import java.util.List;
import java.util.Map;

/**
 * Lista de avaliações recebidas por um jogador (AvaliacoesFragment). Cada
 * item é um FeedbackEntity, cruzado com o nome/data da PartidaEntity dele.
 */
public class AvaliacaoAdapter extends RecyclerView.Adapter<AvaliacaoAdapter.ViewHolder> {

    private final List<FeedbackEntity> lista;
    private final Map<Integer, PartidaEntity> partidasPorId;

    public AvaliacaoAdapter(List<FeedbackEntity> lista, Map<Integer, PartidaEntity> partidasPorId) {
        this.lista = lista;
        this.partidasPorId = partidasPorId;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtNomePartida, txtDataAvaliacao, txtComentarioAvaliacao;
        RatingBar ratingAvaliacao;

        public ViewHolder(View v) {
            super(v);
            txtNomePartida = v.findViewById(R.id.txtNomePartida);
            txtDataAvaliacao = v.findViewById(R.id.txtDataAvaliacao);
            txtComentarioAvaliacao = v.findViewById(R.id.txtComentarioAvaliacao);
            ratingAvaliacao = v.findViewById(R.id.ratingAvaliacao);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_avaliacao, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder h, int position) {
        FeedbackEntity feedback = lista.get(position);
        PartidaEntity partida = partidasPorId.get(feedback.getIdPartida());

        h.txtNomePartida.setText(partida != null && partida.getNome() != null ? partida.getNome() : "Partida");
        h.txtDataAvaliacao.setText(partida != null ? Util.getDataFormatada(partida.getDataHorario(), "dd/MM/yyyy") : "");
        h.ratingAvaliacao.setRating(feedback.getNota());

        String comentario = feedback.getComentario();
        h.txtComentarioAvaliacao.setText(comentario != null && !comentario.isEmpty() ? comentario : "Sem comentário.");
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }
}
