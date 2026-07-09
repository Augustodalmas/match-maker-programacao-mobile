package com.example.ftecmobile.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.ftecmobile.database.AppDatabase;
import com.example.ftecmobile.database.Callback;
import com.example.ftecmobile.database.Dao.PropriedadeDao;
import com.example.ftecmobile.database.Entity.PropriedadeEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PropriedadeRepository {

    private final PropriedadeDao dao;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public PropriedadeRepository(Context ctx) {
        AppDatabase db = AppDatabase.getInstance(ctx);
        this.dao = db.propriedadeDao();
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void inserir(PropriedadeEntity propriedade, Callback<Long> callback) {
        executor.execute(() -> {
            long id = dao.inserir(propriedade);
            mainHandler.post(() -> callback.onResult(id));
        });
    }

    public void listar(Callback<List<PropriedadeEntity>> callback) {
        executor.execute(() -> {
            List<PropriedadeEntity> lista = dao.listar();
            mainHandler.post(() -> callback.onResult(lista));
        });
    }

    public void listarPorUsuario(int idUsuario, Callback<List<PropriedadeEntity>> callback) {
        executor.execute(() -> {
            List<PropriedadeEntity> lista = dao.listarPorUsuario(idUsuario);
            mainHandler.post(() -> callback.onResult(lista));
        });
    }

    public void buscarPorId(int id, Callback<PropriedadeEntity> callback) {
        executor.execute(() -> {
            PropriedadeEntity propriedade = dao.buscarPorId(id);
            mainHandler.post(() -> callback.onResult(propriedade));
        });
    }
}