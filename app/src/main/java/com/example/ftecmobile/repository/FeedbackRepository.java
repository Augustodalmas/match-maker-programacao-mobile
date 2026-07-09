package com.example.ftecmobile.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.ftecmobile.database.AppDatabase;
import com.example.ftecmobile.database.Callback;
import com.example.ftecmobile.database.Dao.FeedbackDao;
import com.example.ftecmobile.database.Dao.JogadorDao;
import com.example.ftecmobile.database.Entity.FeedbackEntity;
import com.example.ftecmobile.database.Entity.JogadorEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FeedbackRepository {

    private final FeedbackDao feedbackDao;
    private final JogadorDao jogadorDao;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public FeedbackRepository(Context ctx) {
        AppDatabase db = AppDatabase.getInstance(ctx);
        this.feedbackDao = db.feedbackDao();
        this.jogadorDao = db.jogadorDao();
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void buscar(int idPartida, int idAvaliado, int idAvaliador, Callback<FeedbackEntity> callback) {
        executor.execute(() -> {
            FeedbackEntity feedback = feedbackDao.buscar(idPartida, idAvaliado, idAvaliador);
            mainHandler.post(() -> callback.onResult(feedback));
        });
    }

    public void listarPorAvaliado(int idAvaliado, Callback<List<FeedbackEntity>> callback) {
        executor.execute(() -> {
            List<FeedbackEntity> lista = feedbackDao.listarPorAvaliado(idAvaliado);
            mainHandler.post(() -> callback.onResult(lista));
        });
    }

    public void contarPorAvaliado(int idAvaliado, Callback<Integer> callback) {
        executor.execute(() -> {
            int total = feedbackDao.contarPorAvaliado(idAvaliado);
            mainHandler.post(() -> callback.onResult(total));
        });
    }

    public void salvar(FeedbackEntity feedback, Callback<Void> callback) {
        executor.execute(() -> {
            if (feedback.getId() != 0) {
                feedbackDao.atualizar(feedback);
            } else {
                long id = feedbackDao.inserir(feedback);
                feedback.setId((int) id);
            }

            Double media = feedbackDao.mediaPorAvaliado(feedback.getIdAvaliado());
            double mediaFinal = media != null ? media : 0.0;

            // Se o jogador avaliado ainda não tem registro em JogadorEntity,
            // atualizarMedia() (um UPDATE) não afeta nenhuma linha e a média
            // se perde silenciosamente. Cria o registro nesse caso.
            JogadorEntity jogador = jogadorDao.buscarPorIdUsuario(feedback.getIdAvaliado());
            if (jogador == null) {
                JogadorEntity novoJogador = new JogadorEntity();
                novoJogador.setIdUsuario(feedback.getIdAvaliado());
                novoJogador.setPartidasJogadas(0);
                novoJogador.setMedia(mediaFinal);
                jogadorDao.inserir(novoJogador);
            } else {
                jogadorDao.atualizarMedia(feedback.getIdAvaliado(), mediaFinal);
            }

            mainHandler.post(() -> callback.onResult(null));
        });
    }
}
