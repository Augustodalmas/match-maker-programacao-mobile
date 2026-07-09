package com.example.ftecmobile.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.ftecmobile.DTO.UsuarioDTO;
import com.example.ftecmobile.R;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class UsuarioAdapter extends RecyclerView.Adapter<UsuarioAdapter.ViewHolder> {

    public enum Modo { CONFIRMADO, PENDENTE, ESPERA }

    public interface OnConvidarClickListener {
        void onConvidarClick(UsuarioDTO usuario, ViewHolder holder);
    }

    public interface OnAceitarClickListener {
        void onAceitarClick(UsuarioDTO usuario);
    }

    private List<UsuarioDTO> lista;
    private boolean showBtnConvidar;
    private Modo modo;
    private OnConvidarClickListener convidarClickListener;
    private OnAceitarClickListener aceitarClickListener;

    public UsuarioAdapter(List<UsuarioDTO> lista, boolean showBtnConvidar) {
        this.lista = lista;
        this.showBtnConvidar = showBtnConvidar;
        this.modo = null;
    }

    public UsuarioAdapter(List<UsuarioDTO> lista, boolean showBtnConvidar, OnConvidarClickListener listener) {
        this.lista = lista;
        this.showBtnConvidar = showBtnConvidar;
        this.convidarClickListener = listener;
        this.modo = null;
    }

    public UsuarioAdapter(List<UsuarioDTO> lista, Modo modo) {
        this.lista = lista;
        this.modo = modo;
        this.showBtnConvidar = false;
    }

    public UsuarioAdapter(List<UsuarioDTO> lista, Modo modo, OnAceitarClickListener listener) {
        this.lista = lista;
        this.modo = modo;
        this.showBtnConvidar = false;
        this.aceitarClickListener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView nome, posicao, dataConvite, mediaPartidas;
        public Button btnConvidar;
        MaterialButton btnAceitar;
        ImageButton btnRemoverConvite;

        public ViewHolder(View v) {
            super(v);
            nome = v.findViewById(R.id.txtNomeJogador);
            posicao = v.findViewById(R.id.txtPosicao);
            dataConvite = v.findViewById(R.id.txtDataConvite);
            mediaPartidas = v.findViewById(R.id.txtMediaPartidas);
            btnConvidar = v.findViewById(R.id.btnConvidar);
            btnAceitar = v.findViewById(R.id.btnAceitar);
            btnRemoverConvite = v.findViewById(R.id.btnRemoverConvite);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_usuario, parent, false);

        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder h, int position) {
        UsuarioDTO usuario = lista.get(position);

        h.nome.setText(usuario.getNome());

        h.posicao.setVisibility(View.GONE);
        h.dataConvite.setVisibility(View.GONE);
        h.mediaPartidas.setVisibility(View.GONE);
        h.btnAceitar.setVisibility(View.GONE);
        h.btnRemoverConvite.setVisibility(View.GONE);
        h.btnConvidar.setVisibility(showBtnConvidar ? View.VISIBLE : View.GONE);

        h.btnConvidar.setEnabled(true);
        h.btnConvidar.setText("Convidar");

        if (showBtnConvidar) {
            if (usuario.getPosicao() != null && !usuario.getPosicao().isEmpty()) {
                h.posicao.setText(usuario.getPosicao());
                h.posicao.setVisibility(View.VISIBLE);
            }

            exibirMedia(h, usuario);

            h.btnConvidar.setOnClickListener(v -> {
                if (convidarClickListener != null) {
                    convidarClickListener.onConvidarClick(usuario, h);
                }
            });
        }

        if (modo == null) {
            return;
        }

        switch (modo) {
            case CONFIRMADO:
                if (usuario.getPosicao() != null && !usuario.getPosicao().isEmpty()) {
                    h.posicao.setText(usuario.getPosicao());
                    h.posicao.setVisibility(View.VISIBLE);
                }

                exibirMedia(h, usuario);
                break;

            case PENDENTE:
                if (usuario.getDataConvite() != null) {
                    h.dataConvite.setText("Convidado em " + usuario.getDataConvite());
                    h.dataConvite.setVisibility(View.VISIBLE);
                }

                h.btnRemoverConvite.setVisibility(View.VISIBLE);
                exibirMedia(h, usuario);

                h.btnRemoverConvite.setOnClickListener(v -> {
                    int pos = h.getBindingAdapterPosition();

                    if (pos != RecyclerView.NO_POSITION) {
                        lista.remove(pos);
                        notifyItemRemoved(pos);
                    }
                });
                break;

            case ESPERA:
                if (usuario.getPosicao() != null && !usuario.getPosicao().isEmpty()) {
                    h.posicao.setText(usuario.getPosicao());
                    h.posicao.setVisibility(View.VISIBLE);
                }

                h.btnAceitar.setVisibility(View.VISIBLE);
                h.btnAceitar.setText("Aceitar");

                exibirMedia(h, usuario);

                h.btnAceitar.setOnClickListener(v -> {
                    if (aceitarClickListener != null) {
                        aceitarClickListener.onAceitarClick(usuario);
                    }
                });
                break;
        }
    }

    private void exibirMedia(ViewHolder h, UsuarioDTO usuario) {
        if (usuario.getMedia() > 0) {
            h.mediaPartidas.setText("Avaliação: " + String.format("%.1f", usuario.getMedia()));
            h.mediaPartidas.setVisibility(View.VISIBLE);
        }
    }

    public static void desabilitarBotaoConvidar(ViewHolder h) {
        h.btnConvidar.setText("Convidado");
        h.btnConvidar.setEnabled(false);
        h.btnConvidar.setTextColor(Color.WHITE);
        h.btnConvidar.setBackgroundColor(Color.GRAY);
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }
}