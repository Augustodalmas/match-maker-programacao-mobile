package com.example.ftecmobile.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;


import com.example.ftecmobile.database.AppDatabase;
import com.example.ftecmobile.database.Callback;
import com.example.ftecmobile.database.Dao.PartidaDao;
import com.example.ftecmobile.database.Entity.PartidaEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PartidaRepository {

    private final PartidaDao dao;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public PartidaRepository(Context ctx) {
        AppDatabase db = AppDatabase.getInstance(ctx);
        this.dao = db.partidaDao();
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void listar(Callback<List<PartidaEntity>> callback) {
        executor.execute(() -> {
            List<PartidaEntity> lista = dao.listar();
            mainHandler.post(() -> callback.onResult(lista));
        });
    }

    public void buscar(int id, Callback<PartidaEntity> callback) {
        executor.execute(() -> {
            PartidaEntity partida = dao.buscar(id);
            mainHandler.post(() -> callback.onResult(partida));
        });
    }

    public void inserir(List<PartidaEntity> lista, Callback<Void> callback) {
        executor.execute(() -> {
            dao.inserir(lista);
            mainHandler.post(() -> callback.onResult(null));
        });
    }

    public void inserir(PartidaEntity partida, Callback<Long> callback) {
        executor.execute(() -> {
            long id = dao.inserir(partida);
            mainHandler.post(() -> callback.onResult(id));
        });
    }

    public void atualizar(PartidaEntity partida, Callback<Void> callback) {
        executor.execute(() -> {
            dao.atualizar(partida);
            mainHandler.post(() -> callback.onResult(null));
        });
    }
}