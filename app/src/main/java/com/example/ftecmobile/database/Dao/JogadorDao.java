package com.example.ftecmobile.database.Dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.ftecmobile.database.Entity.JogadorEntity;

import java.util.List;

@Dao
public interface JogadorDao {

    @Insert
    long inserir(JogadorEntity jogador);

    @Update
    void atualizar(JogadorEntity jogador);

    @Query("SELECT * FROM jogador WHERE idUsuario = :idUsuario LIMIT 1")
    JogadorEntity buscarPorIdUsuario(int idUsuario);

    @Query("SELECT * FROM jogador ORDER BY media DESC")
    List<JogadorEntity> listarTodos();

    @Query("UPDATE jogador SET media = :media WHERE idUsuario = :idUsuario")
    void atualizarMedia(int idUsuario, double media);

    @Query("UPDATE jogador SET partidasJogadas = partidasJogadas + 1 WHERE idUsuario = :idUsuario")
    void incrementarPartidasJogadas(int idUsuario);
}
