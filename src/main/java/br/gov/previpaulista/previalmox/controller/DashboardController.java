package br.gov.previpaulista.previalmox.controller;

import br.gov.previpaulista.previalmox.repository.MovimentacaoEstoqueRepository;
import br.gov.previpaulista.previalmox.repository.ProdutoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final ProdutoRepository produtoRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;

    public DashboardController(ProdutoRepository produtoRepository, MovimentacaoEstoqueRepository movimentacaoRepository) {
        this.produtoRepository = produtoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("totalProdutos", produtoRepository.count());
        model.addAttribute("produtosAtivos", produtoRepository.countByAtivoTrue());
        model.addAttribute("itensEmEstoque", produtoRepository.somarQuantidadeAtual());
        model.addAttribute("estoqueBaixo", produtoRepository.findProdutosComEstoqueBaixo());
        model.addAttribute("ultimasMovimentacoes", movimentacaoRepository.findTop50ByOrderByDataHoraDesc().stream().limit(8).toList());
        return "dashboard/index";
    }
}
