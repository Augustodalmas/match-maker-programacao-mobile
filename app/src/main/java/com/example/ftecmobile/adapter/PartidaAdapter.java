package com.example.ftecmobile.adapter;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.ftecmobile.R;
import com.example.ftecmobile.Utils.Util;
import com.example.ftecmobile.database.Entity.ParticipacaoEntity;
import com.example.ftecmobile.database.Entity.PartidaEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PartidaAdapter
        extends RecyclerView.Adapter<PartidaAdapter.VH> {

    private final List<PartidaEntity> lista;

    // idPartida -> status da participação do usuário logado nela (CONFIRMADO/
    // PENDENTE), idPartida -> nº de confirmados, idPartida -> preço da quadra.
    // Mapas vazios são seguros (tratados como "sem informação").
    private final Map<Integer, String> statusParticipacaoPorPartida;
    private final Map<Integer, Integer> vagasConfirmadasPorPartida;
    private final Map<Integer, Float> precoPorPartida;

    public PartidaAdapter(List<PartidaEntity> lista,
                           Map<Integer, String> statusParticipacaoPorPartida,
                           Map<Integer, Integer> vagasConfirmadasPorPartida,
                           Map<Integer, Float> precoPorPartida) {
        this.lista = lista;
        this.statusParticipacaoPorPartida = statusParticipacaoPorPartida != null ? statusParticipacaoPorPartida : new HashMap<>();
        this.vagasConfirmadasPorPartida = vagasConfirmadasPorPartida != null ? vagasConfirmadasPorPartida : new HashMap<>();
        this.precoPorPartida = precoPorPartida != null ? precoPorPartida : new HashMap<>();
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent,
                                 int viewType) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_partida,
                        parent,
                        false);

        return new VH(view);
    }

    @Override
    public void onBindViewHolder(VH h, int position) {

        PartidaEntity p = lista.get(position);

        h.nome.setText(p.getNome());
        h.data.setText(Util.getDataFormatada(p.getDataHorario(), "dd/MM/yyyy HH:mm"));

        Integer vagasConfirmadas = vagasConfirmadasPorPartida.get(p.getId());
        h.vagas.setText((vagasConfirmadas != null ? vagasConfirmadas : 0) + "/" + p.getVagas());

        Float preco = precoPorPartida.get(p.getId());
        h.preco.setText(preco != null ? String.format("R$ %.2f", preco) : "--");

        boolean finalizada = PartidaEntity.STATUS_FINALIZADA.equals(p.getStatus());
        String statusParticipacao = statusParticipacaoPorPartida.get(p.getId());
        boolean pendente = ParticipacaoEntity.STATUS_PENDENTE.equals(statusParticipacao);
        boolean confirmado = ParticipacaoEntity.STATUS_CONFIRMADO.equals(statusParticipacao);

        if (finalizada) {
            h.status.setText("Finalizada");
            h.status.setTextColor(0xFF6B6B6B);
            h.btn.setText("Ver Detalhes");
            h.txtConfirmado.setVisibility(View.GONE);
        } else if (pendente) {
            h.status.setText("Pendente");
            h.status.setTextColor(0xFFEF6C00);
            h.btn.setText("Ver mais");
            h.txtConfirmado.setText("⏳ CONVITE PENDENTE");
            h.txtConfirmado.setTextColor(0xFFEF6C00);
            h.txtConfirmado.setVisibility(View.VISIBLE);
        } else {
            h.status.setText("Confirmada");
            h.status.setTextColor(0xFF2E7D32);
            h.btn.setText("Ver mais");
            h.txtConfirmado.setText("✔ VAGA CONFIRMADA");
            h.txtConfirmado.setTextColor(0xFF2E7D32);
            h.txtConfirmado.setVisibility(confirmado ? View.VISIBLE : View.GONE);
        }

        h.btn.setOnClickListener(v -> {

            Bundle b = new Bundle();
            b.putInt("partidaId", p.getId());

            Util.navigateToFragment(
                    v,
                    finalizada ? R.id.resultadoPartidaFragment : R.id.partidaDetalheFragment,
                    b
            );
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    class VH extends RecyclerView.ViewHolder {

        TextView nome;
        TextView data;
        TextView txtConfirmado;
        TextView status;
        TextView vagas;
        TextView preco;
        Button btn;

        VH(View v) {
            super(v);

            nome = v.findViewById(R.id.txtNome);
            data = v.findViewById(R.id.txtData);
            txtConfirmado = v.findViewById(R.id.txtConfirmado);
            status = v.findViewById(R.id.txtStatus);
            vagas = v.findViewById(R.id.txtVagas);
            preco = v.findViewById(R.id.txtPreco);
            btn = v.findViewById(R.id.btnVerMais);
        }
    }
}
