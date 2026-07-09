package com.example.ftecmobile.ui;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.ftecmobile.DTO.UsuarioDTO;
import com.example.ftecmobile.R;
import com.example.ftecmobile.Utils.SessionManager;
import com.example.ftecmobile.Utils.Util;
import com.example.ftecmobile.adapter.UsuarioAvaliarAdapter;
import com.example.ftecmobile.database.Entity.FeedbackEntity;
import com.example.ftecmobile.database.Entity.ParticipacaoEntity;
import com.example.ftecmobile.repository.FeedbackRepository;
import com.example.ftecmobile.repository.ParticipacaoRepository;
import com.example.ftecmobile.repository.PartidaRepository;
import com.example.ftecmobile.repository.UsuarioRepository;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ResultadoPartidaFragment extends Fragment {

    private TextView txtNome, txtData, txtResultado, txtPlacar;
    private RecyclerView recyclerAvaliacao;
    private MaterialButton btnEnviarAvaliacao;

    private ParticipacaoRepository participacaoRepository;
    private UsuarioRepository usuarioRepository;
    private FeedbackRepository feedbackRepository;

    private int idPartidaAtual;
    private int idUsuarioLogado;

    private final Map<Integer, Integer> idFeedbackPorJogador = new HashMap<>();

    public ResultadoPartidaFragment() {
        // construtor vazio obrigatório
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_resultado_partida, container, false);
    }

    @Override
    public void onViewCreated(View v, Bundle b) {
        super.onViewCreated(v, b);

        txtNome = v.findViewById(R.id.txtNome);
        txtData = v.findViewById(R.id.txtData);
        txtResultado = v.findViewById(R.id.txtResultado);
        txtPlacar = v.findViewById(R.id.txtPlacar);
        recyclerAvaliacao = v.findViewById(R.id.recyclerAvaliacao);
        btnEnviarAvaliacao = v.findViewById(R.id.btnEnviarAvaliacao);

        recyclerAvaliacao.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerAvaliacao.setNestedScrollingEnabled(false);

        Bundle args = getArguments();

        if (args == null || !args.containsKey("partidaId")) {
            return;
        }

        idPartidaAtual = args.getInt("partidaId");
        idUsuarioLogado = SessionManager.getIdUsuarioLogado(requireContext());

        PartidaRepository partidaRepository = new PartidaRepository(requireContext());
        participacaoRepository = new ParticipacaoRepository(requireContext());
        usuarioRepository = new UsuarioRepository(requireContext());
        feedbackRepository = new FeedbackRepository(requireContext());

        partidaRepository.buscar(idPartidaAtual, partida -> {
            if (!isAdded() || partida == null) {
                return;
            }

            txtNome.setText(partida.getNome());
            txtData.setText(Util.getDataFormatada(partida.getDataHorario(), "dd/MM/yyyy"));

            txtResultado.setText("VITÓRIA");
            txtPlacar.setText("5 x 3");

            carregarEquipe(idPartidaAtual);
        });

        btnEnviarAvaliacao.setOnClickListener(view -> {
            Toast.makeText(requireContext(), "Avaliações salvas!", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(view).popBackStack();
        });
    }

    private void carregarEquipe(int idPartida) {
        participacaoRepository.listarPorPartidaEStatus(idPartida, ParticipacaoEntity.STATUS_CONFIRMADO, participacoes -> {
            if (!isAdded()) return;

            List<ParticipacaoEntity> companheiros = new ArrayList<>();
            if (participacoes != null) {
                for (ParticipacaoEntity p : participacoes) {
                    if (p.getIdJogador() != idUsuarioLogado) {
                        companheiros.add(p);
                    }
                }
            }

            if (companheiros.isEmpty()) {
                exibirEquipe(new ArrayList<>());
                return;
            }

            UsuarioDTO[] usuarios = new UsuarioDTO[companheiros.size()];
            FeedbackEntity[] feedbacks = new FeedbackEntity[companheiros.size()];
            int[] restantes = {companheiros.size() * 2};

            for (int i = 0; i < companheiros.size(); i++) {
                int indice = i;
                int idJogador = companheiros.get(i).getIdJogador();

                usuarioRepository.buscarPorId(idJogador, dto -> {
                    if (!isAdded()) return;
                    usuarios[indice] = dto;

                    restantes[0]--;
                    if (restantes[0] == 0) montarEquipe(usuarios, feedbacks);
                });

                feedbackRepository.buscar(idPartida, idJogador, idUsuarioLogado, feedback -> {
                    if (!isAdded()) return;
                    feedbacks[indice] = feedback;

                    restantes[0]--;
                    if (restantes[0] == 0) montarEquipe(usuarios, feedbacks);
                });
            }
        });
    }

    private void montarEquipe(UsuarioDTO[] usuarios, FeedbackEntity[] feedbacks) {
        List<UsuarioDTO> equipe = new ArrayList<>();

        for (int i = 0; i < usuarios.length; i++) {
            UsuarioDTO dto = usuarios[i];
            if (dto == null) continue;

            FeedbackEntity feedback = feedbacks[i];
            if (feedback != null) {
                dto.setNota(feedback.getNota());
                dto.setComentarioAvaliacao(feedback.getComentario());
                dto.setAvaliado(true);
                idFeedbackPorJogador.put(dto.getId(), feedback.getId());
            }

            equipe.add(dto);
        }

        exibirEquipe(equipe);
    }

    private void exibirEquipe(List<UsuarioDTO> equipe) {
        if (!isAdded()) return;

        recyclerAvaliacao.setAdapter(new UsuarioAvaliarAdapter(equipe, this::salvarAvaliacao));
    }

    private void salvarAvaliacao(UsuarioDTO usuario, int nota, String comentario, UsuarioAvaliarAdapter.ViewHolder holder) {
        FeedbackEntity feedback = new FeedbackEntity();

        Integer idExistente = idFeedbackPorJogador.get(usuario.getId());
        if (idExistente != null) {
            feedback.setId(idExistente);
        }

        feedback.setIdPartida(idPartidaAtual);
        feedback.setIdAvaliado(usuario.getId());
        feedback.setIdAvaliador(idUsuarioLogado);
        feedback.setNota(nota);
        feedback.setComentario(comentario);
        feedback.setDataAvaliacao(new Date());

        feedbackRepository.salvar(feedback, resultado -> {
            if (!isAdded()) return;

            idFeedbackPorJogador.put(usuario.getId(), feedback.getId());
            Toast.makeText(requireContext(), "Avaliação de " + usuario.getNome() + " salva!", Toast.LENGTH_SHORT).show();
        });
    }
}
