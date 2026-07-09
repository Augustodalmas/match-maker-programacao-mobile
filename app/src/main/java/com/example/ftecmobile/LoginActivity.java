package com.example.ftecmobile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ftecmobile.Utils.MaskTextWatcher;
import com.example.ftecmobile.Utils.SessionManager;
import com.example.ftecmobile.Utils.Util;
import com.example.ftecmobile.repository.UsuarioRepository;

public class LoginActivity extends AppCompatActivity {

    Button btnEntrar, btnJaTenhoConta;
    private EditText txtTelefone, txtSenha;

    private UsuarioRepository usuarioRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        txtTelefone = findViewById(R.id.edtTelefone);
        txtSenha = findViewById(R.id.edtSenha);
        btnEntrar = findViewById(R.id.btnEntrar);
        btnJaTenhoConta = findViewById(R.id.btnJaTenhoConta);

        txtTelefone.addTextChangedListener(new MaskTextWatcher(txtTelefone, "(##) #####-####"));

        usuarioRepository = new UsuarioRepository(LoginActivity.this);

        btnEntrar.setOnClickListener(v -> {

            if (!Util.validarObrigatorio(txtTelefone, "Digite seu telefone")) return;
            if (!Util.validarObrigatorio(txtSenha, "Digite a senha")) return;

            String telefone = Util.apenasNumeros(txtTelefone.getText().toString());
            String senha = txtSenha.getText().toString();

            btnEntrar.setEnabled(false);

            usuarioRepository.login(telefone, senha, usuarioDTO -> {
                btnEntrar.setEnabled(true);

                if (usuarioDTO == null) {
                    Toast.makeText(LoginActivity.this, "Telefone ou senha inválidos", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!usuarioDTO.isAtivo()) {
                    Toast.makeText(LoginActivity.this, "Usuário inativo. Contate o suporte.", Toast.LENGTH_SHORT).show();
                    return;
                }

                SessionManager.salvarUsuarioLogado(LoginActivity.this, usuarioDTO.getId());

                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        });

        btnJaTenhoConta.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, TipoCadastroActivity.class);
            startActivity(intent);
        });
    }
}