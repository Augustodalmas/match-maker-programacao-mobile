package com.example.ftecmobile.database.Entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(
        tableName = "participacao",
        foreignKeys = {
                @ForeignKey(
                        entity = PartidaEntity.class,
                        parentColumns = "id",
                        childColumns = "idPartida",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = UsuarioEntity.class,
                        parentColumns = "id",
                        childColumns = "idJogador",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("idPartida"),
                @Index("idJogador")
        }
)
public class ParticipacaoEntity {

    public static final String STATUS_CONFIRMADO = "CONFIRMADO";
    public static final String STATUS_PENDENTE = "PENDENTE";

    public static final String STATUS_ESPERA = "ESPERA";

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "idPartida")
    private int idPartida;

    @ColumnInfo(name = "idJogador")
    private int idJogador;

    @ColumnInfo(name = "posicao")
    private String posicao;

    @ColumnInfo(name = "status")
    private String status;

    @ColumnInfo(name = "dataConvite")
    private Date dataConvite;

    @ColumnInfo(name = "dataEntrada")
    private Date dataEntrada;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdPartida() {
        return idPartida;
    }

    public void setIdPartida(int idPartida) {
        this.idPartida = idPartida;
    }

    public int getIdJogador() {
        return idJogador;
    }

    public void setIdJogador(int idJogador) {
        this.idJogador = idJogador;
    }

    public String getPosicao() {
        return posicao;
    }

    public void setPosicao(String posicao) {
        this.posicao = posicao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getDataConvite() {
        return dataConvite;
    }

    public void setDataConvite(Date dataConvite) {
        this.dataConvite = dataConvite;
    }

    public Date getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(Date dataEntrada) {
        this.dataEntrada = dataEntrada;
    }
}
