package com.example.ftecmobile.database.Dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.ftecmobile.database.Entity.FeedbackEntity;

import java.util.List;

@Dao
public interface FeedbackDao {

    @Insert
    long inserir(FeedbackEntity feedback);

    @Update
    void atualizar(FeedbackEntity feedback);

    @Query("SELECT * FROM feedback WHERE idPartida = :idPartida AND idAvaliado = :idAvaliado AND idAvaliador = :idAvaliador LIMIT 1")
    FeedbackEntity buscar(int idPartida, int idAvaliado, int idAvaliador);

    @Query("SELECT * FROM feedback WHERE idAvaliado = :idAvaliado ORDER BY dataAvaliacao DESC")
    List<FeedbackEntity> listarPorAvaliado(int idAvaliado);

    @Query("SELECT AVG(nota) FROM feedback WHERE idAvaliado = :idAvaliado")
    Double mediaPorAvaliado(int idAvaliado);

    @Query("SELECT COUNT(*) FROM feedback WHERE idAvaliado = :idAvaliado")
    int contarPorAvaliado(int idAvaliado);
}
