package br.gov.previpaulista.previalmox.dto;

import br.gov.previpaulista.previalmox.entity.Produto;

public record RelatorioEstoqueItem(
        Produto produto,
        long quantidadeAtual,
        long quantidadeSolicitada,
        long quantidadeEntregue
) {
}
