package com.example.ftecmobile.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.ftecmobile.database.AppDatabase;
import com.example.ftecmobile.database.Callback;
import com.example.ftecmobile.database.Dao.ParticipacaoDao;
import com.example.ftecmobile.database.Entity.ParticipacaoEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ParticipacaoRepository {

    private final ParticipacaoDao dao;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public ParticipacaoRepository(Context ctx) {
        AppDatabase db = AppDatabase.getInstance(ctx);
        this.dao = db.participacaoDao();
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void inserir(ParticipacaoEntity participacao, Callback<Long> callback) {
        executor.execute(() -> {
            long id = dao.inserir(participacao);
            mainHandler.post(() -> callback.onResult(id));
        });
    }

    public void atualizar(ParticipacaoEntity participacao, Callback<Void> callback) {
        executor.execute(() -> {
            dao.atualizar(participacao);
            mainHandler.post(() -> callback.onResult(null));
        });
    }

    public void listarPorPartidaEStatus(int idPartida, String status, Callback<List<ParticipacaoEntity>> callback) {
        executor.execute(() -> {
            List<ParticipacaoEntity> lista = dao.listarPorPartidaEStatus(idPartida, status);
            mainHandler.post(() -> callback.onResult(lista));
        });
    }

    public void listarPorPartida(int idPartida, Callback<List<ParticipacaoEntity>> callback) {
        executor.execute(() -> {
            List<ParticipacaoEntity> lista = dao.listarPorPartida(idPartida);
            mainHandler.post(() -> callback.onResult(lista));
        });
    }

    public void listarPorJogador(int idJogador, Callback<List<ParticipacaoEntity>> callback) {
        executor.execute(() -> {
            List<ParticipacaoEntity> lista = dao.listarPorJogador(idJogador);
            mainHandler.post(() -> callback.onResult(lista));
        });
    }

    public void sair(int idPartida, int idJogador, Callback<Void> callback) {
        executor.execute(() -> {
            dao.sair(idPartida, idJogador);
            mainHandler.post(() -> callback.onResult(null));
        });
    }

    public void existeParticipacao(int idPartida, int idJogador, String status, Callback<Boolean> callback) {
        executor.execute(() -> {
            boolean existe = dao.existeParticipacao(idPartida, idJogador, status) > 0;
            mainHandler.post(() -> callback.onResult(existe));
        });
    }

    public void existeParticipacaoJogador(int idPartida, int idJogador, Callback<Boolean> callback) {
        executor.execute(() -> {
            boolean existe = dao.existeParticipacaoJogador(idPartida, idJogador) > 0;
            mainHandler.post(() -> callback.onResult(existe));
        });
    }

    public void buscarPorPartidaEJogador(int idPartida, int idJogador, Callback<ParticipacaoEntity> callback) {
        executor.execute(() -> {
            ParticipacaoEntity participacao = dao.buscarPorPartidaEJogador(idPartida, idJogador);
            mainHandler.post(() -> callback.onResult(participacao));
        });
    }
}
