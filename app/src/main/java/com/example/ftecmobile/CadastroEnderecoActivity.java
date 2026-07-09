package com.example.ftecmobile;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ftecmobile.Utils.MaskTextWatcher;
import com.example.ftecmobile.Utils.Util;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class CadastroEnderecoActivity extends AppCompatActivity {

    // Chaves usadas quando esta tela devolve o endereço pra CadastroQuadraActivity
    // (modo fromQuadra) — inclui os campos estruturados, não só o resumo em texto.
    public static final String EXTRA_ENDERECO_NOME = "endereco_nome";
    public static final String EXTRA_ENDERECO_CEP = "endereco_cep";
    public static final String EXTRA_ENDERECO_RUA = "endereco_rua";
    public static final String EXTRA_ENDERECO_NUMERO = "endereco_numero";
    public static final String EXTRA_ENDERECO_BAIRRO = "endereco_bairro";
    public static final String EXTRA_ENDERECO_CIDADE = "endereco_cidade";
    public static final String EXTRA_ENDERECO_ESTADO = "endereco_estado";

    EditText etNome, etCep, etRua, etBairro, etEstado, etCidade, etNumero;
    Button btnProximo;

    private boolean buscandoCep = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_endereco);

        boolean fromQuadra = getIntent().getBooleanExtra("from_quadra", false);

        etNome = findViewById(R.id.etNome);
        etCep = findViewById(R.id.etCep);
        etRua = findViewById(R.id.etRua);
        etBairro = findViewById(R.id.etBairro);
        etEstado = findViewById(R.id.etEstado);
        etCidade = findViewById(R.id.etCidade);
        etNumero = findViewById(R.id.etNumero);
        btnProximo = findViewById(R.id.btnProximo);

        if (fromQuadra) {
            btnProximo.setText("Salvar Endereço");
        }

        etCep.addTextChangedListener(new MaskTextWatcher(etCep, "#####-###"));

        etCep.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String cep = s.toString().replaceAll("[^0-9]", "");

                if (cep.length() == 8 && !buscandoCep) {
                    buscarCep(cep);
                }
            }
        });

        btnProximo.setOnClickListener(v -> {
            if (!Util.validarObrigatorio(etNome, "Obrigatório")) return;
            if (!Util.validarObrigatorio(etCep, "Obrigatório")) return;
            if (!Util.validarObrigatorio(etRua, "Obrigatório")) return;
            if (!Util.validarObrigatorio(etBairro, "Obrigatório")) return;
            if (!Util.validarObrigatorio(etCidade, "Obrigatório")) return;
            if (!Util.validarObrigatorio(etEstado, "Obrigatório")) return;
            if (!Util.validarObrigatorio(etNumero, "Obrigatório")) return;

            String nome = etNome.getText().toString().trim();
            String cep = Util.apenasNumeros(etCep.getText().toString());
            String rua = etRua.getText().toString().trim();
            String numero = etNumero.getText().toString().trim();
            String bairro = etBairro.getText().toString().trim();
            String cidade = etCidade.getText().toString().trim();
            String estado = etEstado.getText().toString().trim();

            if (fromQuadra) {
                String resumo = rua + ", " + numero + " - " + bairro + ", " + cidade + "/" + estado;
                Intent result = new Intent();
                result.putExtra("resumo_endereco", resumo);
                result.putExtra(EXTRA_ENDERECO_NOME, nome);
                result.putExtra(EXTRA_ENDERECO_CEP, cep);
                result.putExtra(EXTRA_ENDERECO_RUA, rua);
                result.putExtra(EXTRA_ENDERECO_NUMERO, numero);
                result.putExtra(EXTRA_ENDERECO_BAIRRO, bairro);
                result.putExtra(EXTRA_ENDERECO_CIDADE, cidade);
                result.putExtra(EXTRA_ENDERECO_ESTADO, estado);
                setResult(Activity.RESULT_OK, result);
                finish();
            } else {
                // Repassa os dados do proprietário (recebidos da tela anterior) +
                // o endereço recém-preenchido pra CadastroQuadraActivity, que é
                // quem realmente grava tudo no banco no fim do wizard.
                Intent intent = new Intent(this, CadastroQuadraActivity.class);
                intent.putExtra(CadastroProprietarioActivity.EXTRA_NOME,
                        getIntent().getStringExtra(CadastroProprietarioActivity.EXTRA_NOME));
                intent.putExtra(CadastroProprietarioActivity.EXTRA_TELEFONE,
                        getIntent().getStringExtra(CadastroProprietarioActivity.EXTRA_TELEFONE));
                intent.putExtra(CadastroProprietarioActivity.EXTRA_SENHA,
                        getIntent().getStringExtra(CadastroProprietarioActivity.EXTRA_SENHA));
                intent.putExtra(CadastroProprietarioActivity.EXTRA_CNPJ,
                        getIntent().getStringExtra(CadastroProprietarioActivity.EXTRA_CNPJ));

                intent.putExtra(EXTRA_ENDERECO_NOME, nome);
                intent.putExtra(EXTRA_ENDERECO_CEP, cep);
                intent.putExtra(EXTRA_ENDERECO_RUA, rua);
                intent.putExtra(EXTRA_ENDERECO_NUMERO, numero);
                intent.putExtra(EXTRA_ENDERECO_BAIRRO, bairro);
                intent.putExtra(EXTRA_ENDERECO_CIDADE, cidade);
                intent.putExtra(EXTRA_ENDERECO_ESTADO, estado);
                startActivity(intent);
            }
        });
    }

    private void buscarCep(String cep) {
        buscandoCep = true;

        Toast.makeText(this, "Buscando CEP...", Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            try {
                URL url = new URL("https://viacep.com.br/ws/" + cep + "/json/");
                HttpURLConnection conexao = (HttpURLConnection) url.openConnection();
                conexao.setRequestMethod("GET");
                conexao.setConnectTimeout(8000);
                conexao.setReadTimeout(8000);

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conexao.getInputStream())
                );

                StringBuilder resposta = new StringBuilder();
                String linha;

                while ((linha = reader.readLine()) != null) {
                    resposta.append(linha);
                }

                reader.close();

                JSONObject json = new JSONObject(resposta.toString());

                new Handler(Looper.getMainLooper()).post(() -> {
                    buscandoCep = false;

                    if (json.has("erro")) {
                        Toast.makeText(this, "CEP não encontrado.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    etRua.setText(json.optString("logradouro", ""));
                    etBairro.setText(json.optString("bairro", ""));
                    etCidade.setText(json.optString("localidade", ""));
                    etEstado.setText(json.optString("uf", ""));

                    etNumero.requestFocus();

                    Toast.makeText(this, "Endereço preenchido!", Toast.LENGTH_SHORT).show();
                });

            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    buscandoCep = false;
                    Toast.makeText(this, "Erro ao buscar CEP.", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }
}
