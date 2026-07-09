package com.example.ftecmobile.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.ftecmobile.R;
import com.example.ftecmobile.Utils.SessionManager;
import com.example.ftecmobile.Utils.Util;
import com.example.ftecmobile.database.Entity.PropriedadeEntity;
import com.example.ftecmobile.database.Entity.QuadraEntity;
import com.example.ftecmobile.repository.PropriedadeRepository;
import com.example.ftecmobile.repository.QuadraRepository;

import java.util.Locale;

public class CadastrarQuadraFragment extends Fragment {

    public static final String ARG_ID_QUADRA = "idQuadra";

    TextView txtTitulo;
    EditText etNomeQuadra, etPreco, etEndereco;
    Button btnAdicionarEndereco, btnCadastrarQuadra;
    QuadraHorarioDiasHelper horarioDiasHelper;

    PropriedadeRepository propriedadeRepository;
    QuadraRepository quadraRepository;
    Integer idEnderecoSelecionado = null;

    private Integer idQuadraEmEdicao = null;

    public CadastrarQuadraFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_cadastrar_quadra, container, false);

        propriedadeRepository = new PropriedadeRepository(requireContext());
        quadraRepository = new QuadraRepository(requireContext());

        txtTitulo = view.findViewById(R.id.txtTituloCadastroQuadra);
        etNomeQuadra = view.findViewById(R.id.etNomeQuadra);
        etPreco = view.findViewById(R.id.etPreco);
        etEndereco = view.findViewById(R.id.etEndereco);

        btnAdicionarEndereco = view.findViewById(R.id.btnAdicionarEndereco);
        btnCadastrarQuadra = view.findViewById(R.id.btnCadastrarQuadra);
        horarioDiasHelper = new QuadraHorarioDiasHelper(requireContext(), view);

        etEndereco.setFocusable(false);
        etEndereco.setClickable(true);
        etEndereco.setCursorVisible(false);

        etEndereco.setOnClickListener(v -> mostrarListaEnderecos());

        getParentFragmentManager().setFragmentResultListener(
                CadastroEnderecoFragment.RESULT_KEY,
                this,
                (key, bundle) -> {
                    etEndereco.setText(bundle.getString(CadastroEnderecoFragment.RESULT_RESUMO));
                    idEnderecoSelecionado = bundle.getInt(CadastroEnderecoFragment.RESULT_ID);
                }
        );

        btnAdicionarEndereco.setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.cadastroEnderecoFragment)
        );

        btnCadastrarQuadra.setOnClickListener(v -> salvar(view));

        Bundle args = getArguments();
        if (args != null && args.containsKey(ARG_ID_QUADRA)) {
            idQuadraEmEdicao = args.getInt(ARG_ID_QUADRA);
            txtTitulo.setText("Editar Quadra");
            btnCadastrarQuadra.setText("Salvar Alterações");
            carregarQuadraParaEdicao(idQuadraEmEdicao);
        }

        return view;
    }

    private void carregarQuadraParaEdicao(int idQuadra) {
        quadraRepository.buscarPorId(idQuadra, quadra -> {
            if (!isAdded() || quadra == null) return;
            preencherForm(quadra);
        });
    }

    private void preencherForm(QuadraEntity quadra) {
        etNomeQuadra.setText(quadra.getNome());
        etPreco.setText(String.format(Locale.getDefault(), "%.2f", quadra.getPreco()).replace('.', ','));

        horarioDiasHelper.aplicarDescricao(quadra.getDescricao());

        propriedadeRepository.buscarPorId(quadra.getIdPropriedade(), propriedade -> {
            if (!isAdded() || propriedade == null) return;

            idEnderecoSelecionado = propriedade.getId();

            String resumo = propriedade.getRua() + ", " +
                    propriedade.getNumero() + " - " +
                    propriedade.getBairro() + ", " +
                    propriedade.getCidade() + "/" +
                    propriedade.getEstado();

            etEndereco.setText(resumo);
        });
    }


    private void salvar(View view) {
        if (!Util.validarObrigatorio(etNomeQuadra, "Obrigatório")) return;
        if (!Util.validarObrigatorio(etPreco, "Obrigatório")) return;
        if (!Util.validarDecimal(etPreco, "Preço inválido")) return;
        if (!horarioDiasHelper.validar()) return;

        if (Util.isEmpty(etEndereco.getText() != null ? etEndereco.getText().toString() : "")) {
            Toast.makeText(requireContext(), "Selecione ou adicione um endereço", Toast.LENGTH_SHORT).show();
            return;
        }

        if (idEnderecoSelecionado == null) {
            Toast.makeText(requireContext(), "Endereço inválido, selecione novamente", Toast.LENGTH_SHORT).show();
            return;
        }

        QuadraEntity quadra = new QuadraEntity();
        if (idQuadraEmEdicao != null) {
            quadra.setId(idQuadraEmEdicao);
        }
        quadra.setIdPropriedade(idEnderecoSelecionado);
        quadra.setNome(etNomeQuadra.getText().toString().trim());
        quadra.setPreco(Float.parseFloat(etPreco.getText().toString().trim().replace(",", ".")));

        quadra.setDescricao(horarioDiasHelper.montarDescricao());

        btnCadastrarQuadra.setEnabled(false);

        if (idQuadraEmEdicao != null) {
            quadraRepository.atualizar(quadra, resultado -> {
                if (!isAdded()) return;
                btnCadastrarQuadra.setEnabled(true);
                Toast.makeText(requireContext(), "Quadra atualizada!", Toast.LENGTH_SHORT).show();
                Navigation.findNavController(view).navigateUp();
            });
        } else {
            quadraRepository.inserir(quadra, id -> {
                if (!isAdded()) return;
                btnCadastrarQuadra.setEnabled(true);
                Toast.makeText(requireContext(), "Quadra cadastrada!", Toast.LENGTH_SHORT).show();
                Navigation.findNavController(view).navigateUp();
            });
        }
    }

    private void mostrarListaEnderecos() {

        int idUsuario = SessionManager.getIdUsuarioLogado(requireContext());

        if (idUsuario == -1) {
            Toast.makeText(requireContext(), "Sessão expirada, faça login novamente.", Toast.LENGTH_SHORT).show();
            return;
        }

        propriedadeRepository.listarPorUsuario(idUsuario, enderecos -> {
            if (!isAdded()) return;

            if (enderecos == null || enderecos.isEmpty()) {
                Toast.makeText(requireContext(), "Nenhum endereço cadastrado.", Toast.LENGTH_SHORT).show();
                return;
            }

            String[] opcoes = new String[enderecos.size()];

            for (int i = 0; i < enderecos.size(); i++) {
                PropriedadeEntity p = enderecos.get(i);

                String nome = p.getNome() != null ? p.getNome() : "Endereço";
                String rua = p.getRua() != null ? p.getRua() : "";
                String numero = p.getNumero() != null ? p.getNumero() : "";
                String bairro = p.getBairro() != null ? p.getBairro() : "";

                opcoes[i] = nome + "\n" + rua + ", " + numero + " - " + bairro;
            }

            new AlertDialog.Builder(requireContext())
                    .setTitle("Selecionar endereço")
                    .setItems(opcoes, (dialog, which) -> {

                        PropriedadeEntity selecionado = enderecos.get(which);

                        idEnderecoSelecionado = selecionado.getId();

                        String resumo = selecionado.getRua() + ", " +
                                selecionado.getNumero() + " - " +
                                selecionado.getBairro() + ", " +
                                selecionado.getCidade() + "/" +
                                selecionado.getEstado();

                        etEndereco.setText(resumo);
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

}
