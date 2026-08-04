package br.gov.previpaulista.previalmox.controller;

import br.gov.previpaulista.previalmox.dto.RelatorioEstoqueItem;
import br.gov.previpaulista.previalmox.dto.RelatorioSetorItem;
import br.gov.previpaulista.previalmox.entity.Produto;
import br.gov.previpaulista.previalmox.repository.ItemSolicitacaoRepository;
import br.gov.previpaulista.previalmox.repository.ProdutoRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/relatorios")
public class RelatorioController {

    private final ProdutoRepository produtoRepository;
    private final ItemSolicitacaoRepository itemSolicitacaoRepository;

    public RelatorioController(ProdutoRepository produtoRepository, ItemSolicitacaoRepository itemSolicitacaoRepository) {
        this.produtoRepository = produtoRepository;
        this.itemSolicitacaoRepository = itemSolicitacaoRepository;
    }

    @GetMapping("/estoque")
    public String estoque(Model model) {
        List<Produto> produtos = produtoRepository.findAllByOrderByNomeAsc();
        Map<Long, long[]> totaisPorProduto = totaisPorProduto();
        List<RelatorioEstoqueItem> itens = produtos.stream()
                .map(produto -> {
                    long[] totais = totaisPorProduto.getOrDefault(produto.getId(), new long[]{0L, 0L});
                    return new RelatorioEstoqueItem(
                            produto,
                            produto.getQuantidadeAtual(),
                            totais[0],
                            totais[1]
                    );
                })
                .toList();

        List<RelatorioSetorItem> setores = itemSolicitacaoRepository.totaisPorSetor().stream()
                .map(linha -> new RelatorioSetorItem(
                        (String) linha[0],
                        numero(linha[1]),
                        numero(linha[2])
                ))
                .toList();

        model.addAttribute("itens", itens);
        model.addAttribute("setores", setores);
        model.addAttribute("produtos", produtos);
        model.addAttribute("itensEmEstoque", produtoRepository.somarQuantidadeAtual());
        model.addAttribute("totalSolicitado", itens.stream().mapToLong(RelatorioEstoqueItem::quantidadeSolicitada).sum());
        model.addAttribute("totalEntregue", itens.stream().mapToLong(RelatorioEstoqueItem::quantidadeEntregue).sum());
        model.addAttribute("estoqueBaixo", produtoRepository.findProdutosComEstoqueBaixo().size());
        return "relatorios/estoque";
    }

    private Map<Long, long[]> totaisPorProduto() {
        Map<Long, long[]> totais = new HashMap<>();
        for (Object[] linha : itemSolicitacaoRepository.totaisPorProduto()) {
            totais.put(numero(linha[0]), new long[]{numero(linha[1]), numero(linha[2])});
        }
        return totais;
    }

    private long numero(Object valor) {
        return ((Number) valor).longValue();
    }
}
