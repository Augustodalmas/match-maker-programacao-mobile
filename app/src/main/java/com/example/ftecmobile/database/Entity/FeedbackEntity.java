package com.example.ftecmobile.database.Entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Date;


@Entity(
        tableName = "feedback",
        foreignKeys = {
                @ForeignKey(entity = PartidaEntity.class, parentColumns = "id", childColumns = "idPartida", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = UsuarioEntity.class, parentColumns = "id", childColumns = "idAvaliado", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = UsuarioEntity.class, parentColumns = "id", childColumns = "idAvaliador", onDelete = ForeignKey.CASCADE)
        },
        indices = {
                @Index("idPartida"),
                @Index("idAvaliado"),
                @Index("idAvaliador")
        }
)
public class FeedbackEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "idPartida")
    private int idPartida;

    @ColumnInfo(name = "idAvaliado")
    private int idAvaliado;

    @ColumnInfo(name = "idAvaliador")
    private int idAvaliador;

    @ColumnInfo(name = "nota")
    private int nota;

    @ColumnInfo(name = "comentario")
    private String comentario;

    @ColumnInfo(name = "dataAvaliacao")
    private Date dataAvaliacao;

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

    public int getIdAvaliado() {
        return idAvaliado;
    }

    public void setIdAvaliado(int idAvaliado) {
        this.idAvaliado = idAvaliado;
    }

    public int getIdAvaliador() {
        return idAvaliador;
    }

    public void setIdAvaliador(int idAvaliador) {
        this.idAvaliador = idAvaliador;
    }

    public int getNota() {
        return nota;
    }

    public void setNota(int nota) {
        this.nota = nota;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public Date getDataAvaliacao() {
        return dataAvaliacao;
    }

    public void setDataAvaliacao(Date dataAvaliacao) {
        this.dataAvaliacao = dataAvaliacao;
    }
}
