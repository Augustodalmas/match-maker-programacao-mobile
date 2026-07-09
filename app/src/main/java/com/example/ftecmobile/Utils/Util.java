package com.example.ftecmobile.Utils;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;

import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;

import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;

public class Util {

    public static void navigateToFragment(NavController navController, int destinationId, Bundle atributos) {

        if (navController.getCurrentDestination() != null &&
                navController.getCurrentDestination().getId() != destinationId) {

            navController.navigate(destinationId, atributos);
        }
    }

    public static void navigateToFragment(View view, int destinationId, Bundle atributos) {
        try {
            NavController navController = Navigation.findNavController(view);

            if (navController.getCurrentDestination() != null &&
                    navController.getCurrentDestination().getId() != destinationId) {

                navController.navigate(destinationId, atributos);
            }

        } catch (IllegalStateException e) {
            Log.e("NAV", "View não está no NavHost.");
        }
    }
    public static void navigateBottomNav(NavController navController, int destinationId) {
        if (navController.getCurrentDestination() != null &&
                navController.getCurrentDestination().getId() != destinationId) {

            NavOptions options = new NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .setPopUpTo(navController.getGraph().getStartDestinationId(), false)
                    .build();

            navController.navigate(destinationId, null, options);
        }
    }

    public static String getDataFormatada(Date data, String formato) {
        if (data == null)
            return null;

        if (Util.isEmpty(formato))
            formato = "dd/MM/yyyy";

        SimpleDateFormat sdf = new SimpleDateFormat(formato);
        return sdf.format(data);
    }

    public static boolean isEmpty(String txt) {
        return txt == null || txt.trim().isEmpty();
    }

    public static boolean validarObrigatorio(EditText campo, String mensagem) {
        String valor = campo.getText() != null ? campo.getText().toString().trim() : "";

        if (Util.isEmpty(valor)) {
            campo.setError(mensagem);
            campo.requestFocus();
            return false;
        }

        return true;
    }

    public static boolean isNumerico(String txt) {
        return txt != null && txt.matches("\\d+");
    }

    public static boolean isDecimal(String txt) {
        return txt != null && txt.matches("\\d+([.,]\\d+)?");
    }

    public static boolean validarNumerico(EditText campo, String mensagem) {
        String valor = campo.getText() != null ? campo.getText().toString().trim() : "";

        if (!isNumerico(valor)) {
            campo.setError(mensagem);
            campo.requestFocus();
            return false;
        }

        return true;
    }

    public static boolean validarDecimal(EditText campo, String mensagem) {
        String valor = campo.getText() != null ? campo.getText().toString().trim() : "";

        if (!isDecimal(valor)) {
            campo.setError(mensagem);
            campo.requestFocus();
            return false;
        }

        return true;
    }

    public static String apenasNumeros(String txt) {
        return txt == null ? "" : txt.replaceAll("\\D", "");
    }

    public static boolean validarTelefone(EditText campo, String mensagem) {
        String digitos = apenasNumeros(campo.getText() != null ? campo.getText().toString() : "");

        if (digitos.length() < 10 || digitos.length() > 11) {
            campo.setError(mensagem);
            campo.requestFocus();
            return false;
        }

        return true;
    }

    public static boolean isEmpty(Collection list) {
        return list == null || list.isEmpty();
    }

    public static boolean isEmpty(Object[] array) {
        return array == null || array.length == 0 || array[0] == null;
    }

    public static <T> T nvl(T a, T... b) {
        if (a == null) {
            for (T aa : b) {
                if (aa != null)
                    return aa;
            }
        }
        return a;
    }
}