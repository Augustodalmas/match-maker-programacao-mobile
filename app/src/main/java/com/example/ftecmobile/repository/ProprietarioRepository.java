package com.example.ftecmobile.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.ftecmobile.database.AppDatabase;
import com.example.ftecmobile.database.Callback;
import com.example.ftecmobile.database.Dao.PropriedadeDao;
import com.example.ftecmobile.database.Dao.ProprietarioDao;
import com.example.ftecmobile.database.Dao.QuadraDao;
import com.example.ftecmobile.database.Dao.UsuarioDao;
import com.example.ftecmobile.database.Entity.PropriedadeEntity;
import com.example.ftecmobile.database.Entity.ProprietarioEntity;
import com.example.ftecmobile.database.Entity.QuadraEntity;
import com.example.ftecmobile.database.Entity.UsuarioEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProprietarioRepository {

    public interface ErrorCallback {
        void onError(Exception e);
    }

    private final AppDatabase db;
    private final UsuarioDao usuarioDao;
    private final ProprietarioDao proprietarioDao;
    private final PropriedadeDao propriedadeDao;
    private final QuadraDao quadraDao;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public ProprietarioRepository(Context context) {
        this.db = AppDatabase.getInstance(context);
        this.usuarioDao = db.usuarioDao();
        this.proprietarioDao = db.proprietarioDao();
        this.propriedadeDao = db.propriedadeDao();
        this.quadraDao = db.quadraDao();
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }


    public void cadastrar(String nome, String telefone, String senha, String cnpj,
                           Callback<Long> callback, ErrorCallback errorCallback) {
        executor.execute(() -> {
            try {
                long idUsuario = db.runInTransaction(() -> {
                    if (usuarioDao.existeTelefone(telefone)) {
                        throw new IllegalStateException("Telefone já cadastrado");
                    }
                    if (cnpj != null && proprietarioDao.existeCnpj(cnpj)) {
                        throw new IllegalStateException("CNPJ já cadastrado");
                    }

                    UsuarioEntity usuario = new UsuarioEntity(
                            nome, telefone, senha, null, null, UsuarioEntity.TIPO_PROPRIETARIO, true);
                    long novoIdUsuario = usuarioDao.inserir(usuario);

                    ProprietarioEntity proprietario = new ProprietarioEntity();
                    proprietario.setIdUsuario((int) novoIdUsuario);
                    proprietario.setCnpj(cnpj);
                    proprietarioDao.inserir(proprietario);

                    return novoIdUsuario;
                });

                mainHandler.post(() -> callback.onResult(idUsuario));
            } catch (Exception e) {
                mainHandler.post(() -> errorCallback.onError(e));
            }
        });
    }


    public void cadastrarCompleto(String nome, String telefone, String senha, String cnpj,
                                   PropriedadeEntity propriedade, QuadraEntity quadra,
                                   Callback<Long> callback, ErrorCallback errorCallback) {
        executor.execute(() -> {
            try {
                long idUsuario = db.runInTransaction(() -> {
                    if (usuarioDao.existeTelefone(telefone)) {
                        throw new IllegalStateException("Telefone já cadastrado");
                    }
                    if (cnpj != null && proprietarioDao.existeCnpj(cnpj)) {
                        throw new IllegalStateException("CNPJ já cadastrado");
                    }

                    UsuarioEntity usuario = new UsuarioEntity(
                            nome, telefone, senha, null, null, UsuarioEntity.TIPO_PROPRIETARIO, true);
                    long novoIdUsuario = usuarioDao.inserir(usuario);

                    ProprietarioEntity proprietario = new ProprietarioEntity();
                    proprietario.setIdUsuario((int) novoIdUsuario);
                    proprietario.setCnpj(cnpj);
                    proprietarioDao.inserir(proprietario);

                    propriedade.setIdUsuario((int) novoIdUsuario);
                    long idPropriedade = propriedadeDao.inserir(propriedade);

                    quadra.setIdPropriedade((int) idPropriedade);
                    quadraDao.inserir(quadra);

                    return novoIdUsuario;
                });

                mainHandler.post(() -> callback.onResult(idUsuario));
            } catch (Exception e) {
                mainHandler.post(() -> errorCallback.onError(e));
            }
        });
    }

    public void buscarPorIdUsuario(int idUsuario, Callback<ProprietarioEntity> callback) {
        executor.execute(() -> {
            ProprietarioEntity proprietario = proprietarioDao.buscarPorIdUsuario(idUsuario);
            mainHandler.post(() -> callback.onResult(proprietario));
        });
    }
}
