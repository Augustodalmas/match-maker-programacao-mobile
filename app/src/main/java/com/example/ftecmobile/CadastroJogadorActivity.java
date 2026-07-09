package com.example.ftecmobile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ftecmobile.Utils.MaskTextWatcher;
import com.example.ftecmobile.Utils.Util;
import com.example.ftecmobile.repository.JogadorRepository;

public class CadastroJogadorActivity extends AppCompatActivity {

    EditText etNome, etTelefone, etSenha;
    Button btnCadastrar, btnLogin;

    private JogadorRepository jogadorRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_jogador);

        etNome = findViewById(R.id.etNome);
        etTelefone = findViewById(R.id.etTelefone);
        etSenha = findViewById(R.id.etSenha);
        btnCadastrar = findViewById(R.id.btnCadastrar);
        btnLogin = findViewById(R.id.btnLogin);

        etTelefone.addTextChangedListener(new MaskTextWatcher(etTelefone, "(##) #####-####"));

        jogadorRepository = new JogadorRepository(CadastroJogadorActivity.this);

        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(CadastroJogadorActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        btnCadastrar.setOnClickListener(v -> {

            if (!Util.validarObrigatorio(etNome, "Digite seu nome")) return;
            if (!Util.validarObrigatorio(etTelefone, "Digite o telefone")) return;
            if (!Util.validarTelefone(etTelefone, "Telefone inválido")) return;
            if (!Util.validarObrigatorio(etSenha, "Digite a senha")) return;

            String nome = etNome.getText().toString().trim();
            String telefone = Util.apenasNumeros(etTelefone.getText().toString());
            String senha = etSenha.getText().toString();

            btnCadastrar.setEnabled(false);

            jogadorRepository.cadastrar(nome, telefone, senha, null,
                    id -> {
                        btnCadastrar.setEnabled(true);

                        Toast.makeText(
                                CadastroJogadorActivity.this,
                                "Cadastro realizado!",
                                Toast.LENGTH_SHORT
                        ).show();

                        Intent intent = new Intent(CadastroJogadorActivity.this, LoginActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    },
                    erro -> {
                        btnCadastrar.setEnabled(true);
                        Toast.makeText(CadastroJogadorActivity.this, erro.getMessage(), Toast.LENGTH_SHORT).show();
                    }
            );
        });
    }
}