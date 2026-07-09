package com.example.ftecmobile.database.Dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.ftecmobile.database.Entity.UsuarioEntity;

import java.util.List;

@Dao
public interface UsuarioDao {

    @Insert()
    long inserir(UsuarioEntity usuario);

    @Update
    void atualizar(UsuarioEntity usuario);

    @androidx.room.Delete
    void deletar(UsuarioEntity usuario);

    @Query("SELECT * FROM usuario WHERE id = :id LIMIT 1")
    UsuarioEntity buscarPorId(int id);

    @Query("SELECT * FROM usuario WHERE telefone = :telefone AND senha = :senha LIMIT 1")
    UsuarioEntity login(String telefone, String senha);

    @Query("SELECT EXISTS(SELECT 1 FROM usuario WHERE telefone = :telefone)")
    boolean existeTelefone(String telefone);

    @Query("SELECT EXISTS(SELECT 1 FROM usuario WHERE telefone = :telefone AND id != :idAtual)")
    boolean existeTelefoneOutroUsuario(String telefone, int idAtual);

    @Query("SELECT * FROM usuario ORDER BY nome ASC")
    List<UsuarioEntity> listarTodos();

    @Query("SELECT * FROM usuario WHERE ativo = 1 AND disponivel = 1 ORDER BY nome ASC")
    List<UsuarioEntity> listarAtivos();

    @Query("SELECT * FROM usuario WHERE posicao = :posicao ORDER BY nome ASC")
    List<UsuarioEntity> listarPorPosicao(String posicao);

    @Query("SELECT EXISTS(SELECT 1 FROM usuario WHERE email = :email)")
    boolean existeEmail(String email);

    @Query("SELECT * FROM usuario WHERE email = :email AND senha = :senha LIMIT 1")
    UsuarioEntity loginPorEmail(String email, String senha);

    @Query("UPDATE usuario SET ativo = :ativo WHERE id = :id")
    void atualizarStatus(int id, boolean ativo);

    @Query("UPDATE usuario SET disponivel = :disponivel WHERE id = :id")
    void atualizarDisponivel(int id, boolean disponivel);
}