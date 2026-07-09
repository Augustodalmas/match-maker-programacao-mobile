package com.example.ftecmobile.database.Dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.ftecmobile.database.Entity.QuadraEntity;

import java.util.List;

@Dao
public interface QuadraDao {

    @Insert
    long inserir(QuadraEntity quadra);

    @Update
    void atualizar(QuadraEntity quadra);

    @Query("SELECT * FROM quadra WHERE id = :id LIMIT 1")
    QuadraEntity buscarPorId(int id);

    @Query("SELECT * FROM quadra WHERE idPropriedade = :idPropriedade ORDER BY nome ASC")
    List<QuadraEntity> listarPorPropriedade(int idPropriedade);

    @Query("SELECT * FROM quadra ORDER BY nome ASC")
    List<QuadraEntity> listarTodas();
}
