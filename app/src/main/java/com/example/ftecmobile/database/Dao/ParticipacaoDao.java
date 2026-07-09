package com.example.ftecmobile.database.Dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.ftecmobile.database.Entity.ParticipacaoEntity;

import java.util.List;

@Dao
public interface ParticipacaoDao {

    @Insert
    long inserir(ParticipacaoEntity participacao);

    @Update
    void atualizar(ParticipacaoEntity participacao);

    @Query("SELECT * FROM participacao WHERE idPartida = :idPartida AND status = :status")
    List<ParticipacaoEntity> listarPorPartidaEStatus(int idPartida, String status);

    @Query("SELECT * FROM participacao WHERE idPartida = :idPartida")
    List<ParticipacaoEntity> listarPorPartida(int idPartida);

    @Query("SELECT * FROM participacao WHERE idJogador = :idJogador")
    List<ParticipacaoEntity> listarPorJogador(int idJogador);

    @Query("SELECT COUNT(*) FROM participacao WHERE idPartida = :idPartida AND status = :status")
    int contarPorPartidaEStatus(int idPartida, String status);

    @Query("DELETE FROM participacao WHERE idPartida = :idPartida AND idJogador = :idJogador")
    void sair(int idPartida, int idJogador);

    @Query("SELECT COUNT(*) FROM participacao WHERE idPartida = :idPartida AND idJogador = :idJogador AND status = :status")
    int existeParticipacao(int idPartida, int idJogador, String status);

    @Query("SELECT COUNT(*) FROM participacao WHERE idPartida = :idPartida AND idJogador = :idJogador")
    int existeParticipacaoJogador(int idPartida, int idJogador);

    @Query("SELECT * FROM participacao WHERE idPartida = :idPartida AND idJogador = :idJogador LIMIT 1")
    ParticipacaoEntity buscarPorPartidaEJogador(int idPartida, int idJogador);
}
