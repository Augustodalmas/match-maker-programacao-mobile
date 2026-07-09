package com.example.ftecmobile.Utils;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

/**
 * TextWatcher genérico que formata a digitação de um EditText de acordo com uma
 * máscara onde '#' representa um dígito (ex: "(##) #####-####" para telefone).
 */
public class MaskTextWatcher implements TextWatcher {

    private final EditText editText;
    private final String mascara;
    private boolean atualizando = false;

    public MaskTextWatcher(EditText editText, String mascara) {
        this.editText = editText;
        this.mascara = mascara;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {}

    @Override
    public void afterTextChanged(Editable editable) {
        if (atualizando) {
            atualizando = false;
            return;
        }

        String digitos = editable.toString().replaceAll("\\D", "");
        StringBuilder formatado = new StringBuilder();

        int indiceDigito = 0;
        for (int i = 0; i < mascara.length() && indiceDigito < digitos.length(); i++) {
            char caractereMascara = mascara.charAt(i);

            if (caractereMascara == '#') {
                formatado.append(digitos.charAt(indiceDigito));
                indiceDigito++;
            } else {
                formatado.append(caractereMascara);
            }
        }

        atualizando = true;
        editText.setText(formatado.toString());
        editText.setSelection(formatado.length());
    }
}
