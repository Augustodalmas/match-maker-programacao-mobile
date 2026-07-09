package com.example.ftecmobile.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.example.ftecmobile.R;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Encapsula o esquema de seleção de horário (início/fim) e dias disponíveis
 * usado tanto no cadastro de quadra do fluxo de Login quanto na aba Perfil,
 * a partir do layout compartilhado layout_dias_horario_quadra.xml.
 */
public class QuadraHorarioDiasHelper {

    private static final String[] HORAS;

    static {
        HORAS = new String[24];
        for (int i = 0; i < 24; i++) {
            HORAS[i] = String.format("%02d:00", i);
        }
    }

    private static final int[] CHIP_IDS = {
            R.id.chipSeg, R.id.chipTer, R.id.chipQua, R.id.chipQui,
            R.id.chipSex, R.id.chipSab, R.id.chipDom
    };

    private static final String[] NOMES_DIAS = {"SEG", "TER", "QUA", "QUI", "SEX", "SAB", "DOM"};

    private final Context context;
    private final EditText etHorarioInicio;
    private final EditText etHorarioFim;
    private final ChipGroup chipGroupDias;

    public QuadraHorarioDiasHelper(Context context, View root) {
        this.context = context;
        etHorarioInicio = root.findViewById(R.id.etHorarioInicio);
        etHorarioFim = root.findViewById(R.id.etHorarioFim);
        chipGroupDias = root.findViewById(R.id.chipGroupDias);

        etHorarioInicio.setOnClickListener(v ->
                selecionarHora("Horário de início", etHorarioInicio, -1)
        );

        etHorarioFim.setOnClickListener(v -> {
            int minIdx = indexHoraSelecionada(etHorarioInicio) + 1;
            selecionarHora("Horário de encerramento", etHorarioFim, minIdx);
        });
    }

    public boolean validar() {
        if (etHorarioInicio.getText() == null || etHorarioInicio.getText().toString().trim().isEmpty()) {
            Toast.makeText(context, "Selecione o horário de início", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (etHorarioFim.getText() == null || etHorarioFim.getText().toString().trim().isEmpty()) {
            Toast.makeText(context, "Selecione o horário de encerramento", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (getDiasSelecionados().isEmpty()) {
            Toast.makeText(context, "Selecione ao menos um dia disponível", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    public List<String> getDiasSelecionados() {
        List<String> dias = new ArrayList<>();

        for (int i = 0; i < CHIP_IDS.length; i++) {
            Chip chip = chipGroupDias.findViewById(CHIP_IDS[i]);

            if (chip != null && chip.isChecked()) {
                dias.add(NOMES_DIAS[i]);
            }
        }

        return dias;
    }

    public String montarDescricao() {
        return "Dias: " + String.join(", ", getDiasSelecionados())
                + " | Horário: " + etHorarioInicio.getText() + " às " + etHorarioFim.getText();
    }

    public void aplicarDescricao(String descricao) {
        if (descricao == null) return;

        try {
            String[] partes = descricao.split("\\|");
            String diasParte = partes[0].replace("Dias:", "").trim();
            String horarioParte = partes.length > 1 ? partes[1].replace("Horário:", "").trim() : "";

            for (String dia : diasParte.split(",")) {
                int chipId = idChipParaDia(dia.trim());
                if (chipId != 0) {
                    Chip chip = chipGroupDias.findViewById(chipId);
                    if (chip != null) chip.setChecked(true);
                }
            }

            String[] horas = horarioParte.split("às");
            if (horas.length == 2) {
                etHorarioInicio.setText(horas[0].trim());
                etHorarioFim.setText(horas[1].trim());
            }
        } catch (Exception e) {
        }
    }

    private int idChipParaDia(String dia) {
        switch (dia) {
            case "SEG": return R.id.chipSeg;
            case "TER": return R.id.chipTer;
            case "QUA": return R.id.chipQua;
            case "QUI": return R.id.chipQui;
            case "SEX": return R.id.chipSex;
            case "SAB": return R.id.chipSab;
            case "DOM": return R.id.chipDom;
            default: return 0;
        }
    }

    private void selecionarHora(String titulo, EditText campo, int indiceMinimo) {
        String[] opcoes = indiceMinimo > 0
                ? Arrays.copyOfRange(HORAS, indiceMinimo, HORAS.length)
                : HORAS;

        int selecaoAtual = indexHoraSelecionada(campo);

        if (indiceMinimo > 0) selecaoAtual = selecaoAtual - indiceMinimo;
        if (selecaoAtual < 0) selecaoAtual = -1;

        new AlertDialog.Builder(context)
                .setTitle(titulo)
                .setSingleChoiceItems(opcoes, selecaoAtual, (dialog, which) -> {
                    campo.setText(opcoes[which]);
                    dialog.dismiss();
                })
                .show();
    }

    private int indexHoraSelecionada(EditText campo) {
        String texto = campo.getText() != null ? campo.getText().toString() : "";

        for (int i = 0; i < HORAS.length; i++) {
            if (HORAS[i].equals(texto)) return i;
        }

        return -1;
    }
}
