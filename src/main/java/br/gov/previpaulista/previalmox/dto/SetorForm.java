package br.gov.previpaulista.previalmox.dto;

import jakarta.validation.constraints.NotBlank;

public class SetorForm {

    @NotBlank(message = "Informe o nome do setor.")
    private String nome;

    private String descricao;

    private boolean ativo = true;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
