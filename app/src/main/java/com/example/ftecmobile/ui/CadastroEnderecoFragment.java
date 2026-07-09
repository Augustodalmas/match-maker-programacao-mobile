package com.example.ftecmobile.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.ftecmobile.R;
import com.example.ftecmobile.Utils.MaskTextWatcher;
import com.example.ftecmobile.Utils.Util;
import com.example.ftecmobile.database.Entity.PropriedadeEntity;
import com.example.ftecmobile.repository.PropriedadeRepository;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class CadastroEnderecoFragment extends Fragment {

    public static final String RESULT_KEY = "endereco_result";
    public static final String RESULT_RESUMO = "resumo_endereco";
    public static final String RESULT_ID = "id_endereco";

    EditText etNome, etCep, etRua, etBairro, etEstado, etCidade, etNumero;
    Button btnProximo;

    PropriedadeRepository propriedadeRepository;

    private boolean buscandoCep = false;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_cadastro_endereco, container, false);

        propriedadeRepository = new PropriedadeRepository(requireContext());

        etNome = view.findViewById(R.id.etNome);
        etCep = view.findViewById(R.id.etCep);
        etRua = view.findViewById(R.id.etRua);
        etBairro = view.findViewById(R.id.etBairro);
        etEstado = view.findViewById(R.id.etEstado);
        etCidade = view.findViewById(R.id.etCidade);
        etNumero = view.findViewById(R.id.etNumero);
        btnProximo = view.findViewById(R.id.btnProximo);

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

            PropriedadeEntity propriedade = new PropriedadeEntity();
            propriedade.setNome(etNome.getText().toString().trim());
            propriedade.setCep(Util.apenasNumeros(etCep.getText().toString()));
            propriedade.setRua(etRua.getText().toString().trim());
            propriedade.setBairro(etBairro.getText().toString().trim());
            propriedade.setCidade(etCidade.getText().toString().trim());
            propriedade.setEstado(etEstado.getText().toString().trim());
            propriedade.setNumero(etNumero.getText().toString().trim());

            propriedadeRepository.inserir(propriedade, idGerado -> {
                if (!isAdded()) return;

                String resumo = propriedade.getRua() + ", " +
                        propriedade.getNumero() + " - " +
                        propriedade.getBairro() + ", " +
                        propriedade.getCidade() + "/" +
                        propriedade.getEstado();

                Bundle result = new Bundle();
                result.putString(RESULT_RESUMO, resumo);
                result.putInt(RESULT_ID, idGerado.intValue());
                getParentFragmentManager().setFragmentResult(RESULT_KEY, result);

                Toast.makeText(requireContext(), "Endereço salvo!", Toast.LENGTH_SHORT).show();

                Navigation.findNavController(view).navigateUp();
            });
        });

        return view;
    }

    private void buscarCep(String cep) {
        buscandoCep = true;

        Toast.makeText(requireContext(), "Buscando CEP...", Toast.LENGTH_SHORT).show();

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
                        Toast.makeText(requireContext(), "CEP não encontrado.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    etRua.setText(json.optString("logradouro", ""));
                    etBairro.setText(json.optString("bairro", ""));
                    etCidade.setText(json.optString("localidade", ""));
                    etEstado.setText(json.optString("uf", ""));

                    etNumero.requestFocus();

                    Toast.makeText(requireContext(), "Endereço preenchido!", Toast.LENGTH_SHORT).show();
                });

            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    buscandoCep = false;
                    Toast.makeText(requireContext(), "Erro ao buscar CEP.", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }
}