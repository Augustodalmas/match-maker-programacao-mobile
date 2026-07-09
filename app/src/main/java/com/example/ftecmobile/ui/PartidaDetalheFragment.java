package com.example.ftecmobile.ui;

import android.app.AlertDialog;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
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
import com.example.ftecmobile.adapter.UsuarioAdapter;
import com.example.ftecmobile.database.Entity.ParticipacaoEntity;
import com.example.ftecmobile.database.Entity.PartidaEntity;
import com.example.ftecmobile.database.Entity.PropriedadeEntity;
import com.example.ftecmobile.repository.JogadorRepository;
import com.example.ftecmobile.repository.ParticipacaoRepository;
import com.example.ftecmobile.repository.PartidaRepository;
import com.example.ftecmobile.repository.PropriedadeRepository;
import com.example.ftecmobile.repository.QuadraRepository;
import com.example.ftecmobile.repository.UsuarioRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PartidaDetalheFragment extends Fragment {

    private TextView txtNome, txtData, txtEndereco, txtVagas, txtStatus, txtPreco;
    private LinearProgressIndicator progressVagas;
    private RecyclerView recyclerJogadores;
    private TabLayout tabsJogadores;
    private MaterialButton btnParticipar, btnSairPartida, btnFinalizarPartida;

    private List<UsuarioDTO> confirmados = new ArrayList<>();
    private List<UsuarioDTO> pendentes = new ArrayList<>();
    private List<UsuarioDTO> listaEspera = new ArrayList<>();

    private PartidaRepository partidaRepository;
    private ParticipacaoRepository participacaoRepository;
    private UsuarioRepository usuarioRepository;
    private JogadorRepository jogadorRepository;

    private final Map<Integer, Double> mediasPorJogador = new HashMap<>();

    private int maxVagasAtual;
    private int idPartidaAtual;

    public PartidaDetalheFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_partida_detalhe, container, false);
    }

    @Override
    public void onViewCreated(View v, Bundle b) {
        super.onViewCreated(v, b);

        txtNome = v.findViewById(R.id.txtNome);
        txtData = v.findViewById(R.id.txtData);
        txtEndereco = v.findViewById(R.id.txtEndereco);
        txtVagas = v.findViewById(R.id.txtVagas);
        txtStatus = v.findViewById(R.id.txtStatus);
        txtPreco = v.findViewById(R.id.txtPreco);
        progressVagas = v.findViewById(R.id.progressVagas);
        recyclerJogadores = v.findViewById(R.id.recyclerJogadores);
        tabsJogadores = v.findViewById(R.id.tabsJogadores);
        btnParticipar = v.findViewById(R.id.btnParticipar);
        btnSairPartida = v.findViewById(R.id.btnSairPartida);
        btnFinalizarPartida = v.findViewById(R.id.btnFinalizarPartida);

        recyclerJogadores.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerJogadores.setNestedScrollingEnabled(false);

        Bundle args = getArguments();

        if (args == null || !args.containsKey("partidaId")) {
            return;
        }

        int id = args.getInt("partidaId");
        idPartidaAtual = id;

        partidaRepository = new PartidaRepository(requireContext());
        QuadraRepository quadraRepository = new QuadraRepository(requireContext());
        PropriedadeRepository propriedadeRepository = new PropriedadeRepository(requireContext());
        participacaoRepository = new ParticipacaoRepository(requireContext());
        usuarioRepository = new UsuarioRepository(requireContext());
        jogadorRepository = new JogadorRepository(requireContext());

        partidaRepository.buscar(id, partida -> {
            if (!isAdded() || partida == null) return;

            txtNome.setText(partida.getNome());
            txtData.setText(Util.getDataFormatada(partida.getDataHorario(), "dd/MM/yyyy"));
            txtStatus.setText(partida.getStatus());

            quadraRepository.buscarPorId(partida.getIdQuadra(), quadra -> {
                if (!isAdded()) return;

                if (quadra == null) {
                    txtPreco.setText("--");
                    txtEndereco.setText("Endereço não encontrado");
                    return;
                }

                txtPreco.setText(String.format("R$ %.2f", quadra.getPreco()));

                propriedadeRepository.buscarPorId(quadra.getIdPropriedade(), this::exibirEndereco);
            });

            maxVagasAtual = partida.getVagas();

            int idUsuarioLogado = SessionManager.getIdUsuarioLogado(requireContext());
            boolean isCriador = idUsuarioLogado != -1 && partida.getIdCriador() == idUsuarioLogado;

            configurarTabs(isCriador);
            configurarBotoesParticipacao(partida.getId());
            configurarBotaoFinalizar(partida, isCriador);

            carregarConfirmados(partida.getId(), maxVagasAtual);
            carregarPendentes(partida.getId());
            carregarListaEspera(partida.getId());
        });
    }

    private void configurarBotaoFinalizar(PartidaEntity partida, boolean isCriador) {
        boolean jaFinalizada = PartidaEntity.STATUS_FINALIZADA.equals(partida.getStatus());

        if (!isCriador || jaFinalizada) {
            btnFinalizarPartida.setVisibility(View.GONE);
            return;
        }

        btnFinalizarPartida.setVisibility(View.VISIBLE);
        btnFinalizarPartida.setOnClickListener(v -> confirmarFinalizarPartida(partida));
    }

    private void confirmarFinalizarPartida(PartidaEntity partida) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Finalizar partida")
                .setMessage("Tem certeza que deseja finalizar essa partida? Essa ação não pode ser desfeita.")
                .setPositiveButton("Finalizar", (dialog, which) -> finalizarPartida(partida))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void finalizarPartida(PartidaEntity partida) {
        btnFinalizarPartida.setEnabled(false);

        partida.setStatus(PartidaEntity.STATUS_FINALIZADA);

        partidaRepository.atualizar(partida, resultado -> {
            if (!isAdded()) return;

            txtStatus.setText(partida.getStatus());
            btnFinalizarPartida.setVisibility(View.GONE);
            btnParticipar.setVisibility(View.GONE);
            btnSairPartida.setVisibility(View.GONE);

            Toast.makeText(requireContext(), "Partida finalizada!", Toast.LENGTH_SHORT).show();
        });
    }

    private void configurarBotoesParticipacao(int idPartida) {
        int idJogador = SessionManager.getIdUsuarioLogado(requireContext());

        if (idJogador == -1) {
            btnParticipar.setEnabled(false);
            btnSairPartida.setEnabled(false);
            return;
        }

        participacaoRepository.buscarPorPartidaEJogador(idPartida, idJogador, participacao -> {
            if (!isAdded()) return;

            if (participacao == null) {
                atualizarBotoesParticipacao(false);
                return;
            }

            boolean jaEntrou =
                    ParticipacaoEntity.STATUS_ESPERA.equals(participacao.getStatus()) ||
                            ParticipacaoEntity.STATUS_CONFIRMADO.equals(participacao.getStatus());

            atualizarBotoesParticipacao(jaEntrou);
        });

        btnParticipar.setOnClickListener(v -> participar(idPartida, idJogador));
        btnSairPartida.setOnClickListener(v -> sairDaPartida(idPartida, idJogador));
    }

    private void participar(int idPartida, int idJogador) {
        btnParticipar.setEnabled(false);

        participacaoRepository.buscarPorPartidaEJogador(idPartida, idJogador, existente -> {
            if (!isAdded()) return;

            if (existente != null) {
                existente.setStatus(ParticipacaoEntity.STATUS_ESPERA);
                existente.setDataEntrada(new Date());

                participacaoRepository.atualizar(existente, resultado -> {
                    if (!isAdded()) return;

                    atualizarBotoesParticipacao(true);
                    carregarConfirmados(idPartida, maxVagasAtual);
                    carregarPendentes(idPartida);
                    carregarListaEspera(idPartida);

                    Toast.makeText(requireContext(), "Você entrou na lista de espera.", Toast.LENGTH_SHORT).show();
                });
                return;
            }

            ParticipacaoEntity participacao = new ParticipacaoEntity();
            participacao.setIdPartida(idPartida);
            participacao.setIdJogador(idJogador);
            participacao.setStatus(ParticipacaoEntity.STATUS_ESPERA);
            participacao.setDataEntrada(new Date());

            participacaoRepository.inserir(participacao, novoId -> {
                if (!isAdded()) return;

                atualizarBotoesParticipacao(true);
                carregarConfirmados(idPartida, maxVagasAtual);
                carregarPendentes(idPartida);
                carregarListaEspera(idPartida);

                Toast.makeText(requireContext(), "Você entrou na lista de espera.", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void sairDaPartida(int idPartida, int idJogador) {
        btnSairPartida.setEnabled(false);

        participacaoRepository.sair(idPartida, idJogador, resultado -> {
            if (!isAdded()) return;

            atualizarBotoesParticipacao(false);
            carregarConfirmados(idPartida, maxVagasAtual);
            carregarPendentes(idPartida);
            carregarListaEspera(idPartida);
        });
    }

    private void atualizarBotoesParticipacao(boolean jaSolicitou) {
        if (!isAdded()) return;

        btnParticipar.setEnabled(true);
        btnSairPartida.setEnabled(true);

        btnParticipar.setVisibility(jaSolicitou ? View.GONE : View.VISIBLE);
        btnSairPartida.setVisibility(jaSolicitou ? View.VISIBLE : View.GONE);
    }

    private void aceitarJogador(UsuarioDTO usuario) {
        if (confirmados.size() >= maxVagasAtual) {
            Toast.makeText(requireContext(), "Não há vagas disponíveis.", Toast.LENGTH_SHORT).show();
            return;
        }

        participacaoRepository.buscarPorPartidaEJogador(idPartidaAtual, usuario.getId(), participacao -> {
            if (!isAdded() || participacao == null) return;

            participacao.setStatus(ParticipacaoEntity.STATUS_CONFIRMADO);
            participacao.setDataEntrada(new Date());

            participacaoRepository.atualizar(participacao, resultado -> {
                if (!isAdded()) return;

                carregarConfirmados(idPartidaAtual, maxVagasAtual);
                carregarPendentes(idPartidaAtual);
                carregarListaEspera(idPartidaAtual);

                Toast.makeText(requireContext(), usuario.getNome() + " confirmado na partida.", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void exibirEndereco(PropriedadeEntity propriedade) {
        if (!isAdded()) return;

        if (propriedade == null) {
            txtEndereco.setText("Endereço não encontrado");
            return;
        }

        String endereco = propriedade.getRua() + ", " + propriedade.getNumero()
                + " - " + propriedade.getBairro() + ", " + propriedade.getCidade()
                + "/" + propriedade.getEstado();

        txtEndereco.setText(endereco);
    }

    private void configurarTabs(boolean isCriador) {
        if (!isCriador) {
            if (tabsJogadores.getTabCount() > 2) tabsJogadores.removeTabAt(2);
            if (tabsJogadores.getTabCount() > 1) tabsJogadores.removeTabAt(1);
        }

        tabsJogadores.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                atualizarListaAtual();
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void atualizarListaAtual() {
        int pos = tabsJogadores.getSelectedTabPosition();

        if (pos == 1) {
            recyclerJogadores.setAdapter(new UsuarioAdapter(pendentes, UsuarioAdapter.Modo.PENDENTE));
        } else if (pos == 2) {
            recyclerJogadores.setAdapter(new UsuarioAdapter(listaEspera, UsuarioAdapter.Modo.ESPERA, this::aceitarJogador));
        } else {
            recyclerJogadores.setAdapter(new UsuarioAdapter(confirmados, UsuarioAdapter.Modo.CONFIRMADO));
        }
    }

    private void carregarConfirmados(int idPartida, int maxVagas) {
        participacaoRepository.listarPorPartidaEStatus(idPartida, ParticipacaoEntity.STATUS_CONFIRMADO, participacoes -> {
            if (!isAdded()) return;

            if (participacoes == null || participacoes.isEmpty()) {
                confirmados = new ArrayList<>();
                atualizarConfirmados(maxVagas);
                return;
            }

            montarListaUsuarios(participacoes, lista -> {
                confirmados = lista;
                atualizarConfirmados(maxVagas);
            });
        });
    }

    private void carregarPendentes(int idPartida) {
        participacaoRepository.listarPorPartidaEStatus(idPartida, ParticipacaoEntity.STATUS_PENDENTE, participacoes -> {
            if (!isAdded()) return;

            if (participacoes == null || participacoes.isEmpty()) {
                pendentes = new ArrayList<>();
                atualizarPendentes();
                return;
            }

            montarListaUsuarios(participacoes, lista -> {
                pendentes = lista;
                atualizarPendentes();
            });
        });
    }

    private void carregarListaEspera(int idPartida) {
        participacaoRepository.listarPorPartidaEStatus(idPartida, ParticipacaoEntity.STATUS_ESPERA, participacoes -> {
            if (!isAdded()) return;

            if (participacoes == null || participacoes.isEmpty()) {
                listaEspera = new ArrayList<>();
                atualizarListaEspera();
                return;
            }

            montarListaUsuarios(participacoes, lista -> {
                listaEspera = lista;
                atualizarListaEspera();
            });
        });
    }

    private interface ListaUsuariosCallback {
        void onResult(List<UsuarioDTO> lista);
    }

    private void montarListaUsuarios(List<ParticipacaoEntity> participacoes, ListaUsuariosCallback callback) {
        UsuarioDTO[] resultados = new UsuarioDTO[participacoes.size()];
        int[] restantes = {participacoes.size() * 2};

        for (int i = 0; i < participacoes.size(); i++) {
            int indice = i;
            ParticipacaoEntity participacao = participacoes.get(i);

            usuarioRepository.buscarPorId(participacao.getIdJogador(), usuarioDTO -> {
                if (!isAdded()) return;

                if (usuarioDTO != null) {
                    if (participacao.getPosicao() != null) {
                        usuarioDTO.setPosicao(participacao.getPosicao());
                    }

                    if (participacao.getDataConvite() != null) {
                        usuarioDTO.setDataConvite(Util.getDataFormatada(participacao.getDataConvite(), "dd/MM HH:mm"));
                    } else if (participacao.getDataEntrada() != null) {
                        usuarioDTO.setDataConvite(Util.getDataFormatada(participacao.getDataEntrada(), "dd/MM HH:mm"));
                    }
                }

                resultados[indice] = usuarioDTO;
                restantes[0]--;

                if (restantes[0] == 0) {
                    finalizarMontagemLista(resultados, callback);
                }
            });

            jogadorRepository.buscarPorIdUsuario(participacao.getIdJogador(), jogador -> {
                if (!isAdded()) return;

                if (jogador != null) {
                    mediasPorJogador.put(participacao.getIdJogador(), jogador.getMedia());
                }

                restantes[0]--;

                if (restantes[0] == 0) {
                    finalizarMontagemLista(resultados, callback);
                }
            });
        }
    }

    private void finalizarMontagemLista(UsuarioDTO[] resultados, ListaUsuariosCallback callback) {
        if (!isAdded()) return;

        List<UsuarioDTO> lista = new ArrayList<>();

        for (UsuarioDTO u : resultados) {
            if (u == null) continue;

            Double media = mediasPorJogador.get(u.getId());
            if (media != null) {
                u.setMedia(media);
            }

            lista.add(u);
        }

        callback.onResult(lista);
    }

    private void atualizarPendentes() {
        if (!isAdded()) return;

        if (tabsJogadores.getSelectedTabPosition() == 1) {
            recyclerJogadores.setAdapter(new UsuarioAdapter(pendentes, UsuarioAdapter.Modo.PENDENTE));
        }
    }

    private void atualizarListaEspera() {
        if (!isAdded()) return;

        if (tabsJogadores.getSelectedTabPosition() == 2) {
            recyclerJogadores.setAdapter(new UsuarioAdapter(listaEspera, UsuarioAdapter.Modo.ESPERA, this::aceitarJogador));
        }
    }

    private void atualizarConfirmados(int maxVagas) {
        if (!isAdded()) return;

        if (tabsJogadores.getSelectedTabPosition() == 0) {
            recyclerJogadores.setAdapter(new UsuarioAdapter(confirmados, UsuarioAdapter.Modo.CONFIRMADO));
        }

        txtVagas.setText(confirmados.size() + "/" + maxVagas + " vagas");

        int progress = 0;

        if (maxVagas > 0) {
            progress = (int) ((confirmados.size() * 100.0f) / maxVagas);
        }

        progressVagas.setProgress(progress);
    }
}