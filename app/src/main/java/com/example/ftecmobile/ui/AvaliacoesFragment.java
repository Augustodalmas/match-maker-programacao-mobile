package com.example.ftecmobile.ui;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.ftecmobile.R;
import com.example.ftecmobile.Utils.SessionManager;
import com.example.ftecmobile.adapter.AvaliacaoAdapter;
import com.example.ftecmobile.database.Entity.FeedbackEntity;
import com.example.ftecmobile.database.Entity.PartidaEntity;
import com.example.ftecmobile.repository.FeedbackRepository;
import com.example.ftecmobile.repository.PartidaRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AvaliacoesFragment extends Fragment {

    private RecyclerView recyclerAvaliacoes;
    private TextView txtContagemAvaliacoes;
    private TextView txtSemAvaliacoes;

    private FeedbackRepository feedbackRepository;
    private PartidaRepository partidaRepository;

    public AvaliacoesFragment() {
        // construtor vazio obrigatório
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_avaliacoes,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(View v, Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        recyclerAvaliacoes = v.findViewById(R.id.recyclerAvaliacoes);
        txtContagemAvaliacoes = v.findViewById(R.id.txtContagemAvaliacoes);
        txtSemAvaliacoes = v.findViewById(R.id.txtSemAvaliacoes);

        recyclerAvaliacoes.setLayoutManager(new LinearLayoutManager(getContext()));

        feedbackRepository = new FeedbackRepository(requireContext());
        partidaRepository = new PartidaRepository(requireContext());

        carregarAvaliacoes();
    }

    private void carregarAvaliacoes() {
        int idUsuario = SessionManager.getIdUsuarioLogado(requireContext());

        if (idUsuario == -1) {
            Toast.makeText(requireContext(), "Sessão expirada, faça login novamente.", Toast.LENGTH_SHORT).show();
            return;
        }

        feedbackRepository.listarPorAvaliado(idUsuario, feedbacks -> {
            if (!isAdded()) return;

            List<FeedbackEntity> lista = feedbacks != null ? feedbacks : new ArrayList<>();

            txtContagemAvaliacoes.setText(" (" + lista.size() + ")");
            txtSemAvaliacoes.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);

            if (lista.isEmpty()) {
                recyclerAvaliacoes.setAdapter(new AvaliacaoAdapter(new ArrayList<>(), new HashMap<>()));
                return;
            }

            Map<Integer, PartidaEntity> partidasPorId = new HashMap<>();
            int[] restantes = {lista.size()};

            for (FeedbackEntity feedback : lista) {
                partidaRepository.buscar(feedback.getIdPartida(), partida -> {
                    if (!isAdded()) return;

                    if (partida != null) {
                        partidasPorId.put(partida.getId(), partida);
                    }

                    restantes[0]--;
                    if (restantes[0] == 0) {
                        recyclerAvaliacoes.setAdapter(new AvaliacaoAdapter(lista, partidasPorId));
                    }
                });
            }
        });
    }
}
