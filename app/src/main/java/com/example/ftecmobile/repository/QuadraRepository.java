package com.example.ftecmobile.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.ftecmobile.database.AppDatabase;
import com.example.ftecmobile.database.Callback;
import com.example.ftecmobile.database.Dao.QuadraDao;
import com.example.ftecmobile.database.Entity.QuadraEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QuadraRepository {

    private final QuadraDao dao;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public QuadraRepository(Context ctx) {
        AppDatabase db = AppDatabase.getInstance(ctx);
        this.dao = db.quadraDao();
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void inserir(QuadraEntity quadra, Callback<Long> callback) {
        executor.execute(() -> {
            long id = dao.inserir(quadra);
            mainHandler.post(() -> callback.onResult(id));
        });
    }

    public void buscarPorId(int id, Callback<QuadraEntity> callback) {
        executor.execute(() -> {
            QuadraEntity quadra = dao.buscarPorId(id);
            mainHandler.post(() -> callback.onResult(quadra));
        });
    }

    public void atualizar(QuadraEntity quadra, Callback<Void> callback) {
        executor.execute(() -> {
            dao.atualizar(quadra);
            mainHandler.post(() -> callback.onResult(null));
        });
    }

    public void listarPorPropriedade(int idPropriedade, Callback<List<QuadraEntity>> callback) {
        executor.execute(() -> {
            List<QuadraEntity> lista = dao.listarPorPropriedade(idPropriedade);
            mainHandler.post(() -> callback.onResult(lista));
        });
    }

    public void listarTodas(Callback<List<QuadraEntity>> callback) {
        executor.execute(() -> {
            List<QuadraEntity> lista = dao.listarTodas();
            mainHandler.post(() -> callback.onResult(lista));
        });
    }
}
