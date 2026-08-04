package br.gov.previpaulista.previalmox.dto;

public record RelatorioSetorItem(
        String setor,
        long quantidadeSolicitada,
        long quantidadeEntregue
) {
}
