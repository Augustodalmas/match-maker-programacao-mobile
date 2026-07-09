package com.example.ftecmobile.database.Dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.ftecmobile.database.Entity.PropriedadeEntity;

import java.util.List;

@Dao
public interface PropriedadeDao {

    @Insert
    long inserir(PropriedadeEntity propriedade);

    @Query("SELECT * FROM endereco ORDER BY nome ASC")
    List<PropriedadeEntity> listar();

    @Query("SELECT * FROM endereco WHERE idUsuario = :idUsuario ORDER BY nome ASC")
    List<PropriedadeEntity> listarPorUsuario(int idUsuario);

    @Query("SELECT * FROM endereco WHERE id = :id LIMIT 1")
    PropriedadeEntity buscarPorId(int id);
}