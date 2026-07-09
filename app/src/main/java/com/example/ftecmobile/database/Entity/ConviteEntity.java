package com.example.ftecmobile.database.Entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(tableName = "convites")
public class ConviteEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int idJogador;
    private int idPartida;
    private Date dataConvite;
    private String status;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdJogador() { return idJogador; }
    public void setIdJogador(int idJogador) { this.idJogador = idJogador; }

    public int getIdPartida() { return idPartida; }
    public void setIdPartida(int idPartida) { this.idPartida = idPartida; }

    public Date getDataConvite() { return dataConvite; }
    public void setDataConvite(Date dataConvite) { this.dataConvite = dataConvite; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}