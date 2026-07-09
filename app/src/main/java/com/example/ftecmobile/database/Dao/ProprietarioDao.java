package com.example.ftecmobile.database.Dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.ftecmobile.database.Entity.ProprietarioEntity;

@Dao
public interface ProprietarioDao {

    @Insert
    long inserir(ProprietarioEntity proprietario);

    @Update
    void atualizar(ProprietarioEntity proprietario);

    @Query("SELECT * FROM proprietario WHERE idUsuario = :idUsuario LIMIT 1")
    ProprietarioEntity buscarPorIdUsuario(int idUsuario);

    @Query("SELECT EXISTS(SELECT 1 FROM proprietario WHERE cnpj = :cnpj)")
    boolean existeCnpj(String cnpj);

    @Query("UPDATE proprietario SET media = :media WHERE idUsuario = :idUsuario")
    void atualizarMedia(int idUsuario, double media);
}
