package br.gov.previpaulista.previalmox.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class MovimentacaoForm {

    @NotNull(message = "Selecione o setor solicitante.")
    private Long setorId;

    @NotNull(message = "Selecione o produto.")
    private Long produtoId;

    @NotNull(message = "Informe a quantidade solicitada.")
    @Min(value = 1, message = "A quantidade solicitada deve ser maior que zero.")
    private Integer quantidadeSolicitada;

    @NotNull(message = "Informe a quantidade entregue.")
    @Min(value = 0, message = "A quantidade entregue não pode ser negativa.")
    private Integer quantidadeEntregue = 0;

    private String observacao;

    public Long getSetorId() {
        return setorId;
    }

    public void setSetorId(Long setorId) {
        this.setorId = setorId;
    }

    public Long getProdutoId() {
        return produtoId;
    }

    public void setProdutoId(Long produtoId) {
        this.produtoId = produtoId;
    }

    public Integer getQuantidadeSolicitada() {
        return quantidadeSolicitada;
    }

    public void setQuantidadeSolicitada(Integer quantidadeSolicitada) {
        this.quantidadeSolicitada = quantidadeSolicitada;
    }

    public Integer getQuantidadeEntregue() {
        return quantidadeEntregue;
    }

    public void setQuantidadeEntregue(Integer quantidadeEntregue) {
        this.quantidadeEntregue = quantidadeEntregue;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}
