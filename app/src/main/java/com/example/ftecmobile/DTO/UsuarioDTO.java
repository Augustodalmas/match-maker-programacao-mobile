package com.example.ftecmobile.DTO;


import com.example.ftecmobile.database.Entity.UsuarioEntity;

public class UsuarioDTO {

    private int id;
    private String nome;
    private String telefone;
    private String senha;
    private String email;
    private String posicao;
    private String tipo;
    private boolean ativo;
    private boolean disponivel;

    // Campo só de exibição (não vem da tabela usuario), usado nas telas de
    // detalhe de partida pra mostrar "convidado em dd/MM".
    private String dataConvite;

    // Campos só de exibição (não vêm da tabela usuario), usados na tela de
    // avaliação (ResultadoPartidaFragment) pra guardar em memória a nota/
    // comentário que o usuário já deu (ou está dando) pra esse jogador nessa
    // partida — o dado persistido de verdade fica em FeedbackEntity.
    private int nota;
    private String comentarioAvaliacao;
    private boolean avaliado;

    // Campo só de exibição (não vem da tabela usuario, vem de JogadorEntity),
    // usado nas listas de jogadores pra mostrar a média de avaliações dele.
    private double media;

    public UsuarioDTO() {
    }

    // Construtor simplificado usado em telas que só exibem id+nome
    // (PartidaDetalheFragment, ResultadoPartidaFragment).
    public UsuarioDTO(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }


    public UsuarioDTO(String nome, String telefone, String senha, String email, String posicao, String tipo, boolean ativo) {
        this.nome = nome;
        this.telefone = telefone;
        this.senha = senha;
        this.email = email;
        this.posicao = posicao;
        this.tipo = tipo;
        this.ativo = ativo;
    }

    public UsuarioDTO(int id, String nome, String telefone, String senha, String email, String posicao, String tipo, boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.telefone = telefone;
        this.senha = senha;
        this.email = email;
        this.posicao = posicao;
        this.tipo = tipo;
        this.ativo = ativo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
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

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDataConvite() {
        return dataConvite;
    }

    public void setDataConvite(String dataConvite) {
        this.dataConvite = dataConvite;
    }

    public int getNota() {
        return nota;
    }

    public void setNota(int nota) {
        this.nota = nota;
    }

    public String getComentarioAvaliacao() {
        return comentarioAvaliacao;
    }

    public void setComentarioAvaliacao(String comentarioAvaliacao) {
        this.comentarioAvaliacao = comentarioAvaliacao;
    }

    public boolean isAvaliado() {
        return avaliado;
    }

    public void setAvaliado(boolean avaliado) {
        this.avaliado = avaliado;
    }

    public double getMedia() {
        return media;
    }

    public void setMedia(double media) {
        this.media = media;
    }

    public UsuarioEntity toEntity() {
        UsuarioEntity usuario = new UsuarioEntity(nome, telefone, senha, email, posicao, tipo, ativo);
        usuario.setId(id);
        usuario.setDisponivel(disponivel);
        return usuario;
    }

    public static UsuarioDTO fromEntity(UsuarioEntity usuario) {
        if (usuario == null) return null;
        UsuarioDTO dto = new UsuarioDTO(usuario.getId(), usuario.getNome(), usuario.getTelefone(),
                usuario.getSenha(), usuario.getEmail(), usuario.getPosicao(), usuario.getTipo(), usuario.isAtivo());
        dto.setDisponivel(usuario.isDisponivel());
        return dto;
    }

}
