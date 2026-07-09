package com.example.ftecmobile.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ftecmobile.DTO.UsuarioDTO;
import com.example.ftecmobile.R;
import com.example.ftecmobile.Utils.SessionManager;
import com.example.ftecmobile.adapter.UsuarioAdapter;
import com.example.ftecmobile.database.Callback;
import com.example.ftecmobile.database.Entity.ConviteEntity;
import com.example.ftecmobile.database.Entity.ParticipacaoEntity;
import com.example.ftecmobile.database.Entity.PartidaEntity;
import com.example.ftecmobile.database.Entity.UsuarioEntity;
import com.example.ftecmobile.repository.ConviteRepository;
import com.example.ftecmobile.repository.JogadorRepository;
import com.example.ftecmobile.repository.ParticipacaoRepository;
import com.example.ftecmobile.repository.PartidaRepository;
import com.example.ftecmobile.repository.UsuarioRepository;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ConviteJogadoresFragment extends Fragment {

    private final List<UsuarioDTO> todosJogadores = new ArrayList<>();
    private RecyclerView recycler;
    private String filtroBusca = "";
    private String filtroPosicao = "";

    private ConviteRepository conviteRepository;
    private PartidaRepository partidaRepository;
    private UsuarioRepository usuarioRepository;
    private ParticipacaoRepository participacaoRepository;
    private JogadorRepository jogadorRepository;

    private static final String[] POSICOES = {"Todas", "Goleiro", "Zagueiro", "Lateral", "Meio-Campo", "Atacante"};

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_convite_jogadores, container, false);
    }

    @Override
    public void onViewCreated(View v, Bundle b) {
        recycler = v.findViewById(R.id.recyclerJogadores);
        recycler.setLayoutManager(new LinearLayoutManager(getContext()));

        conviteRepository = new ConviteRepository(requireContext());
        partidaRepository = new PartidaRepository(requireContext());
        usuarioRepository = new UsuarioRepository(requireContext());
        participacaoRepository = new ParticipacaoRepository(requireContext());
        jogadorRepository = new JogadorRepository(requireContext());

        carregarJogadores();

        EditText etBusca = v.findViewById(R.id.txtDataSelecionada);
        etBusca.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                filtroBusca = s.toString().trim().toLowerCase();
                aplicarFiltros();
            }
        });

        v.findViewById(R.id.btnFiltros).setOnClickListener(btn -> mostrarFiltroPosicao(etBusca));
    }

    private void carregarJogadores() {
        int idUsuarioLogado = SessionManager.getIdUsuarioLogado(requireContext());

        usuarioRepository.listarAtivos(usuarios -> {
            if (!isAdded()) return;

            List<UsuarioDTO> candidatos = new ArrayList<>();
            if (usuarios != null) {
                for (UsuarioDTO u : usuarios) {
                    //if (!UsuarioEntity.TIPO_JOGADOR.equals(u.getTipo())) continue;
                    if (u.getId() == idUsuarioLogado) continue;
                    candidatos.add(u);
                }
            }

            carregarMedias(candidatos);
        });
    }


    private void carregarMedias(List<UsuarioDTO> candidatos) {
        if (candidatos.isEmpty()) {
            todosJogadores.clear();
            aplicarFiltros();
            return;
        }

        int[] restantes = {candidatos.size()};

        for (UsuarioDTO usuario : candidatos) {
            jogadorRepository.buscarPorIdUsuario(usuario.getId(), jogador -> {
                if (!isAdded()) return;

                if (jogador != null) {
                    usuario.setMedia(jogador.getMedia());
                }

                restantes[0]--;
                if (restantes[0] == 0) {
                    todosJogadores.clear();
                    todosJogadores.addAll(candidatos);
                    aplicarFiltros();
                }
            });
        }
    }

    private void aplicarFiltros() {
        List<UsuarioDTO> filtrados = new ArrayList<>();

        for (UsuarioDTO u : todosJogadores) {
            String nome = u.getNome() != null ? u.getNome() : "";
            String posicao = u.getPosicao() != null ? u.getPosicao() : "";

            if (!filtroBusca.isEmpty()
                    && !nome.toLowerCase().contains(filtroBusca)
                    && !posicao.toLowerCase().contains(filtroBusca)) {
                continue;
            }

            if (!filtroPosicao.isEmpty() && !posicao.equalsIgnoreCase(filtroPosicao)) {
                continue;
            }

            filtrados.add(u);
        }

        UsuarioAdapter adapter = new UsuarioAdapter(filtrados, true, this::abrirModalConvite);
        recycler.setAdapter(adapter);
    }

    private void abrirModalConvite(UsuarioDTO usuario, UsuarioAdapter.ViewHolder holder) {

        carregarMinhasPartidas(partidas -> {
            if (!isAdded()) return;

            if (partidas == null || partidas.isEmpty()) {
                Toast.makeText(requireContext(), "Você não está em nenhuma partida.", Toast.LENGTH_SHORT).show();
                return;
            }

            View dialogView = LayoutInflater.from(requireContext())
                    .inflate(R.layout.dialog_convidar_jogador, null);

            Spinner spinnerPartidas = dialogView.findViewById(R.id.spinnerPartidas);

            List<String> nomesPartidas = new ArrayList<>();
            for (PartidaEntity partida : partidas) {
                String titulo = partida.getNome() != null ? partida.getNome() : "Partida sem título";
                nomesPartidas.add(titulo);
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    nomesPartidas
            );

            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerPartidas.setAdapter(adapter);

            new AlertDialog.Builder(requireContext())
                    .setTitle("Convidar jogador")
                    .setView(dialogView)
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Confirmar", (dialog, which) -> {
                        int posicaoSelecionada = spinnerPartidas.getSelectedItemPosition();
                        PartidaEntity partidaSelecionada = partidas.get(posicaoSelecionada);

                        conviteRepository.conviteExiste(usuario.getId(), partidaSelecionada.getId(), jaExiste -> {
                            if (!isAdded()) return;

                            if (jaExiste) {
                                Toast.makeText(requireContext(), "Jogador já foi convidado para essa partida.", Toast.LENGTH_SHORT).show();
                                UsuarioAdapter.desabilitarBotaoConvidar(holder);
                                return;
                            }

                            ConviteEntity convite = new ConviteEntity();
                            convite.setIdJogador(usuario.getId());
                            convite.setIdPartida(partidaSelecionada.getId());
                            convite.setDataConvite(new Date());
                            convite.setStatus("PENDENTE");

                            conviteRepository.inserir(convite, resultado -> {
                                if (!isAdded()) return;

                                UsuarioAdapter.desabilitarBotaoConvidar(holder);

                                Toast.makeText(
                                        requireContext(),
                                        "Convite enviado para " + usuario.getNome(),
                                        Toast.LENGTH_SHORT
                                ).show();

                                criarParticipacaoPendente(partidaSelecionada.getId(), usuario.getId());
                            });
                        });
                    })
                    .show();
        });
    }

    private void carregarMinhasPartidas(Callback<List<PartidaEntity>> callback) {
        int idUsuarioLogado = SessionManager.getIdUsuarioLogado(requireContext());

        if (idUsuarioLogado == -1) {
            callback.onResult(new ArrayList<>());
            return;
        }

        participacaoRepository.listarPorJogador(idUsuarioLogado, participacoes -> {
            if (!isAdded()) return;

            List<ParticipacaoEntity> relevantes = new ArrayList<>();
            if (participacoes != null) {
                for (ParticipacaoEntity p : participacoes) {
                    if (ParticipacaoEntity.STATUS_CONFIRMADO.equals(p.getStatus())
                            || ParticipacaoEntity.STATUS_PENDENTE.equals(p.getStatus())) {
                        relevantes.add(p);
                    }
                }
            }

            if (relevantes.isEmpty()) {
                callback.onResult(new ArrayList<>());
                return;
            }

            PartidaEntity[] resultados = new PartidaEntity[relevantes.size()];
            int[] restantes = {relevantes.size()};

            for (int i = 0; i < relevantes.size(); i++) {
                int indice = i;
                partidaRepository.buscar(relevantes.get(i).getIdPartida(), partida -> {
                    if (!isAdded()) return;

                    resultados[indice] = partida;

                    restantes[0]--;
                    if (restantes[0] == 0) {
                        List<PartidaEntity> lista = new ArrayList<>();
                        for (PartidaEntity p : resultados) {
                            if (p != null) lista.add(p);
                        }
                        callback.onResult(lista);
                    }
                });
            }
        });
    }

    private void criarParticipacaoPendente(int idPartida, int idJogador) {
        participacaoRepository.existeParticipacaoJogador(idPartida, idJogador, existe -> {
            if (!isAdded() || existe) return;

            ParticipacaoEntity participacao = new ParticipacaoEntity();
            participacao.setIdPartida(idPartida);
            participacao.setIdJogador(idJogador);
            participacao.setStatus(ParticipacaoEntity.STATUS_PENDENTE);
            participacao.setDataConvite(new Date());

            participacaoRepository.inserir(participacao, novoId -> {
            });
        });
    }

    private void mostrarFiltroPosicao(EditText etBusca) {
        int selecaoAtual = 0;

        for (int i = 1; i < POSICOES.length; i++) {
            if (POSICOES[i].equalsIgnoreCase(filtroPosicao)) {
                selecaoAtual = i;
                break;
            }
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Filtrar por posição")
                .setSingleChoiceItems(POSICOES, selecaoAtual, (dialog, which) -> {
                    filtroPosicao = which == 0 ? "" : POSICOES[which];
                    aplicarFiltros();
                    dialog.dismiss();
                })
                .setNegativeButton("Limpar filtros", (dialog, which) -> {
                    filtroPosicao = "";
                    filtroBusca = "";
                    etBusca.setText("");
                    aplicarFiltros();
                })
                .show();
    }
}