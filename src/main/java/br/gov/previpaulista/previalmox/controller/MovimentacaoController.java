package br.gov.previpaulista.previalmox.controller;

import br.gov.previpaulista.previalmox.dto.MovimentacaoForm;
import br.gov.previpaulista.previalmox.repository.ProdutoRepository;
import br.gov.previpaulista.previalmox.repository.SetorRepository;
import br.gov.previpaulista.previalmox.service.MovimentacaoEstoqueService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/movimentacoes")
public class MovimentacaoController {

    private final MovimentacaoEstoqueService movimentacaoService;
    private final ProdutoRepository produtoRepository;
    private final SetorRepository setorRepository;

    public MovimentacaoController(
            MovimentacaoEstoqueService movimentacaoService,
            ProdutoRepository produtoRepository,
            SetorRepository setorRepository
    ) {
        this.movimentacaoService = movimentacaoService;
        this.produtoRepository = produtoRepository;
        this.setorRepository = setorRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("solicitacoes", movimentacaoService.ultimasSolicitacoes());
        return "movimentacoes/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("movimentacaoForm", new MovimentacaoForm());
        carregarCombos(model);
        return "movimentacoes/form";
    }

    @PostMapping
    public String registrar(
            @Valid @ModelAttribute MovimentacaoForm movimentacaoForm,
            BindingResult bindingResult,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        movimentacaoService.registrar(movimentacaoForm, principal.getName(), bindingResult);
        if (bindingResult.hasErrors()) {
            carregarCombos(model);
            return "movimentacoes/form";
        }
        redirectAttributes.addFlashAttribute("sucesso", "Solicitação interna registrada e estoque atualizado.");
        return "redirect:/movimentacoes";
    }

    private void carregarCombos(Model model) {
        model.addAttribute("produtos", produtoRepository.findByAtivoTrueOrderByNomeAsc());
        model.addAttribute("setores", setorRepository.findByAtivoTrueOrderByNomeAsc());
    }
}
