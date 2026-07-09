package com.example.ftecmobile.database.Entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;

import java.util.Date;

@Entity(
        tableName = "quadra",
        foreignKeys = @ForeignKey(
                entity = PropriedadeEntity.class,
                parentColumns = "id",
                childColumns = "idPropriedade",
                onDelete = ForeignKey.CASCADE
        )
)
public class QuadraEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int idPropriedade;
    private String nome;
    private float preco;
    private Date disponibilidadeInicial;
    private Date disponibilidadeFinal;
    private String descricao;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdPropriedade() {
        return idPropriedade;
    }

    public void setIdPropriedade(int idPropriedade) {
        this.idPropriedade = idPropriedade;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public float getPreco() {
        return preco;
    }

    public void setPreco(float preco) {
        this.preco = preco;
    }

    public Date getDisponibilidadeInicial() {
        return disponibilidadeInicial;
    }

    public void setDisponibilidadeInicial(Date disponibilidadeInicial) {
        this.disponibilidadeInicial = disponibilidadeInicial;
    }

    public Date getDisponibilidadeFinal() {
        return disponibilidadeFinal;
    }

    public void setDisponibilidadeFinal(Date disponibilidadeFinal) {
        this.disponibilidadeFinal = disponibilidadeFinal;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}