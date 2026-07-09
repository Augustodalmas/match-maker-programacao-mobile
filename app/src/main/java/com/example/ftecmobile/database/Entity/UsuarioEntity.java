package com.example.ftecmobile.database.Entity;


import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "usuario",
        indices = {@Index(value = "telefone", unique = true)}
)
public class UsuarioEntity {

    public static final String TIPO_JOGADOR = "JOGADOR";
    public static final String TIPO_PROPRIETARIO = "PROPRIETARIO";

    @PrimaryKey(autoGenerate = true)
    private int id;

    @NonNull
    @ColumnInfo(name = "nome")
    private String nome;

    @NonNull
    @ColumnInfo(name = "telefone")
    private String telefone;

    @NonNull
    @ColumnInfo(name = "senha")
    private String senha;

    @ColumnInfo(name = "email")
    private String email;

    @ColumnInfo(name = "posicao")
    private String posicao;

    @ColumnInfo(name = "tipo")
    private String tipo;

    @ColumnInfo(name = "ativo")
    private boolean ativo;

    @ColumnInfo(name = "disponivel", defaultValue = "1")
    private boolean disponivel = true;

    public UsuarioEntity(@NonNull String nome, @NonNull String telefone, @NonNull String senha,
                   String email, String posicao, String tipo, boolean ativo) {
        this.nome = nome;
        this.telefone = telefone;
        this.senha = senha;
        this.email = email;
        this.posicao = posicao;
        this.tipo = tipo;
        this.ativo = ativo;
        this.disponivel = true;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @NonNull
    public String getNome() {
        return nome;
    }

    public void setNome(@NonNull String nome) {
        this.nome = nome;
    }

    @NonNull
    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(@NonNull String telefone) {
        this.telefone = telefone;
    }

    @NonNull
    public String getSenha() {
        return senha;
    }

    public void setSenha(@NonNull String senha) {
        this.senha = senha;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPosicao() {
        return posicao;
    }

    public void setPosicao(String posicao) {
        this.posicao = posicao;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }
}