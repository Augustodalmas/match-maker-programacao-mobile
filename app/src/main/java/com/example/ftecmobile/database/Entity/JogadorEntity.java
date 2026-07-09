package com.example.ftecmobile.database.Entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "jogador",
        foreignKeys = @ForeignKey(
                entity = UsuarioEntity.class,
                parentColumns = "id",
                childColumns = "idUsuario",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index(value = "idUsuario", unique = true)}
)
public class JogadorEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "idUsuario")
    private int idUsuario;

    @ColumnInfo(name = "partidasJogadas")
    private int partidasJogadas;

    @ColumnInfo(name = "media")
    private double media;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getPartidasJogadas() {
        return partidasJogadas;
    }

    public void setPartidasJogadas(int partidasJogadas) {
        this.partidasJogadas = partidasJogadas;
    }

    public double getMedia() {
        return media;
    }

    public void setMedia(double media) {
        this.media = media;
    }
}
