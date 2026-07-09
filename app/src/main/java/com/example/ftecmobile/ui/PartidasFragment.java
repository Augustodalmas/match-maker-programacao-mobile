package com.example.ftecmobile.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import com.example.ftecmobile.R;
import com.example.ftecmobile.Utils.SessionManager;
import com.example.ftecmobile.adapter.PartidaAdapter;
import com.example.ftecmobile.database.Entity.ParticipacaoEntity;
import com.example.ftecmobile.database.Entity.PartidaEntity;
import com.example.ftecmobile.repository.ParticipacaoRepository;
import com.example.ftecmobile.repository.PartidaRepository;
import com.example.ftecmobile.repository.QuadraRepository;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PartidasFragment extends Fragment {

    private List<PartidaEntity> todasMinhas = new ArrayList<>();
    private Map<Integer, String> statusParticipacaoPorPartida = new HashMap<>();
    private Map<Integer, Integer> vagasConfirmadasPorPartida = new HashMap<>();
    private Map<Integer, Float> precoPorPartida = new HashMap<>();

    private RecyclerView recycler;
    private int chipAtivo = R.id.chipConfirmadas;
    private String filtroBusca = "";
    private Date filtroData = null;

    private PartidaRepository repo;
    private ParticipacaoRepository participacaoRepository;
    private QuadraRepository quadraRepository;
    private Chip chipConvidadas;

    @Override
    public View onCreateView(LayoutInflater inf, ViewGroup c, Bundle b) {
        return inf.inflate(R.layout.fragment_partidas, c, false);
    }

    @Override
    public void onViewCreated(View v, Bundle b) {
        super.onViewCreated(v, b);

        recycler = v.findViewById(R.id.recyclerPartidas);
        recycler.setLayoutManager(new LinearLayoutManager(getContext()));

        repo = new PartidaRepository(requireContext());
        participacaoRepository = new ParticipacaoRepository(requireContext());
        quadraRepository = new QuadraRepository(requireContext());
        chipConvidadas = v.findViewById(R.id.chipConvidadas);

        carregarPartidas();

        ChipGroup chipGroup = v.findViewById(R.id.chipGroupFiltro);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                chipAtivo = checkedIds.get(0);
                aplicarFiltros();
            }
        });

        EditText etBusca = v.findViewById(R.id.txtDataSelecionada);
        etBusca.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                filtroBusca = s.toString().trim().toLowerCase();
                aplicarFiltros();
            }
        });

        v.findViewById(R.id.btnEscolherData).setOnClickListener(btn -> {
            Calendar c2 = Calendar.getInstance();
            new DatePickerDialog(requireContext(), (picker, year, month, day) -> {
                Calendar sel = Calendar.getInstance();
                sel.set(year, month, day, 0, 0, 0);
                sel.set(Calendar.MILLISECOND, 0);
                filtroData = sel.getTime();
                aplicarFiltros();
            }, c2.get(Calendar.YEAR), c2.get(Calendar.MONTH), c2.get(Calendar.DAY_OF_MONTH)).show();
        });

        v.findViewById(R.id.btnFiltros).setOnClickListener(btn -> {
            filtroData = null;
            filtroBusca = "";
            etBusca.setText("");
            aplicarFiltros();
        });
    }

    private void carregarPartidas() {
        int idJogador = SessionManager.getIdUsuarioLogado(requireContext());

        if (idJogador == -1) {
            Toast.makeText(requireContext(), "Sessão expirada, faça login novamente.", Toast.LENGTH_SHORT).show();
            return;
        }

        participacaoRepository.listarPorJogador(idJogador, participacoes -> {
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
                todasMinhas = new ArrayList<>();
                statusParticipacaoPorPartida = new HashMap<>();
                vagasConfirmadasPorPartida = new HashMap<>();
                precoPorPartida = new HashMap<>();
                chipConvidadas.setText("Convidadas (0)");
                aplicarFiltros();
                return;
            }

            PartidaEntity[] resultados = new PartidaEntity[relevantes.size()];
            String[] statusParticipacao = new String[relevantes.size()];
            int[] restantes = {relevantes.size()};

            for (int i = 0; i < relevantes.size(); i++) {
                int indice = i;
                ParticipacaoEntity participacao = relevantes.get(i);

                repo.buscar(participacao.getIdPartida(), partida -> {
                    if (!isAdded()) return;

                    resultados[indice] = partida;
                    statusParticipacao[indice] = participacao.getStatus();

                    restantes[0]--;
                    if (restantes[0] == 0) {
                        List<PartidaEntity> lista = new ArrayList<>();
                        Map<Integer, String> mapa = new HashMap<>();

                        int totalPendentes = 0;
                        for (int j = 0; j < resultados.length; j++) {
                            PartidaEntity p = resultados[j];
                            if (p == null) continue;
                            lista.add(p);
                            mapa.put(p.getId(), statusParticipacao[j]);
                            if (ParticipacaoEntity.STATUS_PENDENTE.equals(statusParticipacao[j])) {
                                totalPendentes++;
                            }
                        }

                        todasMinhas = lista;
                        statusParticipacaoPorPartida = mapa;
                        chipConvidadas.setText("Convidadas (" + totalPendentes + ")");

                        carregarVagasEPrecos(lista);
                    }
                });
            }
        });
    }

    private void carregarVagasEPrecos(List<PartidaEntity> partidas) {
        if (partidas.isEmpty()) {
            vagasConfirmadasPorPartida = new HashMap<>();
            precoPorPartida = new HashMap<>();
            aplicarFiltros();
            return;
        }

        Map<Integer, Integer> vagasMap = new HashMap<>();
        Map<Integer, Float> precoMap = new HashMap<>();
        int[] restantes = {partidas.size() * 2};

        for (PartidaEntity partida : partidas) {
            int idPartida = partida.getId();

            participacaoRepository.listarPorPartidaEStatus(idPartida, ParticipacaoEntity.STATUS_CONFIRMADO, confirmados -> {
                if (!isAdded()) return;

                vagasMap.put(idPartida, confirmados != null ? confirmados.size() : 0);

                restantes[0]--;
                if (restantes[0] == 0) {
                    vagasConfirmadasPorPartida = vagasMap;
                    precoPorPartida = precoMap;
                    aplicarFiltros();
                }
            });

            quadraRepository.buscarPorId(partida.getIdQuadra(), quadra -> {
                if (!isAdded()) return;

                if (quadra != null) {
                    precoMap.put(idPartida, quadra.getPreco());
                }

                restantes[0]--;
                if (restantes[0] == 0) {
                    vagasConfirmadasPorPartida = vagasMap;
                    precoPorPartida = precoMap;
                    aplicarFiltros();
                }
            });
        }
    }

    private void aplicarFiltros() {
        List<PartidaEntity> filtradas = new ArrayList<>();

        for (PartidaEntity p : todasMinhas) {
            String statusParticipacao = statusParticipacaoPorPartida.get(p.getId());

            if (chipAtivo == R.id.chipFinalizadas) {
                if (!PartidaEntity.STATUS_FINALIZADA.equals(p.getStatus())) continue;
            } else if (chipAtivo == R.id.chipConvidadas) {
                if (!ParticipacaoEntity.STATUS_PENDENTE.equals(statusParticipacao)) continue;
            } else {
                if (!ParticipacaoEntity.STATUS_CONFIRMADO.equals(statusParticipacao)) continue;
            }

            if (!filtroBusca.isEmpty() && !p.getNome().toLowerCase().contains(filtroBusca)) continue;
            if (filtroData != null && !mesmoDia(p.getDataHorario(), filtroData)) continue;

            filtradas.add(p);
        }

        recycler.setAdapter(new PartidaAdapter(filtradas, statusParticipacaoPorPartida, vagasConfirmadasPorPartida, precoPorPartida));
    }

    private boolean mesmoDia(Date a, Date b) {
        if (a == null || b == null) return false;
        Calendar ca = Calendar.getInstance();
        ca.setTime(a);
        Calendar cb = Calendar.getInstance();
        cb.setTime(b);
        return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR)
                && ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR);
    }
}
