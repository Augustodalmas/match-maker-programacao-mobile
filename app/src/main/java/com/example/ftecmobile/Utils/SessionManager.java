package com.example.ftecmobile.Utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Guarda quem é o usuário logado (não existia nenhum mecanismo pra isso no
 * projeto). Usado, por exemplo, pra saber o idCriador ao cadastrar uma partida.
 */
public class SessionManager {

    private static final String PREFS_NAME = "session";
    private static final String KEY_ID_USUARIO = "id_usuario_logado";

    private SessionManager() {
    }

    public static void salvarUsuarioLogado(Context context, int idUsuario) {
        getPrefs(context).edit().putInt(KEY_ID_USUARIO, idUsuario).apply();
    }

    public static int getIdUsuarioLogado(Context context) {
        return getPrefs(context).getInt(KEY_ID_USUARIO, -1);
    }

    public static boolean isLogado(Context context) {
        return getIdUsuarioLogado(context) != -1;
    }

    public static void logout(Context context) {
        getPrefs(context).edit().remove(KEY_ID_USUARIO).apply();
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
