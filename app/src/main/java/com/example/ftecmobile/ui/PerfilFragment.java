package com.example.ftecmobile.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.ftecmobile.DTO.UsuarioDTO;
import com.example.ftecmobile.LoginActivity;
import com.example.ftecmobile.R;
import com.example.ftecmobile.Utils.SessionManager;
import com.example.ftecmobile.database.Entity.UsuarioEntity;
import com.example.ftecmobile.repository.FeedbackRepository;
import com.example.ftecmobile.repository.JogadorRepository;
import com.example.ftecmobile.repository.ProprietarioRepository;
import com.example.ftecmobile.repository.UsuarioRepository;

public class PerfilFragment extends Fragment {

    LinearLayout btnEditarPerfil, btnListarQuadras, btnVerAvaliacoes, btnSair, btnDisponivelConvites;
    ImageView iconDisponivelConvites;
    TextView txtDisponivelConvites;
    TextView userName, txtTelefone, txtTipoPerfil, txtMediaAvaliacao;
    boolean disponivelParaConvites = true;
    private int idUsuarioAtual = -1;

    private UsuarioRepository usuarioRepository;
    private JogadorRepository jogadorRepository;
    private ProprietarioRepository proprietarioRepository;
    private FeedbackRepository feedbackRepository;

    public PerfilFragment() {
        // construtor vazio obrigatório
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_perfil, container, false);

        userName = view.findViewById(R.id.userName);
        txtTelefone = view.findViewById(R.id.textView);
        txtTipoPerfil = view.findViewById(R.id.txtTipoPerfil);
        txtMediaAvaliacao = view.findViewById(R.id.txtMediaAvaliacao);

        btnEditarPerfil = view.findViewById(R.id.btnEditarPerfil);
        btnListarQuadras = view.findViewById(R.id.btnListarQuadras);
        btnVerAvaliacoes = view.findViewById(R.id.btnVerAvaliacoes);
        btnSair = view.findViewById(R.id.btnSair);
        btnDisponivelConvites = view.findViewById(R.id.btnDisponivelConvites);
        iconDisponivelConvites = view.findViewById(R.id.iconDisponivelConvites);
        txtDisponivelConvites = view.findViewById(R.id.txtDisponivelConvites);

        usuarioRepository = new UsuarioRepository(requireContext());
        jogadorRepository = new JogadorRepository(requireContext());
        proprietarioRepository = new ProprietarioRepository(requireContext());
        feedbackRepository = new FeedbackRepository(requireContext());
        carregarPerfil();

        btnEditarPerfil.setOnClickListener(v -> {

            Navigation.findNavController(view)
                    .navigate(R.id.editarPerfilFragment);

        });

        atualizarDisponibilidade();
        btnDisponivelConvites.setOnClickListener(v -> {
            if (idUsuarioAtual == -1) return;

            disponivelParaConvites = !disponivelParaConvites;
            atualizarDisponibilidade();

            usuarioRepository.atualizarDisponivel(idUsuarioAtual, disponivelParaConvites, resultado -> {});
        });

        btnListarQuadras.setOnClickListener(v -> {

            Navigation.findNavController(view)
                    .navigate(R.id.listaQuadrasFragment);

        });

        btnVerAvaliacoes.setOnClickListener(v -> {

            Navigation.findNavController(view)
                    .navigate(R.id.avaliacoesFragment);

        });

        btnSair.setOnClickListener(v -> {
            SessionManager.logout(requireContext());

            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            requireActivity().finish();
        });

        return view;
    }


    private void carregarPerfil() {
        int idUsuario = SessionManager.getIdUsuarioLogado(requireContext());

        if (idUsuario == -1) {
            Toast.makeText(requireContext(), "Sessão expirada, faça login novamente.", Toast.LENGTH_SHORT).show();
            return;
        }

        usuarioRepository.buscarPorId(idUsuario, dto -> {
            if (!isAdded() || dto == null) return;

            idUsuarioAtual = dto.getId();
            userName.setText(dto.getNome());
            txtTelefone.setText(dto.getTelefone());

            disponivelParaConvites = dto.isDisponivel();
            atualizarDisponibilidade();

            boolean isProprietario = UsuarioEntity.TIPO_PROPRIETARIO.equals(dto.getTipo());
            txtTipoPerfil.setText(isProprietario ? " PERFIL: PROPRIETÁRIO" : " PERFIL: JOGADOR");

            btnListarQuadras.setVisibility(isProprietario ? View.VISIBLE : View.GONE);

            if (isProprietario) {
                carregarMediaAvaliacaoProprietario(idUsuario);
            } else {
                carregarMediaAvaliacao(idUsuario);
            }
        });
    }

    private void carregarMediaAvaliacao(int idUsuario) {
        jogadorRepository.buscarPorIdUsuario(idUsuario, jogador -> {
            if (!isAdded() || jogador == null) return;

            feedbackRepository.contarPorAvaliado(idUsuario, totalAvaliacoes -> {
                if (!isAdded()) return;

                if (totalAvaliacoes == null || totalAvaliacoes == 0) {
                    txtMediaAvaliacao.setVisibility(View.GONE);
                    return;
                }

                txtMediaAvaliacao.setText("⭐ " + String.format("%.1f", jogador.getMedia())
                        + " - " + totalAvaliacoes + " avaliações ");
                txtMediaAvaliacao.setVisibility(View.VISIBLE);
            });
        });
    }

    private void carregarMediaAvaliacaoProprietario(int idUsuario) {
        proprietarioRepository.buscarPorIdUsuario(idUsuario, proprietario -> {
            if (!isAdded() || proprietario == null) return;

            feedbackRepository.contarPorAvaliado(idUsuario, totalAvaliacoes -> {
                if (!isAdded()) return;

                if (totalAvaliacoes == null || totalAvaliacoes == 0) {
                    txtMediaAvaliacao.setVisibility(View.GONE);
                    return;
                }

                txtMediaAvaliacao.setText("⭐ " + String.format("%.1f", proprietario.getMedia())
                        + " - " + totalAvaliacoes + " avaliações ");
                txtMediaAvaliacao.setVisibility(View.VISIBLE);
            });
        });
    }

    private void atualizarDisponibilidade() {
        if (disponivelParaConvites) {
            txtDisponivelConvites.setText("Disponível para Convites");
            iconDisponivelConvites.setColorFilter(0xFF3ECC5F);
        } else {
            txtDisponivelConvites.setText("Indisponível para Convites");
            iconDisponivelConvites.setColorFilter(0xFF94A3B8);
        }
    }
}
