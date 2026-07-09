package com.example.ftecmobile.ui;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.ftecmobile.R;

public class HistoricoPartidasFragment extends Fragment {

    public HistoricoPartidasFragment() {
        // construtor vazio obrigatório
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_historico_partidas,
                container,
                false
        );
    }
}