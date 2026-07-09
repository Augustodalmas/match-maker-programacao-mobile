package com.example.ftecmobile;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ftecmobile.Utils.Util;
import com.example.ftecmobile.database.Entity.PropriedadeEntity;
import com.example.ftecmobile.database.Entity.QuadraEntity;
import com.example.ftecmobile.repository.ProprietarioRepository;
import com.example.ftecmobile.ui.QuadraHorarioDiasHelper;

public class CadastroQuadraActivity extends AppCompatActivity {

    EditText etNomeQuadra, etPreco, etEndereco;
    Button btnCadastrarQuadra, btnAdicionarEndereco;
    QuadraHorarioDiasHelper horarioDiasHelper;

    private ProprietarioRepository proprietarioRepository;

    // Dados do proprietário (vindos de CadastroProprietarioActivity) e do endereço
    // (vindos de CadastroEnderecoActivity), carregados via Intent extras e só
    // gravados no banco quando "Cadastrar Quadra" é clicado.
    private String nome, telefone, senha, cnpj;
    private String enderecoNome, enderecoCep, enderecoRua, enderecoNumero, enderecoBairro, enderecoCidade, enderecoEstado;

    private final ActivityResultLauncher<Intent> enderecoLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                Intent data = result.getData();

                String resumo = data.getStringExtra("resumo_endereco");
                etEndereco.setText(resumo);

                enderecoNome = data.getStringExtra(CadastroEnderecoActivity.EXTRA_ENDERECO_NOME);
                enderecoCep = data.getStringExtra(CadastroEnderecoActivity.EXTRA_ENDERECO_CEP);
                enderecoRua = data.getStringExtra(CadastroEnderecoActivity.EXTRA_ENDERECO_RUA);
                enderecoNumero = data.getStringExtra(CadastroEnderecoActivity.EXTRA_ENDERECO_NUMERO);
                enderecoBairro = data.getStringExtra(CadastroEnderecoActivity.EXTRA_ENDERECO_BAIRRO);
                enderecoCidade = data.getStringExtra(CadastroEnderecoActivity.EXTRA_ENDERECO_CIDADE);
                enderecoEstado = data.getStringExtra(CadastroEnderecoActivity.EXTRA_ENDERECO_ESTADO);
            }
        }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_quadra);

        etNomeQuadra = findViewById(R.id.etNomeQuadra);
        etPreco = findViewById(R.id.etPreco);
        etEndereco = findViewById(R.id.etEndereco);
        btnCadastrarQuadra = findViewById(R.id.btnCadastrarQuadra);
        btnAdicionarEndereco = findViewById(R.id.btnAdicionarEndereco);
        horarioDiasHelper = new QuadraHorarioDiasHelper(this, findViewById(android.R.id.content));

        proprietarioRepository = new ProprietarioRepository(this);

        // Dados vindos de CadastroProprietarioActivity -> CadastroEnderecoActivity -> aqui.
        nome = getIntent().getStringExtra(CadastroProprietarioActivity.EXTRA_NOME);
        telefone = getIntent().getStringExtra(CadastroProprietarioActivity.EXTRA_TELEFONE);
        senha = getIntent().getStringExtra(CadastroProprietarioActivity.EXTRA_SENHA);
        cnpj = getIntent().getStringExtra(CadastroProprietarioActivity.EXTRA_CNPJ);

        enderecoNome = getIntent().getStringExtra(CadastroEnderecoActivity.EXTRA_ENDERECO_NOME);
        enderecoCep = getIntent().getStringExtra(CadastroEnderecoActivity.EXTRA_ENDERECO_CEP);
        enderecoRua = getIntent().getStringExtra(CadastroEnderecoActivity.EXTRA_ENDERECO_RUA);
        enderecoNumero = getIntent().getStringExtra(CadastroEnderecoActivity.EXTRA_ENDERECO_NUMERO);
        enderecoBairro = getIntent().getStringExtra(CadastroEnderecoActivity.EXTRA_ENDERECO_BAIRRO);
        enderecoCidade = getIntent().getStringExtra(CadastroEnderecoActivity.EXTRA_ENDERECO_CIDADE);
        enderecoEstado = getIntent().getStringExtra(CadastroEnderecoActivity.EXTRA_ENDERECO_ESTADO);

        if (enderecoRua != null) {
            String resumo = enderecoRua + ", " + enderecoNumero + " - " + enderecoBairro + ", " + enderecoCidade + "/" + enderecoEstado;
            etEndereco.setText(resumo);
        }

        btnAdicionarEndereco.setOnClickListener(v -> {
            Intent intent = new Intent(this, CadastroEnderecoActivity.class);
            intent.putExtra("from_quadra", true);
            enderecoLauncher.launch(intent);
        });

        btnCadastrarQuadra.setOnClickListener(v -> {
            if (!Util.validarObrigatorio(etNomeQuadra, "Digite o nome da quadra")) return;
            if (!Util.validarObrigatorio(etPreco, "Digite o preço")) return;
            if (!Util.validarDecimal(etPreco, "Preço inválido")) return;
            if (!horarioDiasHelper.validar()) return;
            if (Util.isEmpty(etEndereco.getText().toString())) {
                Toast.makeText(this, "Adicione um endereço", Toast.LENGTH_SHORT).show();
                return;
            }

            if (nome == null || telefone == null || senha == null || enderecoRua == null) {
                Toast.makeText(this, "Dados do cadastro incompletos, volte e preencha novamente.", Toast.LENGTH_SHORT).show();
                return;
            }

            PropriedadeEntity propriedade = new PropriedadeEntity();
            propriedade.setNome(enderecoNome);
            propriedade.setCep(enderecoCep);
            propriedade.setRua(enderecoRua);
            propriedade.setNumero(enderecoNumero);
            propriedade.setBairro(enderecoBairro);
            propriedade.setCidade(enderecoCidade);
            propriedade.setEstado(enderecoEstado);

            QuadraEntity quadra = new QuadraEntity();
            quadra.setNome(etNomeQuadra.getText().toString().trim());
            quadra.setPreco(Float.parseFloat(etPreco.getText().toString().trim().replace(",", ".")));
            quadra.setDescricao(horarioDiasHelper.montarDescricao());

            btnCadastrarQuadra.setEnabled(false);

            proprietarioRepository.cadastrarCompleto(nome, telefone, senha, cnpj, propriedade, quadra,
                    idUsuario -> {
                        Toast.makeText(this, "Cadastro realizado!", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(this, LoginActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    },
                    erro -> {
                        btnCadastrarQuadra.setEnabled(true);
                        Toast.makeText(this, erro.getMessage(), Toast.LENGTH_SHORT).show();
                    }
            );
        });
    }
}
