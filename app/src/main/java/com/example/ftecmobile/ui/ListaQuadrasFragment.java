package com.example.ftecmobile.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ftecmobile.R;
import com.example.ftecmobile.Utils.SessionManager;
import com.example.ftecmobile.adapter.QuadraAdapter;
import com.example.ftecmobile.database.Entity.PropriedadeEntity;
import com.example.ftecmobile.database.Entity.QuadraEntity;
import com.example.ftecmobile.database.Entity.UsuarioEntity;
import com.example.ftecmobile.repository.PropriedadeRepository;
import com.example.ftecmobile.repository.QuadraRepository;
import com.example.ftecmobile.repository.UsuarioRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ListaQuadrasFragment extends Fragment {

    Button btnCadastrarQuadra;
    RecyclerView recyclerQuadras;

    private UsuarioRepository usuarioRepository;
    private PropriedadeRepository propriedadeRepository;
    private QuadraRepository quadraRepository;

    public ListaQuadrasFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_lista_quadras,
                container,
                false
        );

        btnCadastrarQuadra = view.findViewById(R.id.btnCadastrarQuadra);
        recyclerQuadras = view.findViewById(R.id.recyclerQuadras);
        recyclerQuadras.setLayoutManager(new LinearLayoutManager(getContext()));

        btnCadastrarQuadra.setOnClickListener(v -> {
            Navigation.findNavController(v)
                    .navigate(R.id.cadastroQuadraFragment);
        });

        usuarioRepository = new UsuarioRepository(requireContext());
        propriedadeRepository = new PropriedadeRepository(requireContext());
        quadraRepository = new QuadraRepository(requireContext());

        verificarAcessoECarregar(view);

        return view;
    }


    private void verificarAcessoECarregar(View view) {
        int idUsuario = SessionManager.getIdUsuarioLogado(requireContext());

        if (idUsuario == -1) {
            Toast.makeText(requireContext(), "Sessão expirada, faça login novamente.", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(view).popBackStack();
            return;
        }

        usuarioRepository.buscarPorId(idUsuario, dto -> {
            if (!isAdded()) return;

            boolean isProprietario = dto != null && UsuarioEntity.TIPO_PROPRIETARIO.equals(dto.getTipo());

            if (!isProprietario) {
                Toast.makeText(requireContext(), "Acesso restrito a proprietários.", Toast.LENGTH_SHORT).show();
                Navigation.findNavController(view).popBackStack();
                return;
            }

            carregarQuadras(view, idUsuario);
        });
    }


    private void carregarQuadras(View view, int idUsuario) {
        propriedadeRepository.listarPorUsuario(idUsuario, propriedadesEncontradas -> {
            if (!isAdded()) return;

            List<PropriedadeEntity> propriedades = propriedadesEncontradas != null
                    ? propriedadesEncontradas
                    : new ArrayList<>();

            if (propriedades.isEmpty()) {
                recyclerQuadras.setAdapter(new QuadraAdapter(new ArrayList<>(), new HashMap<>(), quadra -> abrirEdicaoQuadra(view, quadra)));
                return;
            }

            Map<Integer, PropriedadeEntity> propriedadesPorId = new HashMap<>();
            for (PropriedadeEntity p : propriedades) {
                propriedadesPorId.put(p.getId(), p);
            }

            List<QuadraEntity> todasQuadras = new ArrayList<>();
            int[] restantes = {propriedades.size()};

            for (PropriedadeEntity propriedade : propriedades) {
                quadraRepository.listarPorPropriedade(propriedade.getId(), quadras -> {
                    if (!isAdded()) return;

                    if (quadras != null) {
                        todasQuadras.addAll(quadras);
                    }

                    restantes[0]--;
                    if (restantes[0] == 0) {
                        recyclerQuadras.setAdapter(new QuadraAdapter(todasQuadras, propriedadesPorId, quadra -> abrirEdicaoQuadra(view, quadra)));
                    }
                });
            }
        });
    }


    private void abrirEdicaoQuadra(View view, QuadraEntity quadra) {
        Bundle args = new Bundle();
        args.putInt(CadastrarQuadraFragment.ARG_ID_QUADRA, quadra.getId());
        Navigation.findNavController(view).navigate(R.id.cadastroQuadraFragment, args);
    }
}
