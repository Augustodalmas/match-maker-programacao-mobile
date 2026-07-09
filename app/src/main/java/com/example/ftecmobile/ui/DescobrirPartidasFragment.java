package com.example.ftecmobile.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ftecmobile.R;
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

public class DescobrirPartidasFragment extends Fragment {

    private final List<PartidaEntity> todasDisponiveis = new ArrayList<>();
    private Map<Integer, Integer> vagasConfirmadasPorPartida = new HashMap<>();
    private Map<Integer, Float> precoPorPartida = new HashMap<>();

    private RecyclerView recycler;
    private String filtroBusca = "";
    private Date filtroData = null;

    private PartidaRepository repo;
    private ParticipacaoRepository participacaoRepository;
    private QuadraRepository quadraRepository;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_descobrir_partidas, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        recycler = view.findViewById(R.id.recyclerPartidas);
        recycler.setLayoutManager(new LinearLayoutManager(getContext()));

        repo = new PartidaRepository(requireContext());
        participacaoRepository = new ParticipacaoRepository(requireContext());
        quadraRepository = new QuadraRepository(requireContext());

        carregarPartidas();

        EditText etBusca = view.findViewById(R.id.txtDataSelecionada);
        etBusca.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                filtroBusca = s.toString().trim().toLowerCase();
                aplicarFiltros();
            }
        });

        view.findViewById(R.id.btnEscolherData).setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(requireContext(), (picker, year, month, day) -> {
                Calendar sel = Calendar.getInstance();
                sel.set(year, month, day, 0, 0, 0);
                sel.set(Calendar.MILLISECOND, 0);
                filtroData = sel.getTime();
                aplicarFiltros();
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        view.findViewById(R.id.btnFiltros).setOnClickListener(v -> {
            filtroData = null;
            filtroBusca = "";
            etBusca.setText("");
            aplicarFiltros();
        });
    }

    private void carregarPartidas() {

        repo.listar(partidas -> {
            if (!isAdded()) return;
            exibirPartidas(partidas != null ? partidas : new ArrayList<>());
        });
    }

    private void exibirPartidas(List<PartidaEntity> partidas) {
        if (!isAdded()) return;

        todasDisponiveis.clear();
        for (PartidaEntity p : partidas) {
            boolean finalizada = PartidaEntity.STATUS_FINALIZADA.equals(p.getStatus());
            if (!finalizada) todasDisponiveis.add(p);
        }

        carregarVagasEPrecos(todasDisponiveis);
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
        for (PartidaEntity p : todasDisponiveis) {
            if (!filtroBusca.isEmpty() && !p.getNome().toLowerCase().contains(filtroBusca)) continue;
            if (filtroData != null && !mesmoDia(p.getDataHorario(), filtroData)) continue;
            filtradas.add(p);
        }

        recycler.setAdapter(new PartidaAdapter(filtradas, new HashMap<>(), vagasConfirmadasPorPartida, precoPorPartida));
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
