package com.example.ftecmobile.database.Dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.ftecmobile.database.Entity.PartidaEntity;

import java.util.List;

@Dao
public interface PartidaDao {

    @Query("SELECT * FROM partidas")
    List<PartidaEntity> listar();

    @Query("SELECT * FROM partidas WHERE id = :id")
    PartidaEntity buscar(int id);

    @Insert
    void inserir(List<PartidaEntity> lista);

    @Insert
    long inserir(PartidaEntity partida);

    @Update
    void atualizar(PartidaEntity partida);
}