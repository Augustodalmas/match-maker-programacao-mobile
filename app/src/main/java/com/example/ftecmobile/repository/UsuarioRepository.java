package com.example.ftecmobile.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;


import com.example.ftecmobile.DTO.UsuarioDTO;
import com.example.ftecmobile.database.AppDatabase;
import com.example.ftecmobile.database.Dao.UsuarioDao;
import com.example.ftecmobile.database.Entity.UsuarioEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class UsuarioRepository {

    public interface Callback<T> {
        void onResult(T resultado);
    }

    public interface ErrorCallback {
        void onError(Exception e);
    }

    private final UsuarioDao usuarioDao;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public UsuarioRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.usuarioDao = db.usuarioDao();
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void cadastrar(UsuarioDTO dto, Callback<Long> callback, ErrorCallback errorCallback) {
        executor.execute(() -> {
            try {
                if (usuarioDao.existeTelefone(dto.getTelefone())) {
                    throw new IllegalStateException("Telefone já cadastrado");
                }
                long id = usuarioDao.inserir(dto.toEntity());
                mainHandler.post(() -> callback.onResult(id));
            } catch (Exception e) {
                mainHandler.post(() -> errorCallback.onError(e));
            }
        });
    }

    public void atualizar(UsuarioDTO dto, Callback<Void> callback) {
        executor.execute(() -> {
            usuarioDao.atualizar(dto.toEntity());
            mainHandler.post(() -> callback.onResult(null));
        });
    }


    public void buscarPorId(int id, Callback<UsuarioDTO> callback) {
        executor.execute(() -> {
            UsuarioEntity usuario = usuarioDao.buscarPorId(id);
            mainHandler.post(() -> callback.onResult(UsuarioDTO.fromEntity(usuario)));
        });
    }

    public void login(String telefone, String senha, Callback<UsuarioDTO> callback) {
        executor.execute(() -> {
            UsuarioEntity usuario = usuarioDao.login(telefone, senha);
            mainHandler.post(() -> callback.onResult(UsuarioDTO.fromEntity(usuario)));
        });
    }

    public void listarTodos(Callback<List<UsuarioDTO>> callback) {
        executor.execute(() -> {
            List<UsuarioEntity> usuarios = usuarioDao.listarTodos();
            mainHandler.post(() -> callback.onResult(mapLista(usuarios)));
        });
    }

    public void listarAtivos(Callback<List<UsuarioDTO>> callback) {
        executor.execute(() -> {
            List<UsuarioEntity> usuarios = usuarioDao.listarAtivos();
            mainHandler.post(() -> callback.onResult(mapLista(usuarios)));
        });
    }

    public void listarPorPosicao(String posicao, Callback<List<UsuarioDTO>> callback) {
        executor.execute(() -> {
            List<UsuarioEntity> usuarios = usuarioDao.listarPorPosicao(posicao);
            mainHandler.post(() -> callback.onResult(mapLista(usuarios)));
        });
    }

    public void atualizarStatus(int id, boolean ativo, Callback<Void> callback) {
        executor.execute(() -> {
            usuarioDao.atualizarStatus(id, ativo);
            mainHandler.post(() -> callback.onResult(null));
        });
    }

    public void atualizarDisponivel(int id, boolean disponivel, Callback<Void> callback) {
        executor.execute(() -> {
            usuarioDao.atualizarDisponivel(id, disponivel);
            mainHandler.post(() -> callback.onResult(null));
        });
    }

    public void existeTelefoneOutroUsuario(String telefone, int idAtual, Callback<Boolean> callback) {
        executor.execute(() -> {
            boolean existe = usuarioDao.existeTelefoneOutroUsuario(telefone, idAtual);
            mainHandler.post(() -> callback.onResult(existe));
        });
    }

    private List<UsuarioDTO> mapLista(List<UsuarioEntity> usuarios) {
        return usuarios.stream()
                .map(UsuarioDTO::fromEntity)
                .collect(java.util.stream.Collectors.toList());
    }
}