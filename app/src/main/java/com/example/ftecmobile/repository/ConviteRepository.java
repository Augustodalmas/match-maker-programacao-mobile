package com.example.ftecmobile.repository;


import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.ftecmobile.database.AppDatabase;
import com.example.ftecmobile.database.Callback;
import com.example.ftecmobile.database.Dao.ConviteDao;
import com.example.ftecmobile.database.Entity.ConviteEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConviteRepository {

    private final ConviteDao dao;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public ConviteRepository(Context ctx) {
        AppDatabase db = AppDatabase.getInstance(ctx);
        this.dao = db.conviteDao();
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void inserir(ConviteEntity convite, Callback<Void> callback) {
        executor.execute(() -> {
            dao.inserir(convite);
            mainHandler.post(() -> callback.onResult(null));
        });
    }

    public void jogadorJaConvidado(int idJogador, Callback<Boolean> callback) {
        executor.execute(() -> {
            boolean resultado = dao.jogadorJaConvidado(idJogador) > 0;
            mainHandler.post(() -> callback.onResult(resultado));
        });
    }

    public void conviteExiste(int idJogador, int idPartida, Callback<Boolean> callback) {
        executor.execute(() -> {
            boolean resultado = dao.conviteExiste(idJogador, idPartida) > 0;
            mainHandler.post(() -> callback.onResult(resultado));
        });
    }
}