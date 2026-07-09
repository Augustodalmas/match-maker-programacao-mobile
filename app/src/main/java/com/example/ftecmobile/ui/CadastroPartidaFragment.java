package com.example.ftecmobile.ui;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.ftecmobile.R;
import com.example.ftecmobile.Utils.SessionManager;
import com.example.ftecmobile.Utils.Util;
import com.example.ftecmobile.database.Entity.ParticipacaoEntity;
import com.example.ftecmobile.database.Entity.PartidaEntity;
import com.example.ftecmobile.database.Entity.QuadraEntity;
import com.example.ftecmobile.repository.ParticipacaoRepository;
import com.example.ftecmobile.repository.PartidaRepository;
import com.example.ftecmobile.repository.QuadraRepository;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class CadastroPartidaFragment extends Fragment {

    EditText etNome, etData, etHorario, etQuantidadeVagas, etQuadra;
    Button btnCadastrar;

    private PartidaRepository partidaRepository;
    private QuadraRepository quadraRepository;
    private ParticipacaoRepository participacaoRepository;

    private List<QuadraEntity> quadras = new ArrayList<>();
    private Integer idQuadraSelecionada = null;

    private Integer dataAno, dataMes, dataDia;
    private Integer horaSelecionada, minutoSelecionado;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_cadastrar_partida,
                container,
                false
        );

        partidaRepository = new PartidaRepository(requireContext());
        quadraRepository = new QuadraRepository(requireContext());
        participacaoRepository = new ParticipacaoRepository(requireContext());

        etNome = view.findViewById(R.id.etNome);
        etData = view.findViewById(R.id.etData);
        etHorario = view.findViewById(R.id.etHorario);
        etQuantidadeVagas = view.findViewById(R.id.etQuantidadeVagas);
        etQuadra = view.findViewById(R.id.etQuadra);

        btnCadastrar = view.findViewById(R.id.btnCadastrar);

        etQuadra.setFocusable(false);
        etQuadra.setClickable(true);
        etQuadra.setCursorVisible(false);

        carregarQuadras();

        etQuadra.setOnClickListener(v -> mostrarSelecaoQuadra());

        etData.setFocusable(false);
        etData.setClickable(true);
        etData.setCursorVisible(false);
        etData.setOnClickListener(v -> mostrarSelecaoData());

        etHorario.setFocusable(false);
        etHorario.setClickable(true);
        etHorario.setCursorVisible(false);
        etHorario.setOnClickListener(v -> mostrarSelecaoHorario());

        btnCadastrar.setOnClickListener(v -> {

            if (!Util.validarObrigatorio(etNome, "Obrigatório")) return;

            if (dataAno == null) {
                Toast.makeText(requireContext(), "Selecione a data", Toast.LENGTH_SHORT).show();
                return;
            }

            if (horaSelecionada == null) {
                Toast.makeText(requireContext(), "Selecione o horário", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!Util.validarObrigatorio(etQuantidadeVagas, "Obrigatório")) return;
            if (!Util.validarNumerico(etQuantidadeVagas, "Quantidade inválida")) return;

            if (idQuadraSelecionada == null) {
                Toast.makeText(requireContext(), "Selecione uma quadra", Toast.LENGTH_SHORT).show();
                return;
            }

            int idCriador = SessionManager.getIdUsuarioLogado(requireContext());
            if (idCriador == -1) {
                Toast.makeText(requireContext(), "Sessão expirada, faça login novamente.", Toast.LENGTH_SHORT).show();
                return;
            }

            Calendar cal = Calendar.getInstance();
            cal.set(dataAno, dataMes, dataDia, horaSelecionada, minutoSelecionado, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Date dataHorario = cal.getTime();

            PartidaEntity partida = new PartidaEntity();
            partida.setNome(etNome.getText().toString().trim());
            partida.setDataHorario(dataHorario);
            partida.setIdQuadra(idQuadraSelecionada);
            partida.setVagas(Integer.parseInt(etQuantidadeVagas.getText().toString().trim()));
            partida.setIdCriador(idCriador);
            partida.setStatus(PartidaEntity.STATUS_CONFIRMADA);

            btnCadastrar.setEnabled(false);

            partidaRepository.inserir(partida, idPartidaGerada -> {
                if (!isAdded()) return;

                ParticipacaoEntity participacaoCriador = new ParticipacaoEntity();
                participacaoCriador.setIdPartida(idPartidaGerada.intValue());
                participacaoCriador.setIdJogador(idCriador);
                participacaoCriador.setStatus(ParticipacaoEntity.STATUS_CONFIRMADO);
                participacaoCriador.setDataEntrada(new Date());

                participacaoRepository.inserir(participacaoCriador, participacaoId -> {
                    if (!isAdded()) return;

                    Toast.makeText(requireContext(), "Cadastro realizado!", Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(view).popBackStack();
                });
            });
        });

        return view;
    }

    private void carregarQuadras() {
        quadraRepository.listarTodas(lista -> {
            if (!isAdded()) return;
            quadras = lista != null ? lista : new ArrayList<>();
        });
    }

    private void mostrarSelecaoQuadra() {
        if (quadras.isEmpty()) {
            Toast.makeText(requireContext(), "Nenhuma quadra cadastrada.", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] nomes = new String[quadras.size()];
        for (int i = 0; i < quadras.size(); i++) {
            QuadraEntity q = quadras.get(i);
            nomes[i] = q.getNome() != null ? q.getNome() : "Quadra sem nome";
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Selecionar quadra")
                .setItems(nomes, (dialog, which) -> {
                    QuadraEntity selecionada = quadras.get(which);
                    idQuadraSelecionada = selecionada.getId();
                    etQuadra.setText(selecionada.getNome());
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarSelecaoData() {
        Calendar c = Calendar.getInstance();
        if (dataAno != null) {
            c.set(dataAno, dataMes, dataDia);
        }

        new DatePickerDialog(requireContext(), (picker, year, month, day) -> {
            dataAno = year;
            dataMes = month;
            dataDia = day;
            etData.setText(String.format("%02d/%02d/%04d", day, month + 1, year));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void mostrarSelecaoHorario() {
        Calendar c = Calendar.getInstance();
        int horaAtual = horaSelecionada != null ? horaSelecionada : c.get(Calendar.HOUR_OF_DAY);
        int minutoAtual = minutoSelecionado != null ? minutoSelecionado : c.get(Calendar.MINUTE);

        new TimePickerDialog(requireContext(), (picker, hourOfDay, minute) -> {
            horaSelecionada = hourOfDay;
            minutoSelecionado = minute;
            etHorario.setText(String.format("%02d:%02d", hourOfDay, minute));
        }, horaAtual, minutoAtual, true).show();
    }
}
