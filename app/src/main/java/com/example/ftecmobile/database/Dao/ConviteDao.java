package com.example.ftecmobile.database.Dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.ftecmobile.database.Entity.ConviteEntity;

import java.util.List;

@Dao
public interface ConviteDao {

    @Insert
    void inserir(ConviteEntity convite);

    @Query("SELECT * FROM convites")
    List<ConviteEntity> listar();

    @Query("SELECT COUNT(*) FROM convites WHERE idJogador = :idJogador")
    int jogadorJaConvidado(int idJogador);

    @Query("SELECT COUNT(*) FROM convites WHERE idJogador = :idJogador AND idPartida = :idPartida")
    int conviteExiste(int idJogador, int idPartida);
}