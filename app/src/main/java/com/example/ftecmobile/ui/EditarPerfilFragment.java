package com.example.ftecmobile.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.ftecmobile.DTO.UsuarioDTO;
import com.example.ftecmobile.R;
import com.example.ftecmobile.Utils.MaskTextWatcher;
import com.example.ftecmobile.Utils.SessionManager;
import com.example.ftecmobile.Utils.Util;
import com.example.ftecmobile.repository.UsuarioRepository;

public class EditarPerfilFragment extends Fragment {

    private static final String[] POSICOES = {"Goleiro", "Zagueiro", "Lateral", "Meio-Campo", "Atacante"};

    private EditText etNome, etEmail, etTelefone, etPosicao;
    private Button btnSalvarPerfil;
    private int posicaoSelecionada = -1;

    private UsuarioRepository usuarioRepository;
    private UsuarioDTO usuarioAtual;
    private int idUsuario;

    public EditarPerfilFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_perfil, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etNome = view.findViewById(R.id.etNome);
        etEmail = view.findViewById(R.id.etEmail);
        etTelefone = view.findViewById(R.id.etTelefone);
        etPosicao = view.findViewById(R.id.etPosicao);
        btnSalvarPerfil = view.findViewById(R.id.btnSalvarPerfil);

        etTelefone.addTextChangedListener(new MaskTextWatcher(etTelefone, "(##) #####-####"));

        usuarioRepository = new UsuarioRepository(requireContext());

        etPosicao.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Selecione sua posição")
                    .setSingleChoiceItems(POSICOES, posicaoSelecionada, (dialog, which) -> {
                        posicaoSelecionada = which;
                        etPosicao.setText(POSICOES[which]);
                        dialog.dismiss();
                    })
                    .show();
        });

        idUsuario = SessionManager.getIdUsuarioLogado(requireContext());
        if (idUsuario == -1) {
            Toast.makeText(requireContext(), "Sessão expirada, faça login novamente.", Toast.LENGTH_SHORT).show();
            return;
        }

        carregarPerfil();

        btnSalvarPerfil.setOnClickListener(v -> salvarPerfil(view));
    }

    private void carregarPerfil() {
        usuarioRepository.buscarPorId(idUsuario, dto -> {
            if (!isAdded() || dto == null) return;

            usuarioAtual = dto;

            etNome.setText(dto.getNome());
            etEmail.setText(dto.getEmail());
            etTelefone.setText(dto.getTelefone());

            posicaoSelecionada = indicePosicao(dto.getPosicao());
            etPosicao.setText(posicaoSelecionada >= 0 ? POSICOES[posicaoSelecionada] : dto.getPosicao());
        });
    }

    private int indicePosicao(@Nullable String posicao) {
        if (posicao == null) return -1;
        for (int i = 0; i < POSICOES.length; i++) {
            if (POSICOES[i].equalsIgnoreCase(posicao)) return i;
        }
        return -1;
    }

    private void salvarPerfil(View view) {
        if (usuarioAtual == null) return;

        if (!Util.validarObrigatorio(etNome, "Obrigatório")) return;
        if (!Util.validarObrigatorio(etEmail, "Obrigatório")) return;
        if (!Util.validarTelefone(etTelefone, "Telefone inválido")) return;

        String nome = etNome.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String telefone = Util.apenasNumeros(etTelefone.getText().toString());
        String posicao = posicaoSelecionada >= 0 ? POSICOES[posicaoSelecionada] : usuarioAtual.getPosicao();

        btnSalvarPerfil.setEnabled(false);

        boolean telefoneAlterado = !telefone.equals(usuarioAtual.getTelefone());

        if (telefoneAlterado) {
            usuarioRepository.existeTelefoneOutroUsuario(telefone, idUsuario, existe -> {
                if (!isAdded()) return;

                if (existe) {
                    Toast.makeText(requireContext(), "Telefone já cadastrado por outro usuário.", Toast.LENGTH_SHORT).show();
                    btnSalvarPerfil.setEnabled(true);
                    return;
                }

                persistir(view, nome, email, telefone, posicao);
            });
        } else {
            persistir(view, nome, email, telefone, posicao);
        }
    }

    private void persistir(View view, String nome, String email, String telefone, String posicao) {
        usuarioAtual.setNome(nome);
        usuarioAtual.setEmail(email);
        usuarioAtual.setTelefone(telefone);
        usuarioAtual.setPosicao(posicao);

        usuarioRepository.atualizar(usuarioAtual, resultado -> {
            if (!isAdded()) return;

            Toast.makeText(requireContext(), "Perfil atualizado!", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(view).popBackStack();
        });
    }
}
