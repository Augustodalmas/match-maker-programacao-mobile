package com.example.ftecmobile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ftecmobile.Utils.MaskTextWatcher;
import com.example.ftecmobile.Utils.Util;

public class CadastroProprietarioActivity extends AppCompatActivity {

    public static final String EXTRA_NOME = "proprietario_nome";
    public static final String EXTRA_TELEFONE = "proprietario_telefone";
    public static final String EXTRA_SENHA = "proprietario_senha";
    public static final String EXTRA_CNPJ = "proprietario_cnpj";

    EditText etNome, etTelefone, etCNPJ, etSenha;
    Button btnLogin, btnProximo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_proprietario);

        etNome = findViewById(R.id.etNome);
        etTelefone = findViewById(R.id.etTelefone);
        etCNPJ = findViewById(R.id.etCNPJ);
        etSenha = findViewById(R.id.etSenha);
        btnLogin = findViewById(R.id.btnLogin);
        btnProximo = findViewById(R.id.btnProximo);

        etTelefone.addTextChangedListener(new MaskTextWatcher(etTelefone, "(##) #####-####"));
        etCNPJ.addTextChangedListener(new MaskTextWatcher(etCNPJ, "##.###.###/####-##"));

        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
        });

        btnProximo.setOnClickListener(v -> {
            if (!Util.validarObrigatorio(etNome, "Digite seu nome")) return;
            if (!Util.validarObrigatorio(etTelefone, "Digite o telefone")) return;
            if (!Util.validarTelefone(etTelefone, "Telefone inválido")) return;
            if (!Util.validarObrigatorio(etCNPJ, "Digite o CNPJ")) return;
            if (!Util.validarObrigatorio(etSenha, "Digite a senha")) return;

            // Esses dados só são gravados no banco no fim do wizard (CadastroQuadraActivity),
            // depois que endereço e quadra também forem preenchidos. Por isso seguem
            // como extras de Intent entre as telas em vez de ir direto pro repository aqui.
            Intent intent = new Intent(this, CadastroEnderecoActivity.class);
            intent.putExtra(EXTRA_NOME, etNome.getText().toString().trim());
            intent.putExtra(EXTRA_TELEFONE, Util.apenasNumeros(etTelefone.getText().toString()));
            intent.putExtra(EXTRA_SENHA, etSenha.getText().toString());
            intent.putExtra(EXTRA_CNPJ, Util.apenasNumeros(etCNPJ.getText().toString()));
            startActivity(intent);
        });
    }
}
