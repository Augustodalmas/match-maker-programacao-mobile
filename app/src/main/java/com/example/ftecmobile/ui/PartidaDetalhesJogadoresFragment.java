package com.example.ftecmobile.ui;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.ftecmobile.R;

public class PartidaDetalhesJogadoresFragment extends Fragment {

    public PartidaDetalhesJogadoresFragment() {
        // construtor vazio obrigatório
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_partida_detalhes_jogadores,
                container,
                false
        );
    }
}