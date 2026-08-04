package br.gov.previpaulista.previalmox.enums;

public enum UnidadeMedida {
    UNIDADE("Unidade"),
    CAIXA("Caixa"),
    PACOTE("Pacote"),
    RESMA("Resma"),
    LITRO("Litro"),
    METRO("Metro"),
    QUILOGRAMA("Quilograma"),
    FRASCO("Frasco");

    private final String descricao;

    UnidadeMedida(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
