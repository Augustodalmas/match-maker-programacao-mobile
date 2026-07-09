package com.example.ftecmobile.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.example.ftecmobile.DTO.UsuarioDTO;
import com.example.ftecmobile.R;
import com.google.android.material.button.MaterialButton;

import java.util.List;

/**
 * Adapter dedicado à avaliação de companheiros de equipe ao final de uma
 * partida (ResultadoPartidaFragment). Foi separado do UsuarioAdapter porque
 * a UI aqui é bem diferente das outras listas de jogadores (rating bar,
 * campo de comentário e botão de salvar, em vez de Convidar/Aceitar/Remover).
 */
public class UsuarioAvaliarAdapter extends RecyclerView.Adapter<UsuarioAvaliarAdapter.ViewHolder> {

    public interface OnAvaliarSalvarListener {
        void onSalvarAvaliacao(UsuarioDTO usuario, int nota, String comentario, ViewHolder holder);
    }

    private final List<UsuarioDTO> lista;
    private final OnAvaliarSalvarListener avaliarListener;

    public UsuarioAvaliarAdapter(List<UsuarioDTO> lista, OnAvaliarSalvarListener avaliarListener) {
        this.lista = lista;
        this.avaliarListener = avaliarListener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView nome, posicao, mediaPartidas;
        MaterialButton btnAvaliar, btnSalvarAvaliacao;
        android.widget.LinearLayout painelAvaliacao;
        android.widget.RatingBar ratingJogador;
        EditText etComentario;

        public ViewHolder(View v) {
            super(v);
            nome = v.findViewById(R.id.txtNomeJogador);
            posicao = v.findViewById(R.id.txtPosicao);
            mediaPartidas = v.findViewById(R.id.txtMediaPartidas);
            btnAvaliar = v.findViewById(R.id.btnAvaliar);
            btnSalvarAvaliacao = v.findViewById(R.id.btnSalvarAvaliacao);
            painelAvaliacao = v.findViewById(R.id.painelAvaliacao);
            ratingJogador = v.findViewById(R.id.ratingJogador);
            etComentario = v.findViewById(R.id.etComentario);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_avaliar_jogador, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder h, int position) {
        UsuarioDTO usuario = lista.get(position);

        h.nome.setText(usuario.getNome());

        if (usuario.getPosicao() != null && !usuario.getPosicao().isEmpty()) {
            h.posicao.setText(usuario.getPosicao());
            h.posicao.setVisibility(View.VISIBLE);
        } else {
            h.posicao.setVisibility(View.GONE);
        }

        exibirMedia(h, usuario);

        h.painelAvaliacao.setVisibility(View.GONE);
        h.btnAvaliar.setText(usuario.isAvaliado() ? "Editar Avaliação" : "Avaliar");
        h.ratingJogador.setRating(usuario.getNota());
        h.etComentario.setText(usuario.getComentarioAvaliacao());

        h.btnAvaliar.setOnClickListener(v -> {
            boolean visivel = h.painelAvaliacao.getVisibility() == View.VISIBLE;
            h.painelAvaliacao.setVisibility(visivel ? View.GONE : View.VISIBLE);
        });

        h.btnSalvarAvaliacao.setOnClickListener(v -> {
            int notaSelecionada = (int) h.ratingJogador.getRating();
            String comentario = h.etComentario.getText() != null
                    ? h.etComentario.getText().toString().trim()
                    : "";

            if (notaSelecionada <= 0) {
                Toast.makeText(h.itemView.getContext(), "Selecione uma nota.", Toast.LENGTH_SHORT).show();
                return;
            }

            usuario.setNota(notaSelecionada);
            usuario.setComentarioAvaliacao(comentario);
            usuario.setAvaliado(true);

            h.btnAvaliar.setText("Editar Avaliação");
            h.painelAvaliacao.setVisibility(View.GONE);

            if (avaliarListener != null) {
                avaliarListener.onSalvarAvaliacao(usuario, notaSelecionada, comentario, h);
            }
        });
    }

    /**
     * Média de avaliações do jogador (JogadorEntity.media, carregada pelo
     * fragment e guardada em UsuarioDTO.media). Some sem mostrar "0.0" pra
     * quem ainda não recebeu nenhuma avaliação.
     */
    private void exibirMedia(ViewHolder h, UsuarioDTO usuario) {
        if (usuario.getMedia() > 0) {
            h.mediaPartidas.setText("Avaliação: " + String.format("%.1f", usuario.getMedia()));
            h.mediaPartidas.setVisibility(View.VISIBLE);
        } else {
            h.mediaPartidas.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }
}
