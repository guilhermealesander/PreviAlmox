package br.gov.previpaulista.previalmox.dto;

import br.gov.previpaulista.previalmox.enums.UnidadeMedida;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ProdutoForm {

    @NotBlank(message = "Informe o código interno.")
    private String codigoInterno;

    @NotBlank(message = "Informe o nome.")
    private String nome;

    private String descricao;

    @NotNull(message = "Selecione a categoria.")
    private Long categoriaId;

    @NotNull(message = "Selecione a unidade.")
    private UnidadeMedida unidadeMedida = UnidadeMedida.UNIDADE;

    @Min(value = 0, message = "A quantidade não pode ser negativa.")
    private Integer quantidadeAtual = 0;

    @Min(value = 0, message = "O estoque mínimo não pode ser negativo.")
    private Integer estoqueMinimo = 0;

    private String localizacaoAlmoxarifado;

    private boolean ativo = true;

    private String observacoes;

    public String getCodigoInterno() {
        return codigoInterno;
    }

    public void setCodigoInterno(String codigoInterno) {
        this.codigoInterno = codigoInterno;
    }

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

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }

    public UnidadeMedida getUnidadeMedida() {
        return unidadeMedida;
    }

    public void setUnidadeMedida(UnidadeMedida unidadeMedida) {
        this.unidadeMedida = unidadeMedida;
    }

    public Integer getQuantidadeAtual() {
        return quantidadeAtual;
    }

    public void setQuantidadeAtual(Integer quantidadeAtual) {
        this.quantidadeAtual = quantidadeAtual;
    }

    public Integer getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(Integer estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public String getLocalizacaoAlmoxarifado() {
        return localizacaoAlmoxarifado;
    }

    public void setLocalizacaoAlmoxarifado(String localizacaoAlmoxarifado) {
        this.localizacaoAlmoxarifado = localizacaoAlmoxarifado;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }
}
