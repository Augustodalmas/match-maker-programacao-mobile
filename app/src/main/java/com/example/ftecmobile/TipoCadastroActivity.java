package com.example.ftecmobile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class TipoCadastroActivity extends AppCompatActivity {

    LinearLayout cardJogador, cardProprietario;
    Button btnProximo, btnFazerLogin;

    String tipoSelecionado = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tipo_cadastro);

        cardJogador = findViewById(R.id.cardJogador);
        cardProprietario = findViewById(R.id.cardProprietario);

        btnProximo = findViewById(R.id.btnProximo);
        btnFazerLogin = findViewById(R.id.btnFazerLogin);

        cardJogador.setOnClickListener(v -> {
            tipoSelecionado = "jogador";
            cardJogador.setBackgroundResource(R.drawable.bg_option_selected);
            cardProprietario.setBackgroundResource(R.drawable.bg_option_light);
        });

        cardProprietario.setOnClickListener(v -> {
            tipoSelecionado = "proprietario";
            cardProprietario.setBackgroundResource(R.drawable.bg_option_selected);
            cardJogador.setBackgroundResource(R.drawable.bg_option_light);
        });

        btnProximo.setOnClickListener(v -> {

            if (tipoSelecionado.equals("jogador")) {
                Intent intent = new Intent(TipoCadastroActivity.this, CadastroJogadorActivity.class);
                startActivity(intent);

            } else if (tipoSelecionado.equals("proprietario")) {
                Intent intent = new Intent(TipoCadastroActivity.this, CadastroProprietarioActivity.class);
                startActivity(intent);

            } else {
                btnProximo.setError("Selecione uma opção");
            }
        });

        btnFazerLogin.setOnClickListener(v -> {
            Intent intent = new Intent(TipoCadastroActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }
}