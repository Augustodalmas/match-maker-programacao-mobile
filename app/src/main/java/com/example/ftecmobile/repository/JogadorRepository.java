package com.example.ftecmobile.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.ftecmobile.database.AppDatabase;
import com.example.ftecmobile.database.Callback;
import com.example.ftecmobile.database.Dao.JogadorDao;
import com.example.ftecmobile.database.Dao.UsuarioDao;
import com.example.ftecmobile.database.Entity.JogadorEntity;
import com.example.ftecmobile.database.Entity.UsuarioEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JogadorRepository {

    public interface ErrorCallback {
        void onError(Exception e);
    }

    private final AppDatabase db;
    private final UsuarioDao usuarioDao;
    private final JogadorDao jogadorDao;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public JogadorRepository(Context context) {
        this.db = AppDatabase.getInstance(context);
        this.usuarioDao = db.usuarioDao();
        this.jogadorDao = db.jogadorDao();
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }


    public void cadastrar(String nome, String telefone, String senha, String posicao,
                           Callback<Long> callback, ErrorCallback errorCallback) {
        executor.execute(() -> {
            try {
                long idUsuario = db.runInTransaction(() -> {
                    if (usuarioDao.existeTelefone(telefone)) {
                        throw new IllegalStateException("Telefone já cadastrado");
                    }

                    UsuarioEntity usuario = new UsuarioEntity(
                            nome, telefone, senha, null, posicao, UsuarioEntity.TIPO_JOGADOR, true);
                    long novoIdUsuario = usuarioDao.inserir(usuario);

                    JogadorEntity jogador = new JogadorEntity();
                    jogador.setIdUsuario((int) novoIdUsuario);
                    jogador.setPartidasJogadas(0);
                    jogador.setMedia(0.0);
                    jogadorDao.inserir(jogador);

                    return novoIdUsuario;
                });

                mainHandler.post(() -> callback.onResult(idUsuario));
            } catch (Exception e) {
                mainHandler.post(() -> errorCallback.onError(e));
            }
        });
    }

    public void buscarPorIdUsuario(int idUsuario, Callback<JogadorEntity> callback) {
        executor.execute(() -> {
            JogadorEntity jogador = jogadorDao.buscarPorIdUsuario(idUsuario);
            mainHandler.post(() -> callback.onResult(jogador));
        });
    }

    public void atualizarMedia(int idUsuario, double media, Callback<Void> callback) {
        executor.execute(() -> {
            jogadorDao.atualizarMedia(idUsuario, media);
            mainHandler.post(() -> callback.onResult(null));
        });
    }
}
