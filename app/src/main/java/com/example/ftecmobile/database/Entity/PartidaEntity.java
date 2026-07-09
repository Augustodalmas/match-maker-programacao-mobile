package com.example.ftecmobile.database.Entity;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;
import java.util.Date;

@Entity(
        tableName = "partidas",
        foreignKeys = {
                @ForeignKey(
                        entity = UsuarioEntity.class,
                        parentColumns = "id",
                        childColumns = "idCriador",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = QuadraEntity.class,
                        parentColumns = "id",
                        childColumns = "idQuadra",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("idCriador"),
                @Index("idQuadra")
        }
)
public class PartidaEntity {

    public static final String STATUS_CONFIRMADA = "CONFIRMADA";
    public static final String STATUS_CONVIDADA = "CONVIDADA";
    public static final String STATUS_FINALIZADA = "FINALIZADA";

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int idCriador;
    private String nome;
    private Date dataHorario; // mostrar data e hora
    private int idQuadra;
    private int vagas;
    private String status;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdCriador() {
        return idCriador;
    }

    public void setIdCriador(int idCriador) {
        this.idCriador = idCriador;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Date getDataHorario() {
        return dataHorario;
    }

    public void setDataHorario(Date dataHorario) {
        this.dataHorario = dataHorario;
    }

    public int getIdQuadra() {
        return idQuadra;
    }

    public void setIdQuadra(int idQuadra) {
        this.idQuadra = idQuadra;
    }

    public int getVagas() {
        return vagas;
    }

    public void setVagas(int vagas) {
        this.vagas = vagas;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}